package com.vcraft.reborn.client.particles.armor;

import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.Particles;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@Environment(EnvType.CLIENT)
public final class ArmorProtectionSparkle extends WorldEffect {
    private static final ArmorProtectionSparkle INSTANCE = new ArmorProtectionSparkle();
    private static final Identifier[] FRAMES = new Identifier[6];
    private static final EquipmentSlot[] SLOTS = new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
    private static final float[] HEIGHTS = new float[]{0.2F, 0.9F, 1.3F, 1.8F};
    private static final int LIFE = 16;
    private static final double MAX_DISTANCE = 96.0;
    private static final Set<Item> METAL_ARMOR = Set.of(
        Items.CHAINMAIL_HELMET,
        Items.CHAINMAIL_CHESTPLATE,
        Items.CHAINMAIL_LEGGINGS,
        Items.CHAINMAIL_BOOTS,
        Items.IRON_HELMET,
        Items.IRON_CHESTPLATE,
        Items.IRON_LEGGINGS,
        Items.IRON_BOOTS,
        Items.GOLDEN_HELMET,
        Items.GOLDEN_CHESTPLATE,
        Items.GOLDEN_LEGGINGS,
        Items.GOLDEN_BOOTS,
        Items.DIAMOND_HELMET,
        Items.DIAMOND_CHESTPLATE,
        Items.DIAMOND_LEGGINGS,
        Items.DIAMOND_BOOTS,
        Items.COPPER_HELMET,
        Items.COPPER_CHESTPLATE,
        Items.COPPER_LEGGINGS,
        Items.COPPER_BOOTS,
        Items.NETHERITE_HELMET,
        Items.NETHERITE_CHESTPLATE,
        Items.NETHERITE_LEGGINGS,
        Items.NETHERITE_BOOTS
    );
    private final Int2ObjectOpenHashMap<int[]> timers = new Int2ObjectOpenHashMap<>();
    private final List<ArmorProtectionSparkle.Sparkle> sparkles = new ArrayList<>();

    private ArmorProtectionSparkle() {
    }

    public static ArmorProtectionSparkle getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "armor_protection_sparkle";
    }

    @Override
    protected void clear() {
        this.timers.clear();
        this.sparkles.clear();
    }

    public void onEntityRemoved(int var1) {
        this.timers.remove(var1);
    }

    public void onLevelChanged() {
        this.clear();
    }

    public void tickLivingEntity(LivingEntity var1) {
        Minecraft var2 = Minecraft.getInstance();
        if (this.enabled() && Particles.clientLevel(var1.level()) != null && !var2.isPaused() && !var1.isRemoved() && var1.isAlive()) {
            if (var2.player != null && !(var1.distanceToSqr(var2.player) > 1024.0)) {
                int[] var3 = this.timers.computeIfAbsent(var1.getId(), var0 -> {
                    int[] var1x = new int[SLOTS.length];

                    for (int var2x = 0; var2x < var1x.length; var2x++) {
                        var1x[var2x] = nextDelay();
                    }

                    return var1x;
                });

                for (int var4 = 0; var4 < SLOTS.length; var4++) {
                    int var5 = var4;
                    var3[var5]--;
                    if (var3[var5] <= 0) {
                        var3[var4] = nextDelay();
                        if (isMetalArmor(var1.getItemBySlot(SLOTS[var4]))) {
                            this.spawn(var1, HEIGHTS[var4]);
                        }
                    }
                }
            }
        }
    }

    private static int nextDelay() {
        return 40 + Fx.RANDOM.nextInt(51);
    }

    private static boolean isMetalArmor(ItemStack var0) {
        return !var0.isEmpty() && METAL_ARMOR.contains(var0.getItem());
    }

    private void spawn(LivingEntity var1, float var2) {
        ArmorProtectionSparkle.Sparkle var3 = new ArmorProtectionSparkle.Sparkle();
        var3.entity = var1;
        var3.height = var2 + Fx.signed(0.075F);
        var3.angle = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
        var3.radius = Math.max(0.3F, var1.getBbWidth() * 0.5F) + Fx.range(0.1F, 0.3F);
        var3.half = Fx.range(0.2F, 0.25F) * 0.5F;
        this.sparkles.add(var3);
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        this.sparkles.removeIf(var1x -> ++var1x.age >= 16 || var1x.entity.isRemoved() || !var1x.entity.isAlive() || var1x.entity.level() != var2);
    }

    @Override
    protected void render(Frame var1) {
        for (ArmorProtectionSparkle.Sparkle var3 : this.sparkles) {
            LivingEntity var8 = var3.entity;
            if (!var1.hiddenInFirstPerson(var8)) {
                float var9 = var1.partialTick;
                float var10 = Mth.rotLerp(var9, var8.yBodyRotO, var8.yBodyRot) * (float) (Math.PI / 180.0);
                float var11 = var3.angle + var10;
                double var12 = Mth.lerp(var9, var8.xo, var8.getX()) + Mth.cos(var11) * var3.radius;
                double var4;
                double var6;
                if (var1.within(
                    var12,
                    var6 = Mth.lerp(var9, var8.yo, var8.getY()) + var3.height,
                    var4 = Mth.lerp(var9, var8.zo, var8.getZ()) + Mth.sin(var11) * var3.radius,
                    96.0
                )) {
                    float var14 = Math.min(1.0F, (var3.age + var9) / 16.0F);
                    float var15 = var14 < 0.25F ? var14 / 0.25F : (var14 > 0.75F ? (1.0F - var14) / 0.25F : 1.0F);
                    int var16 = Math.min(FRAMES.length - 1, (int)(var14 * FRAMES.length));
                    Quads.billboard(var1, var1.additive(FRAMES[var16]), var12, var6, var4, var3.half, 0.0F, 16777215, var15, 15728880);
                }
            }
        }
    }

    static {
        for (int var0 = 0; var0 < FRAMES.length; var0++) {
            FRAMES[var0] = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/sparkle_" + var0 + ".png");
        }
    }

    private static final class Sparkle {
        LivingEntity entity;
        float height;
        float angle;
        float radius;
        float half;
        int age;
    }
}
