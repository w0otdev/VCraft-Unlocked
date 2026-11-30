package com.vcraft.reborn.client.ambient;

import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.interact.FxField;
import com.vcraft.reborn.client.interact.HeatFx;
import com.vcraft.reborn.client.interact.Material;
import com.vcraft.reborn.client.interact.Shape;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
final class MobAmbience {
    private static final double RANGE2 = 2304.0;
    private static final int WHITE = -723726;
    private static final int SNOW = -854017;
    private static final int IRON = -4278108;
    private static final int ALLAY = -13708801;
    private static final int VEX = -5849386;
    private static final int VEX_CHARGING = -2065256;
    private static final int CRYSTAL = -41729;
    private static final Int2IntMap memory = new Int2IntOpenHashMap();
    private static final Int2IntMap seen = new Int2IntOpenHashMap();

    private MobAmbience() {
    }

    static void reset() {
        memory.clear();
    }

    static void tick(Minecraft var0) {
        ClientLevel var1 = var0.level;
        if (var1 != null && !var0.isPaused()) {
            Vec3 var2 = var0.gameRenderer.mainCamera().position();
            float var3 = Fx.amount("mob_ambience", var2.x, var2.y, var2.z);
            seen.clear();

            for (Entity var5 : var1.entitiesForRendering()) {
                if (!(var5.distanceToSqr(var2) > 1024.0)) {
                    if (seen.size() >= 64) {
                        break;
                    }

                    int var7;
                    int var8 = var7 = memory.getOrDefault(var5.getId(), 0);
                    if (var5 instanceof Player var6) {
                        if (var6.deathTime == 1) {
                            deathPuff(var6);
                        }
                    } else if (var3 > 0.0F) {
                        var8 = mob(var1, var5, var7, var3);
                    }

                    if (var5 instanceof LivingEntity var9 && var9.hurtTime == var9.hurtDuration - 1 && var9.hurtDuration > 0 && var3 > 0.0F) {
                        hurt(var9, var3);
                    }

                    if (var8 != 0) {
                        seen.put(var5.getId(), var8);
                    }
                }
            }

            memory.clear();
            memory.putAll(seen);
        }
    }

    private static int mob(ClientLevel var0, Entity var1, int var2, float var3) {
        AABB var4 = var1.getBoundingBox();
        if (var1 instanceof Allay) {
            if (Fx.RANDOM.nextFloat() < 0.2F * var3) {
                mote(var4, -13708801);
            }
        } else if (var1 instanceof Vex var5) {
            if (Fx.RANDOM.nextFloat() < 0.2F * var3) {
                mote(var4, var5.isCharging() ? -2065256 : -5849386);
            }
        } else if (var1 instanceof PrimedTnt var9) {
            if (Fx.RANDOM.nextFloat() < var3) {
                HeatFx.sparks(var9.getX() + Fx.signed(0.2F), var9.getY() + 1.0, var9.getZ() + Fx.signed(0.2F), 1, 0.1F, 0.9F, false);
            }
        } else if (var1 instanceof EndCrystal) {
            if (Fx.RANDOM.nextFloat() < 0.33F * var3) {
                FxField.spawn(
                    Shape.GLOW,
                    Mth.lerp(Fx.RANDOM.nextDouble(), var4.minX, var4.maxX),
                    Mth.lerp(Fx.RANDOM.nextDouble(), var4.minY, var4.maxY),
                    Mth.lerp(Fx.RANDOM.nextDouble(), var4.minZ, var4.maxZ),
                    0.0F,
                    0.004F,
                    0.0F,
                    0.04F,
                    -41729,
                    0.0F,
                    0.05F,
                    0.0F,
                    0.0F,
                    Fx.RANDOM.nextInt(40) + 20,
                    true,
                    false
                );
            }
        } else if (var1 instanceof Snowball var10) {
            if (Fx.RANDOM.nextFloat() < 0.5F * var3) {
                FxField.spawn(
                    Shape.FLAKE,
                    var10.getX(),
                    var10.getY(),
                    var10.getZ(),
                    Fx.signed(0.01F),
                    -0.02F,
                    Fx.signed(0.01F),
                    Material.SNOW.size,
                    -854017,
                    Material.SNOW,
                    Fx.RANDOM.nextInt(15) + 15,
                    false,
                    true
                );
            }
        } else {
            if (var1 instanceof AbstractCubeMob var12) {
                boolean var13 = var12.onGround();
                if (var13 && (var2 & 1) == 0 && var12.tickCount > 5) {
                    splat(var12, var3);
                }

                return var13 ? 1 : 0;
            }

            if (var1 instanceof IronGolem var6) {
                int var7 = var6.getCrackiness().ordinal() + 1;
                int var8 = var2 >> 1 & 3;
                if (var8 != 0 && var7 > var8) {
                    chunks(var6, var3);
                }

                return var7 << 1;
            }

            Wolf var11;
            if (var1 instanceof Wolf && (var11 = (Wolf)var1).getShakeAnim(1.0F) > 0.05F && var11.getShakeAnim(1.0F) < 0.95F) {
                shake(var0, var11, var3);
            }
        }

        return 0;
    }

