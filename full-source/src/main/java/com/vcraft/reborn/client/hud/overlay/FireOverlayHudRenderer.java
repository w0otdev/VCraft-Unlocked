package com.vcraft.reborn.client.hud.overlay;

import com.vcraft.reborn.client.motion.MotionClock;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.render.pipeline.VCraftRenderTypes;
import java.util.ArrayDeque;
import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

@Environment(EnvType.CLIENT)
public final class FireOverlayHudRenderer {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("vcraft", "fire_overlay_hud");
    private static final Identifier FIRE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/overlay/fire_overlay/fire.png");
    private static final Identifier SOUL_FIRE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/overlay/fire_overlay/soulfire.png");
    private static final FireOverlayHudRenderer INSTANCE = new FireOverlayHudRenderer();
    private static final int TEX_SIZE = 300;
    private static final long FADE_MS = 500L;
    private static final long CROSSFADE_MS = 500L;
    private static final long PULSE_MS = 1700L;
    private static final float PULSE_STRETCH = 0.18F;
    private static final long EMBER_INTERVAL_MS = 30L;
    private static final int EMBERS_PER_FRAME = 4;
    private static final int MAX_EMBERS = 72;
    private final ArrayDeque<FireOverlayHudRenderer.Ember> embers = new ArrayDeque<>();
    private final RandomSource random = RandomSource.create();
    private boolean registered;
    private boolean burning;
    private float opacity;
    private float fadeFrom;
    private long fadeStartMs = -1L;
    private FireOverlayHudRenderer.Style style = FireOverlayHudRenderer.Style.NORMAL;
    private FireOverlayHudRenderer.Style previousStyle;
    private long crossfadeStartMs = -1L;
    private long lastSpawnMs = -1L;

    private FireOverlayHudRenderer() {
    }

    public static FireOverlayHudRenderer getInstance() {
        return INSTANCE;
    }

    public static boolean enabled() {
        return Config.particleEffectEnabled("fire_overlay");
    }

