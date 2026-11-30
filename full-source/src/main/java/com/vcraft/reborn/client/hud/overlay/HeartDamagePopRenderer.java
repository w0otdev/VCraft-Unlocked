package com.vcraft.reborn.client.hud.overlay;

import com.vcraft.reborn.client.motion.MotionClock;
import com.vcraft.reborn.client.performance.Config;
import java.util.ArrayList;
import java.util.List;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

@Environment(EnvType.CLIENT)
public final class HeartDamagePopRenderer {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("vcraft", "heart_damage_pop");
    private static final HeartDamagePopRenderer INSTANCE = new HeartDamagePopRenderer();
    private static final int FRAME = 11;
    private static final int SHEET_WIDTH = 55;
    private static final int VARIANT_NORMAL = 0;
    private static final int VARIANT_GOLD = 1;
    private static final int VARIANT_WITHER = 2;
    private static final int VARIANT_POISON = 3;
    private static final int VARIANT_FROZEN = 4;
    private static final int VARIANT_VEHICLE = 5;
    private static final String[] PREFIXES = new String[]{"", "gold_", "wither_", "poison_", "frozen_", "vehicle_"};
    private static final int POP_FULL_TO_EMPTY = 0;
    private static final int POP_FULL_TO_HALF = 1;
    private static final int POP_HALF_TO_EMPTY = 2;
    private static final String[] SUFFIXES = new String[]{"pop_heart", "pop_heart_half_right", "pop_heart_half"};
    private static final Identifier[][] TEXTURES = new Identifier[PREFIXES.length][SUFFIXES.length];
    private final List<HeartDamagePopRenderer.Pop> pops = new ArrayList<>();
    private final RandomSource random = RandomSource.create();
    private boolean registered;
    private boolean tracking;
    private int grace;
    private int playerId = -1;
    private float lastHealth;
    private float lastAbsorption;
    private int vehicleId = -1;
    private float lastVehicleHealth;

    private HeartDamagePopRenderer() {
    }

    public static HeartDamagePopRenderer getInstance() {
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
        if (Config.particleEffectEnabled("heart_damage_pop") && var1.level != null && var2 != null) {
            if (var2.getId() != this.playerId) {
                this.reset();
                this.playerId = var2.getId();
            }

            if (!var1.isPaused() && !var2.isCreative() && !var2.isSpectator()) {
                int var3 = var1.getWindow().getGuiScaledWidth();
                int var4 = var1.getWindow().getGuiScaledHeight();
                this.tickPlayer(var2, var3, var4);
                this.tickMount(var2, var3, var4);
            }
        } else {
            this.reset();
        }
    }

    private void tickPlayer(LocalPlayer var1, int var2, int var3) {
        float var4 = var1.getHealth();
        float var5 = var1.getAbsorptionAmount();
        if (!this.tracking) {
            this.tracking = true;
            this.grace = 1;
        } else if (this.grace > 0) {
            this.grace--;
        } else if (var4 < this.lastHealth - 0.01F || var5 < this.lastAbsorption - 0.01F) {
            int var6 = Hearts.ceilHalf(var1.getMaxHealth());
            int var7 = var6 + Math.max(Hearts.ceilHalf(this.lastAbsorption), Hearts.ceilHalf(var5));
            int var8 = (int)Math.ceil(var7 / 10.0);
            int var9 = playerVariant(var1);

            for (int var10 = 0; var10 < var7; var10++) {
                boolean var12 = var10 >= var6;
                int var13 = var12 ? Hearts.state(this.lastAbsorption, var10 - var6) : Hearts.state(this.lastHealth, var10);
                int var14 = popKind(var13, var12 ? Hearts.state(var5, var10 - var6) : Hearts.state(var4, var10));
                if (var14 >= 0) {
                    float var15 = Hearts.centreY(var3, var10, var8) + (var12 ? 2.0F : 0.0F);
                    this.spawn(Hearts.centreX(var2, var10), var15, var12 ? 1 : var9, var14);
                }
            }
        }

        this.lastHealth = var4;
        this.lastAbsorption = var5;
    }

    private void tickMount(LocalPlayer var1, int var2, int var3) {
        if (!(var1.getVehicle() instanceof LivingEntity var5)) {
            this.vehicleId = -1;
        } else {
            float var6 = var5.getHealth();
            if (var5.getId() != this.vehicleId) {
                this.vehicleId = var5.getId();
                this.lastVehicleHealth = var6;
            } else {
                if (var6 < this.lastVehicleHealth - 0.01F) {
                    int var7 = var5.showVehicleHealth() ? Math.min(30, (int)Math.floor((var5.getMaxHealth() + 0.5F) / 2.0F)) : 0;

                    for (int var8 = 0; var8 < var7; var8++) {
                        int var9 = popKind(Hearts.state(this.lastVehicleHealth, var8), Hearts.state(var6, var8));
                        if (var9 >= 0) {
                            this.spawn(Hearts.mountCentreX(var2, var8), Hearts.mountCentreY(var3, var8), 5, var9);
                        }
                    }
                }

                this.lastVehicleHealth = var6;
            }
        }
    }

    private static int playerVariant(LocalPlayer var0) {
        if (var0.hasEffect(MobEffects.WITHER)) {
            return 2;
        } else if (var0.hasEffect(MobEffects.POISON)) {
            return 3;
        } else {
            return var0.isFullyFrozen() ? 4 : 0;
        }
    }

    private static int popKind(int var0, int var1) {
        if (var0 == 2 && var1 == 0) {
            return 0;
        } else if (var0 == 2 && var1 == 1) {
            return 1;
        } else {
            return var0 == 1 && var1 == 0 ? 2 : -1;
        }
    }

    private void spawn(float var1, float var2, int var3, int var4) {
        float var5 = 1.12F + 0.4F * this.random.nextFloat();
        this.pops.add(new HeartDamagePopRenderer.Pop(var1 + 0.4F, var2 + 0.4F, TEXTURES[var3][var4], MotionClock.now(), var5));
    }

    private void render(GuiGraphicsExtractor var1, DeltaTracker var2) {
        if (!this.pops.isEmpty()) {
            long var3 = MotionClock.now();

            for (int var5 = this.pops.size() - 1; var5 >= 0; var5--) {
                HeartDamagePopRenderer.Pop var6 = this.pops.get(var5);
                float var7 = (float)(var3 - var6.bornMs) / 1000.0F / var6.duration;
                if (var7 >= 1.0F) {
                    this.pops.remove(var5);
                } else {
                    int var8 = Math.min(4, (int)Math.floor(var7 * 10.0F));
                    int var9 = Math.round(var6.centreX - 5.5F);
                    int var10 = Math.round(var6.centreY - 5.5F);
                    var1.blit(RenderPipelines.GUI_TEXTURED, var6.texture, var9, var10, var8 * 11, 0.0F, 11, 11, 55, 11);
                }
            }
        }
    }

    private void reset() {
        this.tracking = false;
        this.grace = 0;
        this.playerId = -1;
        this.vehicleId = -1;
        this.pops.clear();
    }

    static {
        for (int var0 = 0; var0 < PREFIXES.length; var0++) {
            for (int var1 = 0; var1 < SUFFIXES.length; var1++) {
                TEXTURES[var0][var1] = Identifier.fromNamespaceAndPath(
                    "vcraft-reborn", "textures/overlay/player_heart/" + PREFIXES[var0] + SUFFIXES[var1] + ".png"
                );
            }
        }
    }

    private record Pop(float centreX, float centreY, Identifier texture, long bornMs, float duration) {
    }
}
