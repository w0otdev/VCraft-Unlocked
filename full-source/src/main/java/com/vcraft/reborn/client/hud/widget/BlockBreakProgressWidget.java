package com.vcraft.reborn.client.hud.widget;

import com.vcraft.reborn.client.hud.manager.HudConfig;
import com.vcraft.reborn.client.hud.manager.HudWidget;
import com.vcraft.reborn.client.hud.rings.ColorQuads;
import com.vcraft.reborn.client.hud.util.BlockBreakProgressAccessor;
import com.vcraft.reborn.client.hud.util.HudDraw;
import com.vcraft.reborn.client.motion.MotionClock;
import com.vcraft.reborn.client.render.pipeline.VCraftRenderTypes;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class BlockBreakProgressWidget extends HudWidget {
    private static final Identifier GLOW = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/glowing.png");
    private static final int PAD = 4;
    private static final int BAR_WIDTH = 90;
    private static final int BAR_HEIGHT = 4;
    private static final int BAR_X = 4;
    private static final int BAR_Y = 2;
    private static final int WIDTH = 98;
    private static final int HEIGHT = 20;
    private static final int TEXT_Y = 9;
    private static final int OUTLINE = -1;
    private static final int FILL = -2130706433;
    private static final int HASTE_OUTLINE_A = -86;
    private static final int HASTE_OUTLINE_B = -7816;
    private static final int HASTE_FILL_LEFT = -2130709943;
    private static final int HASTE_FILL_RIGHT = -2131184608;
    private static final int HASTE_PARTICLE = 16299040;
    private static final long HASTE_ROTATION_MS = 2000L;
    private static final int SPAM_CLICK_LIMIT = 5;
    private static final long SPAM_WINDOW_MS = 1000L;
    private static final long CONTINUOUS_GAP_MS = 500L;
    private static final long DECAY_GRACE_MS = 200L;
    private static final long INSTANT_MINE_MS = 80L;
    private static final int FLASH_FRAMES = 10;
    private final ArrayDeque<Long> presses = new ArrayDeque<>();
    private final List<BlockBreakProgressWidget.Particle> particles = new ArrayList<>();
    private final RandomSource random = RandomSource.create();
    private boolean leftWasDown;
    private boolean wasHitting;
    private long lastHitMs;
    private long startMs;
    private float lastValidProgress;
    private float displayed;
    private int flashFrames;
    private BlockPos flashPos;
    private BlockPos lastPos;
    private float lastPosProgress;
    private ClientLevel lastLevel;

    public BlockBreakProgressWidget() {
        super("block_break_progress", "Block Break Progress");
        this.fallbackLayout(0.5F, 0.5F, true, true);
    }

    @Override
    public void onLevelChanged() {
        this.lastLevel = null;
        this.lastPos = null;
        this.lastPosProgress = 0.0F;
    }

    @Override
    public int getWidth() {
        return 98;
    }

    @Override
    public int getHeight() {
        return 20;
    }

    @Override
    public void tick() {
        Minecraft var1 = mc();
        boolean var2 = var1.mouseHandler.isLeftPressed();
        long var3 = MotionClock.now();
        if (var2 && !this.leftWasDown) {
            this.presses.addLast(var3);
        }

        this.leftWasDown = var2;
        this.prunePresses(var3);
    }

    private void prunePresses(long var1) {
        while (!this.presses.isEmpty() && var1 - this.presses.peekFirst() > 1000L) {
            this.presses.pollFirst();
        }
    }

    private boolean update(long var1) {
        Minecraft var7 = mc();
        ClientLevel var8 = var7.level;
        MultiPlayerGameMode var9 = var7.gameMode;
        if (var8 != null && var9 != null) {
            if (var8 != this.lastLevel) {
                this.lastLevel = var8;
                this.lastPos = null;
                this.lastPosProgress = 0.0F;
            }

            this.prunePresses(var1);
            if (this.presses.size() > 5) {
                return false;
            }

            BlockBreakProgressAccessor var10 = (BlockBreakProgressAccessor)var9;
            boolean var11 = var9.isDestroying();
            BlockPos var12 = var10.vcraft$getDestroyBlockPos();
            float var4 = var10.vcraft$getDestroyProgress();
            BlockPos var13 = null;
            HitResult var14 = var7.hitResult;
            BlockHitResult var6;
            if (var14 instanceof BlockHitResult && (var6 = (BlockHitResult)var14).getType() == Type.BLOCK) {
                var13 = var6.getBlockPos();
            }

            BlockPos var3 = var11 ? var12 : var13;
            boolean var5 = var11 || var4 > 0.0F && var3 != null && var3.equals(var12) && !var8.getBlockState(var3).isAir();
            if (var5 && !this.wasHitting) {
                boolean var16 = var1 - this.lastHitMs < 500L && (this.flashFrames > 0 || this.lastValidProgress > 0.1F);
                long var17 = this.startMs = var16 ? 0L : var1;
            }

            if (var5) {
                this.lastHitMs = var1;
                if (var4 > 0.0F) {
                    this.lastValidProgress = var4;
                }
            }

            this.wasHitting = var5;
            if (this.lastPos != null && this.lastPosProgress > 0.5F && var8.getBlockState(this.lastPos).isAir()) {
                this.flashFrames = 10;
                this.flashPos = this.lastPos;
                this.displayed = 1.0F;
                this.lastPosProgress = 0.0F;
            }

            if (var5 && var4 > 0.0F && var12 != null) {
                if (this.flashFrames > 0) {
                    if (!var12.equals(this.flashPos)) {
                        this.flashFrames = 0;
                    } else if (!var8.getBlockState(var12).isAir()) {
                        this.flashFrames = 0;
                        this.displayed = var4;
                    }
                }

                this.lastPos = var12.immutable();
                this.lastPosProgress = var4;
            } else {
                this.lastPos = null;
                this.lastPosProgress = 0.0F;
            }

            if (this.flashFrames > 0) {
                this.flashFrames--;
                this.displayed = 1.0F;
                return true;
            }

            if (var5) {
                if (var4 <= 0.0F) {
                    this.displayed *= 0.8F;
                    if (this.displayed < 0.01F) {
                        this.displayed = 0.0F;
                        if (this.startMs != 0L) {
                            return false;
                        }
                    }
                } else {
                    if (this.startMs != 0L && var1 - this.startMs < 80L && var4 < 0.1F) {
                        return false;
                    }

                    this.displayed = this.displayed == 0.0F ? var4 : this.displayed + (var4 - this.displayed) * 0.3F;
                }
            } else {
                if (var1 - this.lastHitMs >= 200L || this.startMs != 0L) {
                    this.displayed = 0.0F;
                    return false;
                }

                if (this.displayed > 0.0F) {
                    this.displayed *= 0.8F;
                }
            }

            if (var3 != null) {
                return true;
            } else {
                return this.startMs == 0L ? true : this.displayed != 0.0F;
            }
        } else {
            this.lastLevel = null;
            return false;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        long var3 = MotionClock.now();
        if (!this.update(var3)) {
            this.particles.clear();
        } else {
            Minecraft var5 = mc();
            boolean var6 = var5.player != null && var5.player.hasEffect(MobEffects.HASTE);
            float var7 = this.renderPhysicalScale();
            float var8 = fillWidth(this.displayed, var7);
            if (this.displayed >= 0.0F && this.displayed < 1.0F) {
                this.spawnParticles(4.0F + var8);
            }

            this.draw(var1, this.displayed, var6, var3, this.config().textColor);
            this.updateAndDrawParticles(var1, var6);
        }
    }

    @Override
    public void extractEditorRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        this.renderPreviewContent(var1);
    }

    @Override
    protected void renderPreviewContent(GuiGraphicsExtractor var1) {
        this.draw(var1, 0.5F, false, 0L, -1);
    }

    private static float fillWidth(float var0, float var1) {
        return var0 >= 1.0F ? 90.0F : Mth.floor(90.0F * Math.max(0.0F, var0) * var1) / var1;
    }

    private void draw(GuiGraphicsExtractor var1, float var2, boolean var3, long var4, int var6) {
        HudConfig.WidgetConfig var7 = this.config();
        if (var7.showBackground) {
            HudDraw.pill(var1, 0, 0, 98, 20, var7.backgroundColor);
        }

        float var8 = this.renderPhysicalScale();
        float var9 = fillWidth(var2, var8);
        if (var3) {
            int var10 = ARGB.srgbLerp(var9 / 90.0F, -2130709943, -2131184608);
            new ColorQuads().horizontalGradient(4.0F, 2.0F, 4.0F + var9, 6.0F, -2130709943, var10).submit(var1);
            drawHasteOutline(var1, var4);
        } else {
            HudDraw.fillPhysical(var1, 4.0F, 2.0F, 4.0F + var9, 6.0F, var8, -2130706433);
            byte var12 = 94;
            byte var11 = 6;
            var1.fill(4, 2, var12, 3, -1);
            var1.fill(4, var11 - 1, var12, var11, -1);
            var1.fill(4, 3, 5, var11 - 1, -1);
            var1.fill(var12 - 1, 3, var12, var11 - 1, -1);
        }

        Font var13 = mc().font;
        String var14 = Mth.floor(var2 * 100.0F) + "%";
        var1.text(var13, var14, (98 - var13.width(var14)) / 2, 9, var6, true);
    }

    private static void drawHasteOutline(GuiGraphicsExtractor var0, long var1) {
        double var4 = var1 % 2000L / 2000.0 * Math.PI * 2.0;
        float var6 = (float)Math.cos(var4) * 0.05F;
        float var7 = (float)Math.sin(var4) * 0.05F;
        byte var8 = 94;
        byte var9 = 6;
        ColorQuads var10 = new ColorQuads();

        for (int var3 = 4; var3 < var8; var3++) {
            outlinePixel(var10, var3, 2, var6, var7);
            outlinePixel(var10, var3, var9 - 1, var6, var7);
        }

        for (int var11 = 3; var11 < var9 - 1; var11++) {
            outlinePixel(var10, 4, var11, var6, var7);
            outlinePixel(var10, var8 - 1, var11, var6, var7);
        }

        var10.submit(var0);
    }

    private static void outlinePixel(ColorQuads var0, int var1, int var2, float var3, float var4) {
        float var5 = (Mth.sin(var1 * var3 + var2 * var4) + 1.0F) / 2.0F;
        var0.rect(var1, var2, var1 + 1, var2 + 1, ARGB.srgbLerp(var5, -86, -7816));
    }

    private void spawnParticles(float var1) {
        float var2 = 4.0F;

        for (int var3 = 0; var3 < 2; var3++) {
            float var4 = var2 + (this.random.nextFloat() * 2.0F - 1.0F) * 2.0F;
            float var5 = -(0.55F + this.random.nextFloat() * 0.75F);
            float var6 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.175F;
            float var7 = 0.5F + this.random.nextFloat() * 0.5F;
            int var8 = 20 + this.random.nextInt(10);
            this.particles.add(new BlockBreakProgressWidget.Particle(var1, var4, var5, var6, var7, var8));
        }
    }

    private void updateAndDrawParticles(GuiGraphicsExtractor var1, boolean var2) {
        int var3 = var2 ? 16299040 : 16777215;
        Matrix3x2fStack var4 = var1.pose();
        Iterator var5 = this.particles.iterator();

        while (var5.hasNext()) {
            BlockBreakProgressWidget.Particle var6 = (BlockBreakProgressWidget.Particle)var5.next();
            var6.x = var6.x + var6.vx;
            var6.y = var6.y + var6.vy;
            var6.vx *= 0.975F;
            var6.vy *= 0.975F;
            if (var6.life < var6.maxLife / 2.0F) {
                var6.size *= 0.95F;
            }

            var6.life--;
            if (var6.life <= 0) {
                var5.remove();
            } else {
                int var7 = Math.round(8.0F * var6.size);
                if (var7 > 0) {
                    int var8 = Math.round(255.0F * var6.life / var6.maxLife);
                    var4.pushMatrix();
                    var4.translate(var6.x - var7 / 2.0F, var6.y - var7 / 2.0F);
                    var1.blit(VCraftRenderTypes.guiAdditiveTextured(), GLOW, 0, 0, 0.0F, 0.0F, var7, var7, 16, 16, 16, 16, ARGB.color(var8, var3));
                    var4.popMatrix();
                }
            }
        }
    }

    private static final class Particle {
        float x;
        float y;
        float vx;
        float vy;
        float size;
        int life;
        final int maxLife;

        Particle(float var1, float var2, float var3, float var4, float var5, int var6) {
            this.x = var1;
            this.y = var2;
            this.vx = var3;
            this.vy = var4;
            this.size = var5;
            this.life = var6;
            this.maxLife = var6;
        }
    }
}