    private static void mote(AABB var0, int var1) {
        int var2 = FxField.spawn(
            Shape.GLOW,
            Mth.lerp(Fx.RANDOM.nextDouble(), var0.minX, var0.maxX),
            Mth.lerp(Fx.RANDOM.nextDouble(), var0.minY, var0.maxY),
            Mth.lerp(Fx.RANDOM.nextDouble(), var0.minZ, var0.maxZ),
            Fx.signed(0.01F),
            Fx.range(0.005F, 0.02F),
            Fx.signed(0.01F),
            Fx.range(0.06F, 0.11F),
            Fx.shade(var1, Fx.range(0.9F, 1.1F)),
            0.0F,
            0.04F,
            0.0F,
            0.0F,
            Fx.RANDOM.nextInt(10) + 15,
            true,
            false
        );
        FxField.swirl(var2);
    }

    private static void splat(AbstractCubeMob var0, float var1) {
        boolean var2 = var0 instanceof MagmaCube;
        int var3 = Fx.count(5.0F + var0.getSize() * 3.0F, var1);
        float var4 = 0.08F + var0.getSize() * 0.03F;

        for (int var5 = 0; var5 < var3; var5++) {
            float var6 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
            int var7 = var2 ? (Fx.RANDOM.nextBoolean() ? -12971512 : -1552356) : Fx.shade(-9584808, Fx.range(0.8F, 1.1F));
            FxField.spawn(
                Shape.CUBE,
                var0.getX() + Mth.cos(var6) * var0.getBbWidth() * 0.4,
                var0.getY() + 0.05,
                var0.getZ() + Mth.sin(var6) * var0.getBbWidth() * 0.4,
                Mth.cos(var6) * var4,
                Fx.range(0.05F, 0.15F),
                Mth.sin(var6) * var4,
                Fx.range(0.04F, 0.08F),
                var7,
                Material.MOSS,
                Fx.RANDOM.nextInt(30) + 40,
                false,
                true
            );
        }
    }

    private static void chunks(IronGolem var0, float var1) {
        int var2 = Fx.count(16.0F, var1);
        AABB var3 = var0.getBoundingBox();

        for (int var4 = 0; var4 < var2; var4++) {
            FxField.spawn(
                Shape.CUBE,
                Mth.lerp(Fx.RANDOM.nextDouble(), var3.minX, var3.maxX),
                Mth.lerp(Fx.RANDOM.nextDouble(), var3.minY + 0.5, var3.maxY),
                Mth.lerp(Fx.RANDOM.nextDouble(), var3.minZ, var3.maxZ),
                Fx.signed(0.1F),
                Fx.range(0.0F, 0.15F),
                Fx.signed(0.1F),
                Fx.range(0.05F, 0.1F),
                Fx.shade(-4278108, Fx.range(0.8F, 1.05F)),
                Material.METAL,
                Fx.RANDOM.nextInt(30) + 40,
                false,
                true
            );
        }
    }

    private static void shake(ClientLevel var0, Wolf var1, float var2) {
        int var3 = 0xFF000000 | BiomeColors.getAverageWaterColor(var0, var1.blockPosition());
        float var4 = var1.yBodyRot * (float) (Math.PI / 180.0);
        int var5 = Fx.count(2.0F, var2);

        for (int var6 = 0; var6 < var5; var6++) {
            float var7 = var4 + (Fx.RANDOM.nextBoolean() ? (float) (Math.PI / 2) : (float) (-Math.PI / 2)) + Fx.signed(0.6F);
            float var8 = Fx.range(0.06F, 0.16F);
            FxField.spawn(
                Shape.CUBE,
                var1.getX() + Mth.cos(var7) * 0.3,
                var1.getY() + var1.getBbHeight() * Fx.range(0.4F, 0.8F),
                var1.getZ() + Mth.sin(var7) * 0.3,
                Mth.cos(var7) * var8,
                Fx.range(0.02F, 0.1F),
                Mth.sin(var7) * var8,
                Fx.range(0.025F, 0.045F),
                Fx.shade(var3, Fx.range(1.0F, 1.3F)),
                0.05F,
                0.02F,
                0.0F,
                0.0F,
                Fx.RANDOM.nextInt(10) + 12,
                false,
                true
            );
        }
    }

