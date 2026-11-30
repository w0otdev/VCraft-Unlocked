package com.vcraft.reborn.client.hud.overlay;

import com.vcraft.reborn.client.performance.Config;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.alchemy.PotionContents;

@Environment(EnvType.CLIENT)
public final class PickupEffectRenderer {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("vcraft-reborn", "pickup_effect");
    private static final Identifier GLOW = HeartSparks.GLOW;
    private static final PickupEffectRenderer INSTANCE = new PickupEffectRenderer();
    private static final int HOTBAR_SLOTS = 9;
    private static final int PENDING_TICKS = 2;
    private final List<PickupEffectRenderer.Pending> pending = new ArrayList<>();
    private final List<PickupEffectRenderer.Particle> particles = new ArrayList<>();
    private final ItemStack[] lastHotbar = new ItemStack[9];
    private final RandomSource random = RandomSource.create();
    private boolean registered;
    private boolean snapshotTaken;

    private PickupEffectRenderer() {
    }

    public static PickupEffectRenderer getInstance() {
        return INSTANCE;
    }

    public void registerEvents() {
        if (!this.registered) {
            this.registered = true;
            ClientTickEvents.END_CLIENT_TICK.register(this::tick);
            ClientPlayConnectionEvents.DISCONNECT.register((var1, var2) -> this.reset());
            HudElementRegistry.addLast(ID, this::render);
        }
    }

    public void onEntityPickup(ClientLevel var1, int var2, int var3, int var4) {
        Entity var5;
        if (var1 != null && (var5 = var1.getEntity(var3)) instanceof LocalPlayer) {
            LocalPlayer var6 = (LocalPlayer)var5;
            var5 = var1.getEntity(var2);
            if (var5 instanceof ItemEntity var7) {
                this.queue(var7.getItem(), var4);
            } else if (var5 instanceof AbstractArrow var9) {
                this.queue(var9.getPickupItemStackOrigin(), var4);
            } else if (var5 instanceof ExperienceOrb && Config.particleEffectEnabled("xp_gain") && !var6.getAbilities().instabuild) {
                this.spawnXp();
            }
        }
    }

    private void queue(ItemStack var1, int var2) {
        if (!var1.isEmpty() && var2 > 0 && Config.particleEffectEnabled("hotbar_slot_gain")) {
            this.pending.add(new PickupEffectRenderer.Pending(var1.copyWithCount(1), var2));
        }
    }

    private void tick(Minecraft var1) {
        if (!var1.isPaused()) {
            LocalPlayer var3 = var1.player;
            if (var3 != null && var1.level != null) {
                if (!Config.particleEffectEnabled("hotbar_slot_gain")) {
                    this.pending.clear();
                }

                Inventory var4 = var3.getInventory();
                if (this.snapshotTaken) {
                    for (int var2 = 0; var2 < 9; var2++) {
                        ItemStack var5 = var4.getItem(var2);
                        int var6 = gain(this.lastHotbar[var2], var5);
                        if (var6 > 0 && this.consume(var5, var6)) {
                            this.spawnItem(var2, var5);
                        }
                    }

                    for (int var7 = this.pending.size() - 1; var7 >= 0; var7--) {
                        Object var9 = this.pending.get(var7);
                        ((PickupEffectRenderer.Pending)var9).age++;
                        if (((PickupEffectRenderer.Pending)var9).remaining <= 0 || ((PickupEffectRenderer.Pending)var9).age >= 2) {
                            this.pending.remove(var7);
                        }
                    }
                }

                for (int var8 = 0; var8 < 9; var8++) {
                    this.lastHotbar[var8] = var4.getItem(var8).copy();
                }

                this.snapshotTaken = true;
            } else {
                this.reset();
            }
        }
    }

    private static int gain(ItemStack var0, ItemStack var1) {
        if (var1.isEmpty()) {
            return 0;
        } else if (var0.isEmpty()) {
            return var1.getCount();
        } else {
            return ItemStack.isSameItemSameComponents(var0, var1) ? var1.getCount() - var0.getCount() : 0;
        }
    }

