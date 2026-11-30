package com.vcraft.reborn.client.hud.overlay;

import com.vcraft.reborn.client.performance.Config;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

@Environment(EnvType.CLIENT)
public final class AbsorptionHeartsEffectRenderer {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("vcraft-reborn", "absorption_hearts_effect");
    private static final AbsorptionHeartsEffectRenderer INSTANCE = new AbsorptionHeartsEffectRenderer();
    private final HeartSparks sparks = new HeartSparks();
    private boolean registered;
    private boolean tracking;
    private float lastAbsorption;
    private boolean lastActive;
    private int lastDuration;
    private int lastAmplifier;

    private AbsorptionHeartsEffectRenderer() {
    }

    public static AbsorptionHeartsEffectRenderer getInstance() {
        return INSTANCE;
    }

    public void registerEvents() {
        if (!this.registered) {
            this.registered = true;
            ClientTickEvents.END_CLIENT_TICK.register(this::tick);
            HudElementRegistry.attachElementAfter(VanillaHudElements.HEALTH_BAR, ID, this::render);
        }
    }

    private void tick(Minecraft var1) {
        if (!Config.particleEffectEnabled("golden_heart_gain")) {
            this.reset();
        } else {
            LocalPlayer var3 = var1.player;
            if (var1.level == null || var3 == null) {
                this.reset();
            } else if (!var1.isPaused() && !var3.isCreative() && !var3.isSpectator()) {
                float var4 = var3.getAbsorptionAmount();
                MobEffectInstance var5 = var3.getEffect(MobEffects.ABSORPTION);
                boolean var6 = var5 != null;
                int var7 = var6 ? var5.getDuration() : 0;
                int var2 = var6 ? var5.getAmplifier() : -1;
                if (this.tracking) {
                    boolean var10 = var4 > this.lastAbsorption + 0.1F;
                    boolean var9 = var6 && this.lastActive && (var7 > this.lastDuration + 1 || var2 > this.lastAmplifier);
                    if (var10 || var9) {
                        this.spawn(var1, var3, var10 ? this.lastAbsorption : var4, var4, !var10);
                    }
                }

                this.tracking = true;
                this.lastAbsorption = var4;
                this.lastActive = var6;
                this.lastDuration = var7;
                this.lastAmplifier = var2;
            }
        }
    }

    private void spawn(Minecraft var1, LocalPlayer var2, float var3, float var4, boolean var5) {
        int var6 = Hearts.ceilHalf(var4);
        if (var6 != 0) {
            int var7 = var5 ? 0 : Math.max(0, Hearts.ceilHalf(var3) - 1);
            int var8 = Math.min(20, var6 - var7);
            int var9 = Hearts.ceilHalf(var2.getMaxHealth());
            int var10 = (int)Math.ceil((var9 + var6) / 10.0);
            int var11 = var1.getWindow().getGuiScaledWidth();
            int var12 = var1.getWindow().getGuiScaledHeight();

            for (int var13 = 0; var13 < var8; var13++) {
                int var14 = var9 + var7 + var13;
                this.sparks.burst(Hearts.centreX(var11, var14), Hearts.centreY(var12, var14, var10), HeartSparks::golden);
            }
        }
    }

    private void render(GuiGraphicsExtractor var1, DeltaTracker var2) {
        LocalPlayer var3 = Minecraft.getInstance().player;
        if (var3 != null && !var3.isCreative() && !var3.isSpectator()) {
            this.sparks.render(var1);
        }
    }

    private void reset() {
        this.tracking = false;
        this.sparks.clear();
    }
}
