package com.vcraft.reborn.client.hud.overlay;

import com.vcraft.reborn.client.motion.MotionClock;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.hook.DamageVignetteHookBridge;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class DamageVignetteRenderer {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("vcraft", "damage_vignette_overlay");
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/overlay/vignette/custom.png");
    private static final DamageVignetteRenderer INSTANCE = new DamageVignetteRenderer();
    private static final long DURATION_MS = 1000L;
    private static final long COOLDOWN_MS = Math.min(500L, 500L);
    private static final int TEX_SIZE = 256;
    private static final int EDGE_U = 64;
    private boolean registered;
    private boolean tracking;
    private UUID trackedPlayer;
    private int lastTickCount;
    private float lastHealth;
    private float lastAbsorption;
    private boolean active;
    private boolean everStarted;
    private long startMs;
    private float red;
    private float green;
    private float blue;

    private DamageVignetteRenderer() {
    }

    public static DamageVignetteRenderer getInstance() {
        return INSTANCE;
    }

    public void registerEvents() {
        if (!this.registered) {
            this.registered = true;
            ClientTickEvents.END_CLIENT_TICK.register(this::tick);
            HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR, ID, this::render);
            DamageVignetteHookBridge.register(var1 -> {
                UUID var2 = var1.getUUID();
                Minecraft.getInstance().execute(() -> {
                    LocalPlayer var2x = Minecraft.getInstance().player;
                    if (var2x != null && var2.equals(var2x.getUUID()) && this.canTriggerNewAnimation()) {
                        this.triggerAnimation(0.72F, 0.38F, 1.0F);
                    }
                });
            });
        }
    }

    public void triggerDamageAnimation() {
        this.start(0.882F, 0.0F, 0.0F);
    }

    public void triggerGoldenAppleAnimation() {
        if (this.canTriggerNewAnimation()) {
            this.start(1.0F, 0.78F, 0.18F);
        }
    }

    public void triggerAnimation(float var1, float var2, float var3) {
        this.start(Mth.clamp(var1, 0.0F, 1.0F), Mth.clamp(var2, 0.0F, 1.0F), Mth.clamp(var3, 0.0F, 1.0F));
    }

    public boolean canTriggerNewAnimation() {
        return !this.everStarted || MotionClock.now() - this.startMs >= COOLDOWN_MS;
    }

    private static boolean enabled() {
        return Config.particleEffectEnabled("damage_vignette");
    }

    private void start(float var1, float var2, float var3) {
        if (enabled()) {
            this.red = var1;
            this.green = var2;
            this.blue = var3;
            this.startMs = MotionClock.now();
            this.active = true;
            this.everStarted = true;
        }
    }

    private void tick(Minecraft var1) {
        if (!enabled()) {
            this.resetTracking();
        } else {
            LocalPlayer var2 = var1.player;
            if (var1.level != null && var2 != null) {
                float var3 = var2.getHealth();
                float var4 = var2.getAbsorptionAmount();
                if (this.tracking && (!var2.getUUID().equals(this.trackedPlayer) || var2.tickCount < this.lastTickCount)) {
                    this.resetTracking();
                }

                boolean var5 = this.lastHealth - var3 > 0.01F || this.lastAbsorption - var4 > 0.01F && var2.hurtTime > 0;
                if (this.tracking && var5 && this.canTriggerNewAnimation()) {
                    this.start(0.882F, 0.0F, 0.0F);
                }

                this.tracking = true;
                this.trackedPlayer = var2.getUUID();
                this.lastTickCount = var2.tickCount;
                this.lastHealth = var3;
                this.lastAbsorption = var4;
            } else {
                this.resetTracking();
            }
        }
    }

    private void resetTracking() {
        this.tracking = false;
        this.trackedPlayer = null;
        this.active = false;
    }

    private void render(GuiGraphicsExtractor var1, DeltaTracker var2) {
        if (this.active && enabled()) {
            float var3 = (float)(MotionClock.now() - this.startMs) / 1000.0F;
            if (var3 >= 1.0F) {
                this.active = false;
            } else {
                float var13;
                float var4 = (var13 = Math.max(0.0F, var3)) * (2.0F - var13);
                float var5 = 1.0F - var4;
                if (!(var5 <= 0.01F)) {
                    int var6 = var1.guiWidth();
                    int var7 = var1.guiHeight();
                    int var8 = var6 / 2;
                    int var9 = var6 - var8;
                    float var10 = var4 * (var6 / 2.0F) * 0.5F;
                    int var11 = ARGB.colorFromFloat(var5, this.red, this.green, this.blue);
                    Matrix3x2fStack var12 = var1.pose();
                    var12.pushMatrix();
                    var12.translate(-var10, 0.0F);
                    var1.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 0.0F, 0.0F, var8, var7, 64, 256, 256, 256, var11);
                    var12.popMatrix();
                    var12.pushMatrix();
                    var12.translate(var10, 0.0F);
                    var1.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, var8, 0, 192.0F, 0.0F, var9, var7, 64, 256, 256, 256, var11);
                    var12.popMatrix();
                }
            }
        }
    }
}