    public void registerEvents() {
        if (!this.registered) {
            this.registered = true;
            HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS, ID, this::render);
        }
    }

    private void render(GuiGraphicsExtractor var1, DeltaTracker var2) {
        Minecraft var3 = Minecraft.getInstance();
        LocalPlayer var4 = var3.player;
        if (enabled() && var3.level != null && var4 != null && !var4.isSpectator()) {
            long var5 = MotionClock.now();
            this.update(var3.level, var4, var5);
            int var7 = var1.guiWidth();
            int var8 = var1.guiHeight();
            if (!TexturedQuads.supported(var1)) {
                if (this.opacity > 0.01F) {
                    int var11 = var8 / 2;
                    var1.blit(
                        VCraftRenderTypes.guiAdditiveTextured(),
                        this.style.texture,
                        0,
                        var11,
                        0.0F,
                        0.0F,
                        var7,
                        var8 - var11,
                        300,
                        300,
                        300,
                        300,
                        ARGB.multiplyAlpha(this.style.base, this.opacity)
                    );
                }
            } else {
                if (this.opacity > 0.01F) {
                    float var9 = 0.5F + 0.5F * Mth.sin((float)((Math.PI * 2) * (var5 % 1700L) / 1700.0));
                    float var10 = this.crossfade(var5);
                    if (this.previousStyle != null && var10 < 1.0F) {
                        drawOverlay(var1, this.previousStyle, var7, var8, var9, this.opacity * (1.0F - var10));
                    }

                    drawOverlay(var1, this.style, var7, var8, var9, this.opacity * var10);
                }

                if (this.burning) {
                    this.spawnEmbers(var5, var7, var8);
                } else {
                    this.lastSpawnMs = -1L;
                }

                this.drawEmbers(var1, var5);
            }
        } else {
            this.reset();
        }
    }

    private void update(Level var1, LocalPlayer var2, long var3) {
        boolean var6 = var2.isOnFire();
        if (var6 != this.burning) {
            this.burning = var6;
            this.fadeFrom = this.opacity;
            this.fadeStartMs = var3;
        }

        if (this.fadeStartMs >= 0L) {
            float var7 = Math.min(1.0F, (float)(var3 - this.fadeStartMs) / 500.0F);
            float var8 = this.burning ? 1.0F : 0.0F;
            this.opacity = this.fadeFrom + (var8 - this.fadeFrom) * var7;
            if (var7 >= 1.0F) {
                this.fadeStartMs = -1L;
            }
        }

        FireOverlayHudRenderer.Style var5;
        if (this.burning && (var5 = detectStyle(var1, var2.getBoundingBox())) != null && var5 != this.style) {
            if (this.opacity <= 0.01F) {
                this.previousStyle = null;
                this.crossfadeStartMs = -1L;
            } else {
                this.previousStyle = this.style;
                this.crossfadeStartMs = var3;
            }

            this.style = var5;
        }
    }

    private static FireOverlayHudRenderer.Style detectStyle(Level var0, AABB var1) {
        AABB var2 = var1.inflate(0.1, 0.05, 0.1).expandTowards(0.0, -0.2, 0.0);
        FireOverlayHudRenderer.Style var3 = null;

        for (BlockPos var5 : BlockPos.betweenClosed(
            Mth.floor(var2.minX), Mth.floor(var2.minY), Mth.floor(var2.minZ), Mth.floor(var2.maxX), Mth.floor(var2.maxY), Mth.floor(var2.maxZ)
        )) {
            BlockState var6 = var0.getBlockState(var5);
            if (var6.is(Blocks.SOUL_FIRE) || var6.is(Blocks.SOUL_CAMPFIRE) && CampfireBlock.isLitCampfire(var6)) {
                return FireOverlayHudRenderer.Style.SOUL;
            }

            if (var6.is(Blocks.FIRE) || var6.is(Blocks.CAMPFIRE) && CampfireBlock.isLitCampfire(var6)) {
                var3 = FireOverlayHudRenderer.Style.NORMAL;
            }
        }

        return var3;
    }

    private float crossfade(long var1) {
        if (this.crossfadeStartMs < 0L) {
            return 1.0F;
        } else {
            float var3 = (float)(var1 - this.crossfadeStartMs) / 500.0F;
            if (var3 >= 1.0F) {
                this.crossfadeStartMs = -1L;
                this.previousStyle = null;
                return 1.0F;
            } else {
                return Math.max(0.0F, var3);
            }
        }
    }

    private static void drawOverlay(GuiGraphicsExtractor var0, FireOverlayHudRenderer.Style var1, int var2, int var3, float var4, float var5) {
        if (!(var5 <= 0.0F)) {
            int var6 = ARGB.multiplyAlpha(lerpColor(var4, var1.base, var1.pulse), var5);
            if (ARGB.alpha(var6) != 0) {
                float var7 = var3 - var3 / 2;
                float var8 = var3 - var7 * (1.0F + 0.18F * var4);
                new TexturedQuads()
                    .rect(0.0F, var8, var2, var3, 0.0F, 0.0F, 1.0F, 1.0F, var6)
                    .submit(var0, VCraftRenderTypes.guiAdditiveTextured(), var1.texture);
            }
        }
    }

    private static int lerpColor(float var0, int var1, int var2) {
        return ARGB.color(
            Math.round(Mth.lerp(var0, ARGB.alpha(var1), ARGB.alpha(var2))),
            Math.round(Mth.lerp(var0, ARGB.red(var1), ARGB.red(var2))),
            Math.round(Mth.lerp(var0, ARGB.green(var1), ARGB.green(var2))),
            Math.round(Mth.lerp(var0, ARGB.blue(var1), ARGB.blue(var2)))
        );
    }

    private void spawnEmbers(long var1, int var3, int var4) {
        if (this.lastSpawnMs < 0L) {
            this.lastSpawnMs = var1;
        } else {
            long var5 = (var1 - this.lastSpawnMs) / 30L;
            if (var5 > 0L) {
                int var7 = (int)Math.min(var5, 4L);
                this.lastSpawnMs = var5 > 4L ? var1 : this.lastSpawnMs + var5 * 30L;

                for (int var8 = 0; var8 < var7; var8++) {
                    if (this.embers.size() >= 72) {
                        this.embers.pollFirst();
                    }

                    this.embers.addLast(this.newEmber(var1, var3, var4));
                }
            }
        }
    }

    private FireOverlayHudRenderer.Ember newEmber(long var1, int var3, int var4) {
        float var5 = this.random.nextFloat();
        int var6 = this.style == FireOverlayHudRenderer.Style.SOUL
            ? ARGB.colorFromFloat(1.0F, Mth.lerp(var5, 0.12F, 0.42F), Mth.lerp(var5, 0.76F, 1.0F), 1.0F)
            : ARGB.colorFromFloat(1.0F, 1.0F, Mth.lerp(var5, 0.34F, 0.78F), Mth.lerp(var5, 0.06F, 0.18F));
        float var7 = this.range(-5.2F, 5.2F);
        if (Math.abs(var7) < 1.4F) {
            var7 += var7 < 0.0F ? -1.4F : 1.4F;
        }

        return new FireOverlayHudRenderer.Ember(
            var1,
            this.range(0.0F, var3),
            this.range(var4 + 3.0F, var4 + 28.0F),
            this.range(0.45F, 0.75F),
            this.range(10.0F, 24.0F),
            this.range(150.0F, 300.0F),
            this.range(-34.0F, 34.0F),
            this.range(0.0F, (float) (Math.PI * 2)),
            var7,
            this.range(0.0F, (float) (Math.PI * 2)),
            this.range(5.0F, 9.0F),
            this.range(3.0F, 12.0F),
            this.range(0.48F, 0.78F),
            var6
        );
    }

    private void drawEmbers(GuiGraphicsExtractor var1, long var2) {
        if (!this.embers.isEmpty()) {
            TexturedQuads var4 = new TexturedQuads();
            Iterator var5 = this.embers.iterator();

            while (var5.hasNext()) {
                FireOverlayHudRenderer.Ember var6 = (FireOverlayHudRenderer.Ember)var5.next();
                float var7 = (float)(var2 - var6.bornMs) / 1000.0F;
                if (var7 >= var6.life) {
                    var5.remove();
                } else {
                    float var8 = Math.max(0.0F, var7 / var6.life);
                    float var9 = 1.0F - (1.0F - var8) * (1.0F - var8);
                    float var10 = var6.x0 + var6.drift * var9 + Mth.sin(var7 * var6.swaySpeed + var6.swayPhase) * var6.swayAmp;
                    float var11 = var6.y0 - var6.travel * var9;
                    float var12 = var6.size0 * (1.0F - 0.72F * var8);
                    float var13 = Math.min(0.1F, var6.life);
                    float var14 = var6.alpha;
                    if (var7 > var6.life - var13) {
                        var14 *= (var6.life - var7) / var13;
                    }

                    if (!(var12 <= 0.5F) && !(var14 <= 0.01F)) {
                        var4.rotated(var10, var11, var12, var6.rotation + var6.spin * var7, ARGB.color(var14, var6.rgb));
                    }
                }
            }

            var4.submit(var1, VCraftRenderTypes.guiAdditiveTextured(), HeartSparks.GLOW);
        }
    }

    private void reset() {
        this.burning = false;
        this.opacity = 0.0F;
        this.fadeFrom = 0.0F;
        this.fadeStartMs = -1L;
        this.style = FireOverlayHudRenderer.Style.NORMAL;
        this.previousStyle = null;
        this.crossfadeStartMs = -1L;
        this.lastSpawnMs = -1L;
        this.embers.clear();
    }

    private float range(float var1, float var2) {
        return var1 + (var2 - var1) * this.random.nextFloat();
    }

    private record Ember(
        long bornMs,
        float x0,
        float y0,
        float life,
        float size0,
        float travel,
        float drift,
        float rotation,
        float spin,
        float swayPhase,
        float swaySpeed,
        float swayAmp,
        float alpha,
        int rgb
    ) {
    }

    private enum Style {
        NORMAL(FireOverlayHudRenderer.FIRE, -2130744806, -1996542952),
        SOUL(FireOverlayHudRenderer.SOUL_FIRE, -2142773249, -1999176449);

        final Identifier texture;
        final int base;
        final int pulse;

        Style(Identifier nullxx, int nullxxx, int nullxxxx) {
            this.texture = nullxx;
            this.base = nullxxx;
            this.pulse = nullxxxx;
        }
    }
}