    private boolean consume(ItemStack var1, int var2) {
        int var3 = 0;

        for (PickupEffectRenderer.Pending var5 : this.pending) {
            if (var3 >= var2) {
                break;
            }

            if (var5.remaining > 0 && ItemStack.isSameItemSameComponents(var5.stack, var1)) {
                int var6 = Math.min(var5.remaining, var2 - var3);
                var5.remaining -= var6;
                var3 += var6;
            }
        }

        return var3 > 0;
    }

    private void spawnItem(int var1, ItemStack var2) {
        Minecraft var3 = Minecraft.getInstance();
        int var4 = var3.getWindow().getGuiScaledWidth();
        int var5 = var3.getWindow().getGuiScaledHeight();
        float var6 = (var4 - 182) / 2 + 20 * var1 + 10;
        float var7 = var5 - 18;
        boolean var8 = isEnchantedLike(var2);
        int var9 = colorOf(var2, var8);
        long var10 = System.currentTimeMillis();

        for (int var12 = 0; var12 < 5; var12++) {
            this.particles
                .add(
                    new PickupEffectRenderer.Particle(
                        false,
                        var10,
                        450.0F * this.range(0.8F, 1.25F),
                        var6 + this.range(-30.0F, 30.0F),
                        var5 + this.range(10.0F, 20.0F),
                        var6 + this.range(-4.0F, 4.0F),
                        var7 + this.range(-4.0F, 4.0F),
                        6.0F,
                        10.0F,
                        var9
                    )
                );
        }

        if (var8) {
            int var14 = ARGB.colorFromFloat(
                1.0F, Math.min(1.0F, ARGB.redFloat(var9) + 0.1F), Math.min(1.0F, ARGB.greenFloat(var9) + 0.05F), Math.min(1.0F, ARGB.blueFloat(var9) + 0.12F)
            );

            for (int var13 = 0; var13 < 4; var13++) {
                this.particles
                    .add(
                        new PickupEffectRenderer.Particle(
                            false,
                            var10,
                            450.0F * this.range(0.8F, 1.25F),
                            var6 + this.range(-26.0F, 26.0F),
                            var5 + this.range(4.0F, 18.0F),
                            var6 + this.range(-5.5F, 5.5F),
                            var7 + this.range(-5.5F, 5.5F),
                            7.0F,
                            12.0F,
                            var14
                        )
                    );
            }
        }
    }

    private void spawnXp() {
        Minecraft var1 = Minecraft.getInstance();
        int var2 = var1.getWindow().getGuiScaledWidth();
        int var3 = var1.getWindow().getGuiScaledHeight();
        float var4 = var2 / 2.0F;
        float var5 = var3 - 30;
        int var6 = ARGB.colorFromFloat(1.0F, 0.5F, 1.0F, 0.13F);
        long var7 = System.currentTimeMillis();

        for (int var9 = 0; var9 < 5; var9++) {
            this.particles
                .add(
                    new PickupEffectRenderer.Particle(
                        true,
                        var7,
                        550.0F * this.range(0.85F, 1.2F),
                        var4 + this.range(-40.0F, 40.0F),
                        var3 + this.range(8.0F, 20.0F),
                        var4 + this.range(-5.0F, 5.0F),
                        var5 + this.range(-5.0F, 5.0F),
                        5.0F,
                        9.0F,
                        var6
                    )
                );
        }
    }

    private static boolean isEnchantedLike(ItemStack var0) {
        if (var0.hasFoil() || var0.isEnchanted()) {
            return true;
        }

        if (var0.is(Items.ENCHANTED_BOOK) || var0.is(Items.EXPERIENCE_BOTTLE) || var0.is(Items.NETHER_STAR) || var0.is(Items.ENCHANTED_GOLDEN_APPLE)) {
            return true;
        }

        if (!var0.is(Items.POTION) && !var0.is(Items.SPLASH_POTION) && !var0.is(Items.LINGERING_POTION)) {
            return false;
        }

        PotionContents var1 = var0.get(DataComponents.POTION_CONTENTS);
        return var1 != null && var1.hasEffects();
    }

