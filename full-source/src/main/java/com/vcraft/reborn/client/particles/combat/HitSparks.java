package com.vcraft.reborn.client.particles.combat;

import com.vcraft.reborn.client.ArrowHitPlayerTracker;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.interact.FxField;
import com.vcraft.reborn.client.interact.Shape;
import com.vcraft.reborn.client.performance.Config;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class HitSparks {
    private static final int AMBER = -15750;
    private static final int PEACH = -8784;
    private static final int WHITE = -2326;
    private static final long DEDUPE_TICKS = 2L;
    private static final Int2LongOpenHashMap lastArrowBurst = new Int2LongOpenHashMap();

    private HitSparks() {
    }

    public static void forgetArrows() {
        lastArrowBurst.clear();
    }

    public static void initialize() {
        ArrowHitPlayerTracker.addCallback("hit_sparks", (var0, var1) -> impact(var1.hitPosition(), var1.incomingDirection().reverse()));
    }

    public static boolean enabled() {
        Config.get();
        return Config.particleEffectEnabled("crit_spark");
    }

    public static void meleeHit(Entity var0, Entity var1) {
        Vec3 var2 = hitPoint(var0, var1);
        Vec3 var3 = towardAttacker(var0, var2, var1);
        burst(var2, var3, 12.0F, 0.42F, 0.05F, 10, 20);
        flash(var2, 0.75F, -2326, 3);
        puffs(var2, 4);
    }

    public static void meleeCrit(Entity var0) {
        Minecraft var1 = Minecraft.getInstance();
        Vec3 var2 = hitPoint(var0, var1.player);
        Vec3 var3 = towardAttacker(var0, var2, var1.player);
        burst(var2, var3, 26.0F, 0.68F, 0.075F, 14, 28);
        flash(var2, 1.25F, -8784, 4);
        embers(var2, var3, 10);
        puffs(var2, 6);
    }

    public static void impact(Vec3 var0, Vec3 var1) {
        burst(var0, var1, 20.0F, 0.45F, 0.05F, 10, 22);
        flash(var0, 0.7F, -2326, 3);
    }

    public static void arrowImpact(Entity var0, Vec3 var1, Vec3 var2) {
        Minecraft var5 = Minecraft.getInstance();
        if (var5.level != null) {
            long var6 = var5.level.getGameTime();
            if (var6 - lastArrowBurst.getOrDefault(var0.getId(), Long.MIN_VALUE) > 2L) {
                lastArrowBurst.put(var0.getId(), var6);
                if (lastArrowBurst.size() > 256) {
                    lastArrowBurst.int2LongEntrySet().removeIf(var2x -> var6 - var2x.getLongValue() > 40L);
                }

                impact(var1, var2);
            }
        }
    }

    private static Vec3 hitPoint(Entity var0, Entity var1) {
        Vec3 var2 = new Vec3(var0.getX(), var0.getY() + var0.getBbHeight() * 0.65, var0.getZ());
        if (var1 != null && var1 != var0) {
            Vec3 var3 = var1.getEyePosition().subtract(var2);
            var3 = new Vec3(var3.x, 0.0, var3.z);
            return var3.lengthSqr() < 1.0E-6 ? var2 : var2.add(var3.normalize().scale(var0.getBbWidth() * 0.5));
        } else {
            return var2;
        }
    }

    private static Vec3 towardAttacker(Entity var0, Vec3 var1, Entity var2) {
        Vec3 var3 = var2 != null && var2 != var0
            ? var2.getEyePosition().subtract(var1)
            : Minecraft.getInstance().gameRenderer.mainCamera().position().subtract(var1);
        return var3.lengthSqr() < 1.0E-4 ? var0.getLookAngle().reverse() : var3;
    }

    private static void burst(Vec3 var0, Vec3 var1, float var2, float var3, float var4, int var5, int var6) {
        if (enabled()) {
            float var7 = Fx.amount("crit_spark", var0.x, var0.y, var0.z);
            int var8 = Math.max(var7 > 0.0F ? 6 : 0, Fx.count(var2, var7));
            if (var8 != 0 && !(var1.lengthSqr() < 1.0E-8)) {
                Vec3 var9 = var1.normalize();
                Vec3 var10 = Math.abs(var9.y) < 0.95 ? new Vec3(0.0, 1.0, 0.0) : new Vec3(1.0, 0.0, 0.0);
                Vec3 var11 = var9.cross(var10).normalize();
                Vec3 var12 = var9.cross(var11);

                for (int var13 = 0; var13 < var8; var13++) {
                    float var14 = 0.15F + 0.85F * Fx.RANDOM.nextFloat();
                    float var15 = Mth.sqrt(1.0F - var14 * var14);
                    float var16 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
                    double var17 = var9.x * var14 + (var11.x * Mth.cos(var16) + var12.x * Mth.sin(var16)) * var15;
                    double var19 = var9.y * var14 + (var11.y * Mth.cos(var16) + var12.y * Mth.sin(var16)) * var15 + 0.25;
                    double var21 = var9.z * var14 + (var11.z * Mth.cos(var16) + var12.z * Mth.sin(var16)) * var15;
                    float var23 = var3 * Fx.range(0.6F, 1.4F);
                    int var24 = Fx.RANDOM.nextInt(4);
                    int var25 = var24 == 0 ? -2326 : (var24 == 1 ? -8784 : -15750);
                    FxField.spawn(
                        Shape.STREAK,
                        var0.x,
                        var0.y,
                        var0.z,
                        (float)var17 * var23,
                        (float)var19 * var23,
                        (float)var21 * var23,
                        var4 * Fx.range(0.8F, 1.4F),
                        var25,
                        0.035F,
                        0.16F,
                        0.35F,
                        0.0F,
                        var5 + Fx.RANDOM.nextInt(Math.max(1, var6 - var5)),
                        true,
                        false
                    );
                }
            }
        }
    }

    private static void flash(Vec3 var0, float var1, int var2, int var3) {
        if (enabled() && !(Fx.amount("crit_spark", var0.x, var0.y, var0.z) <= 0.0F)) {
            FxField.spawn(Shape.GLOW, var0.x, var0.y, var0.z, 0.0F, 0.0F, 0.0F, var1, var2, 0.0F, 0.0F, 0.0F, 0.0F, var3, true, false);
        }
    }

    private static void embers(Vec3 var0, Vec3 var1, int var2) {
        float var3 = Fx.amount("crit_spark", var0.x, var0.y, var0.z);
        int var4 = Fx.count(var2, var3);
        Vec3 var5 = var1.lengthSqr() > 1.0E-8 ? var1.normalize() : Vec3.ZERO;

        for (int var6 = 0; var6 < var4; var6++) {
            int var7 = FxField.spawn(
                Shape.GLOW,
                var0.x,
                var0.y,
                var0.z,
                (float)var5.x * 0.08F + Fx.signed(0.09F),
                Fx.range(0.02F, 0.12F),
                (float)var5.z * 0.08F + Fx.signed(0.09F),
                Fx.range(0.06F, 0.11F),
                Fx.RANDOM.nextBoolean() ? -15750 : -8784,
                0.012F,
                0.08F,
                0.0F,
                0.0F,
                Fx.RANDOM.nextInt(14) + 22,
                true,
                false
            );
            if (var7 >= 0) {
                FxField.pulse(var7);
            }
        }
    }

    private static void puffs(Vec3 var0, int var1) {
        float var2 = Fx.amount("crit_spark", var0.x, var0.y, var0.z);
        int var3 = Fx.count(var1, var2);

        for (int var4 = 0; var4 < var3; var4++) {
            FxField.spawn(
                Shape.CUBE,
                var0.x + Fx.signed(0.15F),
                var0.y + Fx.signed(0.2F),
                var0.z + Fx.signed(0.15F),
                Fx.signed(0.08F),
                Fx.range(0.02F, 0.1F),
                Fx.signed(0.08F),
                Fx.range(0.04F, 0.07F),
                Fx.shade(-1514794, Fx.range(0.8F, 1.0F)),
                0.02F,
                0.3F,
                0.2F,
                0.0F,
                Fx.RANDOM.nextInt(8) + 10,
                false,
                false
            );
        }
    }
}