    private static void hurt(LivingEntity var0, float var1) {
        Shape var4 = Shape.FLAKE;
        int[] var2;
        byte var3;
        if (var0 instanceof Parrot var6) {
            var3 = 5;
            int[] var5;
            switch (var6.getVariant()) {
                case RED_BLUE:
                    int[] var15 = new int[]{-2088928, -14001192, 0};
                    var5 = var15;
                    var15[2] = -999376;
                    break;
                case BLUE:
                    int[] var14 = new int[]{-14001192, 0};
                    var5 = var14;
                    var14[1] = -10646544;
                    break;
                case GREEN:
                    int[] var13 = new int[]{-12210128, -13993440, 0};
                    var5 = var13;
                    var13[2] = -2043840;
                    break;
                case YELLOW_BLUE:
                    int[] var12 = new int[]{-13055776, 0};
                    var5 = var12;
                    var12[1] = -995264;
                    break;
                case GRAY:
                    int[] var7 = new int[]{-4671304, 0};
                    var5 = var7;
                    var7[1] = -7697782;
                    break;
                default:
                    throw new MatchException(null, null);
            }

            var2 = var5;
        } else if (var0 instanceof Chicken) {
            var3 = 4;
            var2 = new int[]{-723726, -1645862};
        } else if (var0 instanceof SnowGolem) {
            var3 = 12;
            var2 = new int[]{-854017};
        } else {
            if (!(var0 instanceof Sheep var9)) {
                return;
            }

            if (var9.isSheared()) {
                return;
            }

            var3 = 2;
            var2 = new int[]{0xFF000000 | var9.getColor().getTextureDiffuseColor()};
            var4 = Shape.CUBE;
        }

        var3 = Fx.count(var3, var1);
        AABB var10 = var0.getBoundingBox();

        for (int var11 = 0; var11 < var3; var11++) {
            FxField.spawn(
                var4,
                Mth.lerp(Fx.RANDOM.nextDouble(), var10.minX, var10.maxX),
                Mth.lerp(Fx.RANDOM.nextDouble(), var10.minY + 0.2, var10.maxY),
                Mth.lerp(Fx.RANDOM.nextDouble(), var10.minZ, var10.maxZ),
                Fx.signed(0.06F),
                Fx.range(0.03F, 0.1F),
                Fx.signed(0.06F),
                var4 == Shape.CUBE ? Fx.range(0.06F, 0.1F) : Fx.range(0.07F, 0.11F),
                Fx.shade(var2[Fx.RANDOM.nextInt(var2.length)], Fx.range(0.9F, 1.05F)),
                var4 == Shape.CUBE ? Material.MOSS : Material.LEAF,
                Fx.RANDOM.nextInt(40) + 50,
                false,
                true
            );
        }
    }

    static void shorn(Sheep var0) {
        float var1 = Fx.amount("mob_ambience", var0.getX(), var0.getY(), var0.getZ());
        int var2 = Fx.count(7.0F, var1);
        int var3 = 0xFF000000 | var0.getColor().getTextureDiffuseColor();

        for (int var4 = 0; var4 < var2; var4++) {
            FxField.spawn(
                Shape.CUBE,
                var0.getX() + Fx.signed(0.3F),
                var0.getY() + var0.getBbHeight() * 0.7,
                var0.getZ() + Fx.signed(0.3F),
                Fx.signed(0.15F),
                Fx.range(0.1F, 0.2F),
                Fx.signed(0.15F),
                Fx.range(0.07F, 0.11F),
                Fx.shade(var3, Fx.range(0.9F, 1.05F)),
                Material.MOSS,
                Fx.RANDOM.nextInt(30) + 40,
                false,
                true
            );
        }
    }

    private static void deathPuff(Player var0) {
        float var2 = Fx.amount("death_puff", var0.getX(), var0.getY(), var0.getZ());
        int var3 = Fx.count(24.0F, var2);

        for (int var1 = 0; var1 < var3; var1++) {
            FxField.spawn(
                Shape.CUBE,
                var0.getX() + Fx.signed(0.4F),
                var0.getY() + Fx.range(0.1F, 1.6F),
                var0.getZ() + Fx.signed(0.4F),
                Fx.signed(0.05F),
                Fx.range(0.02F, 0.08F),
                Fx.signed(0.05F),
                Fx.range(0.06F, 0.12F),
                -723726,
                -0.002F,
                0.08F,
                0.0F,
                0.0F,
                Fx.RANDOM.nextInt(20) + 25,
                false,
                false
            );
        }

        int var4 = FxField.spawn(
            Shape.GLOW, var0.getX(), var0.getY() + 1.0, var0.getZ(), 0.0F, 0.05F, 0.0F, 0.5F, -2233345, -0.002F, 0.02F, 0.0F, 0.0F, 40, true, false
        );
        FxField.swirl(var4);
    }
}