    private static int colorOf(ItemStack var0, boolean var1) {
        if (var1) {
            return ARGB.colorFromFloat(1.0F, 0.96F, 0.32F, 1.0F);
        } else if (var0.is(Items.IRON_INGOT)) {
            return -1;
        } else if (var0.is(Items.GOLD_INGOT)) {
            return ARGB.colorFromFloat(1.0F, 1.0F, 1.0F, 0.41F);
        } else if (var0.is(Items.DIAMOND)) {
            return ARGB.colorFromFloat(1.0F, 0.54F, 1.0F, 1.0F);
        } else if (var0.is(Items.EMERALD)) {
            return ARGB.colorFromFloat(1.0F, 0.13F, 0.78F, 0.3F);
        } else {
            Rarity var2 = var0.getRarity();
            if (var2 == Rarity.UNCOMMON) {
                return ARGB.colorFromFloat(1.0F, 0.4F, 1.0F, 0.4F);
            } else if (var2 == Rarity.RARE) {
                return ARGB.colorFromFloat(1.0F, 0.45F, 0.65F, 1.0F);
            } else {
                return var2 == Rarity.EPIC ? ARGB.colorFromFloat(1.0F, 0.85F, 0.45F, 1.0F) : ARGB.colorFromFloat(1.0F, 0.95F, 0.95F, 0.95F);
            }
        }
    }

    private void render(GuiGraphicsExtractor var1, DeltaTracker var2) {
        if (!this.particles.isEmpty() && Minecraft.getInstance().gui.screen() == null) {
            boolean var3 = Config.particleEffectEnabled("hotbar_slot_gain");
            boolean var4 = Config.particleEffectEnabled("xp_gain");
            long var5 = System.currentTimeMillis();

            for (int var7 = this.particles.size() - 1; var7 >= 0; var7--) {
                PickupEffectRenderer.Particle var8 = this.particles.get(var7);
                float var9 = (float)(var5 - var8.bornMs) / var8.durationMs;
                if (!(var9 >= 1.0F) && (!var8.xp ? var3 : var4)) {
                    float var10 = 1.0F - Math.max(0.0F, var9);
                    if (!(var10 <= 0.01F)) {
                        float var11 = easeOutCubic(var9);
                        float var12 = var8.startX + (var8.endX - var8.startX) * var11;
                        float var13 = var8.startY + (var8.endY - var8.startY) * var11;
                        float var14 = var8.size0 + (var8.size1 - var8.size0) * var11;
                        int var15 = Math.round(var14);
                        if (var15 > 0) {
                            int var16 = Math.round(var12) - var15 / 2;
                            int var17 = Math.round(var13) - var15 / 2;
                            var1.blit(RenderPipelines.GUI_TEXTURED, GLOW, var16, var17, 0.0F, 0.0F, var15, var15, 16, 16, 16, 16, ARGB.color(var10, var8.rgb));
                        }
                    }
                } else {
                    this.particles.remove(var7);
                }
            }
        }
    }

    private void reset() {
        this.pending.clear();
        this.particles.clear();
        this.snapshotTaken = false;

        for (int var1 = 0; var1 < 9; var1++) {
            this.lastHotbar[var1] = null;
        }
    }

    private float range(float var1, float var2) {
        return var1 + (var2 - var1) * this.random.nextFloat();
    }

    private static float easeOutCubic(float var0) {
        return 1.0F - (float)Math.pow(1.0F - var0, 3.0);
    }

    private record Particle(boolean xp, long bornMs, float durationMs, float startX, float startY, float endX, float endY, float size0, float size1, int rgb) {
    }

    private static final class Pending {
        final ItemStack stack;
        int remaining;
        int age;

        Pending(ItemStack var1, int var2) {
            this.stack = var1;
            this.remaining = var2;
        }
    }
}
