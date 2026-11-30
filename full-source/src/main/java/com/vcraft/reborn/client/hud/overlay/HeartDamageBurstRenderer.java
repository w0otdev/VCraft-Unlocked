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
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

@Environment(EnvType.CLIENT)
public final class HeartDamageBurstRenderer {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("vcraft", "heart_damage_burst");
    private static final HeartDamageBurstRenderer INSTANCE = new HeartDamageBurstRenderer();
    private static final int POISON_FROM = 4886578;
    private static final int POISON_TO = 11790685;
    private static final int WITHER_FROM = 4598318;
    private static final int WITHER_TO = 9459808;
    private static final int FROZEN = -5703681;
    private static final int MOUNT = -2464212;
    private final HeartSparks sparks = new HeartSparks();
    private boolean registered;
    private boolean tracking;
    private float lastHealth;
    private float lastAbsorption;
    private int vehicleId = -1;
    private float lastVehicleHealth;

    private HeartDamageBurstRenderer() {
    }

    public static HeartDamageBurstRenderer getInstance() {
        return INSTANCE;
    }

    public void registerEvents() {
        if (!this.registered) {
            this.registered = true;
            ClientTickEvents.END_CLIENT_TICK.register(this::tick);
            HudElementRegistry.attachElementAfter(VanillaHudElements.MOUNT_HEALTH, ID, this::render);
        }
    }

    private void tick(Minecraft var1) {
        LocalPlayer var2 = var1.player;
        if (!Config.particleEffectEnabled("heart_damage_burst") || var1.level == null || var2 == null) {
            this.reset();
        } else if (!var1.isPaused() && !var2.isCreative() && !var2.isSpectator()) {
            int var3 = var1.getWindow().getGuiScaledWidth();
            int var4 = var1.getWindow().getGuiScaledHeight();
            this.tickPlayer(var2, var3, var4);
            this.tickMount(var2, var3, var4);
        }
    }

    private void tickPlayer(LocalPlayer var1, int var2, int var3) {
        float var4 = var1.getHealth();
        float var5 = var1.getAbsorptionAmount();
        if (this.tracking && (var4 < this.lastHealth - 0.01F || var5 < this.lastAbsorption - 0.01F)) {
            int var6 = Hearts.ceilHalf(var1.getMaxHealth());
            int var7 = var6 + Math.max(Hearts.ceilHalf(this.lastAbsorption), Hearts.ceilHalf(var5));
            int var8 = (int)Math.ceil(var7 / 10.0);

            for (int var9 = 0; var9 < var7; var9++) {
                boolean var10 = var9 >= var6;
                int var11 = var10 ? Hearts.state(this.lastAbsorption, var9 - var6) : Hearts.state(this.lastHealth, var9);
                int var12 = var10 ? Hearts.state(var5, var9 - var6) : Hearts.state(var4, var9);
                if (Hearts.lost(var11, var12)) {
                    this.sparks.burst(Hearts.centreX(var2, var9), Hearts.centreY(var3, var9, var8), paletteFor(var1, var10));
                }
            }
        }

        this.tracking = true;
        this.lastHealth = var4;
        this.lastAbsorption = var5;
    }

    private void tickMount(LocalPlayer var1, int var2, int var3) {
        Entity var5 = var1.getVehicle();
        LivingEntity var4;
        if (var5 instanceof LivingEntity && (var4 = (LivingEntity)var5).showVehicleHealth()) {
            float var6 = var4.getHealth();
            if (var4.getId() != this.vehicleId) {
                this.vehicleId = var4.getId();
                this.lastVehicleHealth = var6;
            } else {
                if (var6 < this.lastVehicleHealth - 0.01F) {
                    int var7 = Math.min(30, (int)Math.floor((var4.getMaxHealth() + 0.5F) / 2.0F));

                    for (int var8 = 0; var8 < var7; var8++) {
                        if (Hearts.lost(Hearts.state(this.lastVehicleHealth, var8), Hearts.state(var6, var8))) {
                            this.sparks.burst(Hearts.mountCentreX(var2, var8), Hearts.mountCentreY(var3, var8), var0 -> -2464212);
                        }
                    }
                }

                this.lastVehicleHealth = var6;
            }
        } else {
            this.vehicleId = -1;
        }
    }

    private static HeartSparks.Palette paletteFor(LocalPlayer var0, boolean var1) {
        if (var1) {
            return HeartSparks::golden;
        } else if (var0.hasEffect(MobEffects.WITHER)) {
            return var0x -> HeartSparks.between(var0x, 4598318, 9459808);
        } else if (var0.hasEffect(MobEffects.POISON)) {
            return var0x -> HeartSparks.between(var0x, 4886578, 11790685);
        } else {
            return var0.isFullyFrozen() ? var0x -> -5703681 : HeartDamageBurstRenderer::normal;
        }
    }

    private static int normal(RandomSource var0) {
        float var1 = 0.9F + 0.1F * var0.nextFloat();
        float var2 = 0.15F + 0.15F * var0.nextFloat();
        float var3 = 0.2F + 0.1F * var0.nextFloat();
        return ARGB.colorFromFloat(1.0F, var1, var2, var3);
    }

    private void render(GuiGraphicsExtractor var1, DeltaTracker var2) {
        this.sparks.render(var1);
    }

    private void reset() {
        this.tracking = false;
        this.vehicleId = -1;
        this.sparks.clear();
    }
}
