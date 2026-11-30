package com.vcraft.reborn.client.interact;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.BlastFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.SoulFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class HeatFx {
    private static final int SPARK_HOT = -3656;
    private static final int SPARK_WARM = -24004;
    private static final int SOUL_HOT = -3605505;
    private static final int SOUL_WARM = -13055527;
    private static final int EMBER = -34274;
    private static final int SOUL_EMBER = -11544344;
    private static final int ARC = -3152897;
    private static final IntSet lightningSeen = new IntOpenHashSet();
    private static final IntSet lightningNow = new IntOpenHashSet();

    private HeatFx() {
    }

    public static void sparks(double var0, double var2, double var4, int var6, float var7, float var8, boolean var9) {
        for (int var10 = 0; var10 < var6; var10++) {
            float var11 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
            float var12 = var7 * Fx.range(0.45F, 1.0F);
            float var13 = Mth.lerp(var8, Fx.signed(1.0F), Fx.range(0.6F, 1.0F)) * var12;
            int var14 = Fx.RANDOM.nextInt(3) == 0 ? (var9 ? -3605505 : -3656) : (var9 ? -13055527 : -24004);
            FxField.spawn(
                Shape.STREAK,
                var0,
                var2,
                var4,
                Mth.cos(var11) * var12,
                var13,
                Mth.sin(var11) * var12,
                Fx.range(0.025F, 0.04F),
                var14,
                0.045F,
                0.025F,
                0.55F,
                0.0F,
                Fx.RANDOM.nextInt(14) + 10,
                true,
                true
            );
        }
    }

    private static void ember(double var0, double var2, double var4, boolean var6) {
        int var7 = FxField.spawn(
            Shape.GLOW,
            var0,
            var2,
            var4,
            Fx.signed(0.006F),
            Fx.range(0.025F, 0.06F),
            Fx.signed(0.006F),
            Fx.range(0.035F, 0.06F),
            var6 ? -11544344 : -34274,
            -6.0E-4F,
            0.04F,
            0.0F,
            0.0F,
            Fx.RANDOM.nextInt(60) + 25,
            true,
            false
        );
        FxField.swirl(var7);
    }

    public static void heatSourceTick(BlockState var0, Level var1, BlockPos var2) {
        if (var1.isClientSide()) {
            double var7 = var2.getX() + 0.5;
            double var3;
            double var5;
            float var9 = Fx.amount("fire_embers", var7, var5 = var2.getY(), var3 = var2.getZ() + 0.5);
            if (!(var9 <= 0.0F)) {
                if (var0.getBlock() instanceof CampfireBlock) {
                    if (!var0.getValue(CampfireBlock.LIT)) {
                        return;
                    }

                    boolean var10 = var0.is(Blocks.SOUL_CAMPFIRE);
                    if (Fx.RANDOM.nextFloat() < 0.45F * var9) {
                        for (int var11 = Fx.RANDOM.nextInt(3) + 1; var11 > 0; var11--) {
                            ember(var7 + Fx.signed(0.35F), var5 + Fx.range(0.3F, 0.6F), var3 + Fx.signed(0.35F), var10);
                        }
                    }

                    if (Fx.RANDOM.nextFloat() < 0.15F * var9) {
                        sparks(var7, var5 + 0.5, var3, Fx.RANDOM.nextInt(2) + 1, 0.12F, 0.9F, var10);
                    }
                } else if (var0.getBlock() instanceof BaseFireBlock) {
                    boolean var24 = var0.getBlock() instanceof SoulFireBlock;
                    if (Fx.RANDOM.nextFloat() < 0.4F * var9) {
                        ember(var2.getX() + Fx.RANDOM.nextFloat(), var5 + Fx.range(0.2F, 0.9F), var2.getZ() + Fx.RANDOM.nextFloat(), var24);
                    }

                    if (Fx.RANDOM.nextFloat() < 0.12F * var9) {
                        sparks(var2.getX() + Fx.RANDOM.nextFloat(), var5 + 0.4, var2.getZ() + Fx.RANDOM.nextFloat(), 1, 0.12F, 0.9F, var24);
                    }
                } else if (var0.getBlock() instanceof FurnaceBlock || var0.getBlock() instanceof BlastFurnaceBlock) {
                    if (!var0.getValue(BlockStateProperties.LIT)) {
                        return;
                    }

                    Direction var26 = var0.getValue(BlockStateProperties.HORIZONTAL_FACING);
                    BlockPos var12 = var2.relative(var26);
                    if (var1.getBlockState(var12).isSuffocating(var1, var12)) {
                        return;
                    }

                    boolean var13 = var0.getBlock() instanceof BlastFurnaceBlock;
                    double var14 = Fx.signed(0.3F);
                    double var16 = var7 + var26.getStepX() * 0.52 + (var26.getAxis() == Axis.Z ? var14 : 0.0);
                    double var18 = var3 + var26.getStepZ() * 0.52 + (var26.getAxis() == Axis.X ? var14 : 0.0);
                    double var20 = var5 + Fx.range(0.1F, var13 ? 0.5F : 0.4F);
                    if (Fx.RANDOM.nextFloat() > var9) {
                        return;
                    }

                    float var22 = Fx.RANDOM.nextFloat();
                    float var25 = var13 ? 0.75F : 0.3F;
                    if (var22 < var25) {
                        sparks(var16, var20, var18, 1, 0.08F, 0.6F, false);
                    } else {
                        ember(var16, var20, var18, false);
                    }
                }
            }
        }
    }

    public static void fireStarted(Level var0, Vec3 var1, Direction var2, boolean var3) {
        if (var0.isClientSide()) {
            double var11 = var1.x + var2.getStepX() * 0.08;
            double var13 = var1.y + var2.getStepY() * 0.08;
            double var15 = var1.z + var2.getStepZ() * 0.08;
            LocalPlayer var17 = Minecraft.getInstance().player;
            double var5;
            double var7;
            double var9;
            if (var2 == Direction.UP && var17 != null && (var9 = Math.sqrt((var7 = var17.getX() - var11) * var7 + (var5 = var17.getZ() - var15) * var5)) > 0.5) {
                var11 = Mth.clamp(var11 + var7 / var9 * 0.45, Math.floor(var11) + 0.02, Math.floor(var11) + 0.98);
                var15 = Mth.clamp(var15 + var5 / var9 * 0.45, Math.floor(var15) + 0.02, Math.floor(var15) + 0.98);
            }

            float var4;
            if (!((var4 = Fx.amount("item_sparks", var11, var13, var15)) <= 0.0F)) {
                boolean var18 = var0.getBlockState(BlockPos.containing(var11, var13, var15).below()).is(BlockTags.SOUL_FIRE_BASE_BLOCKS);
                if (var3) {
                    int var19 = Fx.count(10.0F, var4);

                    for (int var20 = 0; var20 < var19; var20++) {
                        var0.addParticle(
                            Fx.RANDOM.nextInt(4) == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE,
                            var11 + Fx.signed(0.3F),
                            var13 + Fx.RANDOM.nextFloat() * 0.4,
                            var15 + Fx.signed(0.3F),
                            Fx.signed(0.05F),
                            Fx.range(0.02F, 0.08F),
                            Fx.signed(0.05F)
                        );
                    }

                    strike(var11, var13, var15, var2, Fx.count(10.0F, var4), 0.24F, var18);
                } else {
                    strike(var11, var13, var15, var2, Fx.count(18.0F, var4), 0.32F, var18);
                }
            }
        }
    }

    private static void strike(double var0, double var2, double var4, Direction var6, int var7, float var8, boolean var9) {
        int var10 = var9 ? -3605505 : -3656;
        int var11 = var9 ? -13055527 : -24004;
        FxField.spawn(Shape.GLOW, var0, var2, var4, 0.0F, 0.0F, 0.0F, 0.28F, var10, 0.0F, 0.3F, 0.0F, 0.0F, 3, true, false);
        float var12 = var8 * 0.5F;

        for (int var13 = 0; var13 < var7; var13++) {
            float var14 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
            float var15 = var8 * Fx.range(0.4F, 1.0F);
            float var16 = Mth.cos(var14) * var15 + var6.getStepX() * var12;
            float var17 = Fx.range(0.1F, 0.9F) * var15 + var6.getStepY() * var12;
            float var18 = Mth.sin(var14) * var15 + var6.getStepZ() * var12;
            int var19 = Fx.RANDOM.nextBoolean() ? var10 : var11;
            FxField.spawn(
                Shape.STREAK,
                var0,
                var2,
                var4,
                var16,
                var17,
                var18,
                Fx.range(0.05F, 0.075F),
                var19,
                0.045F,
                0.03F,
                0.5F,
                0.0F,
                Fx.RANDOM.nextInt(16) + 14,
                true,
                true
            );
        }
    }

    public static void levelEvent(int var0, BlockPos var1) {
        ClientLevel var6 = Minecraft.getInstance().level;
        if (var6 != null) {
            double var7 = var1.getX() + 0.5;
            double var2;
            double var4;
            float var9 = Fx.amount("item_sparks", var7, var4 = var1.getY() + 1.0, var2 = var1.getZ() + 0.5);
            if (!(var9 <= 0.0F)) {
                switch (var0) {
                    case 1030:
                        sparks(var7, var4, var2, Fx.count(16.0F, var9), 0.22F, 0.75F, false);
                        break;
                    case 1042:
                        sparks(var7, var1.getY() + 0.6, var2, Fx.count(12.0F, var9), 0.25F, 0.4F, false);
                }
            }
        }
    }

    public static void tick(Minecraft var0) {
        ClientLevel var1 = var0.level;
        if (var1 != null && !var0.isPaused()) {
            Vec3 var2 = var0.gameRenderer.mainCamera().position();
            lightningNow.clear();

            for (Entity var4 : var1.entitiesForRendering()) {
                if (!(var4.distanceToSqr(var2) > 4096.0)) {
                    if (var4 instanceof LightningBolt) {
                        lightningNow.add(var4.getId());
                        if (lightningSeen.add(var4.getId())) {
                            lightning(var1, var4.position());
                        }
                    } else if (var4 instanceof Blaze var5) {
                        blaze(var5);
                    } else if (var4 instanceof AbstractMinecart var6) {
                        minecart(var1, var6);
                    }
                }
            }

            lightningSeen.retainAll(lightningNow);
        }
    }

    public static void lightningAt(Vec3 var0) {
        ClientLevel var1 = Minecraft.getInstance().level;
        if (var1 != null) {
            lightning(var1, var0);
        }
    }

    private static void lightning(ClientLevel var0, Vec3 var1) {
        float var2 = Fx.amount("item_sparks", var1.x, var1.y, var1.z);
        if (!(var2 <= 0.0F)) {
            sparks(var1.x, var1.y + 0.1, var1.z, Fx.count(18.0F, var2), 0.35F, 0.6F, false);
            int var3 = Fx.count(3.0F, Math.max(var2, 0.34F));

            for (int var4 = 0; var4 < var3; var4++) {
                double var5 = var1.x;
                double var7 = var1.y + 0.1;
                double var9 = var1.z;
                float var11 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
                int var12 = Fx.RANDOM.nextInt(3) + 3;

                for (int var13 = 0; var13 < var12; var13++) {
                    float var14 = Fx.range(0.4F, 0.9F);
                    double var15 = var5 + Mth.cos(var11 += Fx.signed(1.1F)) * var14;
                    double var17 = var7 + Fx.range(0.0F, 0.35F);
                    double var19 = var9 + Mth.sin(var11) * var14;
                    int var21 = Math.max(3, (int)(var14 / 0.07F));

                    for (int var22 = 0; var22 <= var21; var22++) {
                        double var23 = (double)var22 / var21;
                        FxField.spawn(
                            Shape.GLOW,
                            Mth.lerp(var23, var5, var15),
                            Mth.lerp(var23, var7, var17),
                            Mth.lerp(var23, var9, var19),
                            0.0F,
                            0.0F,
                            0.0F,
                            0.07F,
                            -3152897,
                            0.0F,
                            0.0F,
                            0.0F,
                            0.0F,
                            Fx.RANDOM.nextInt(3) + 5,
                            true,
                            false
                        );
                    }

                    var5 = var15;
                    var7 = var17;
                    var9 = var19;
                }
            }
        }
    }

    private static void blaze(Blaze var0) {
        float var1 = Fx.amount("fire_embers", var0.getX(), var0.getY(), var0.getZ());
        if (!(var1 <= 0.0F)) {
            if (Fx.RANDOM.nextFloat() < 0.2F * var1) {
                ember(var0.getX() + Fx.signed(0.4F), var0.getY() + Fx.range(0.3F, 1.6F), var0.getZ() + Fx.signed(0.4F), false);
            }

            if (var0.hurtTime == 9) {
                sparks(var0.getX(), var0.getY() + 1.0, var0.getZ(), Fx.count(7.0F, var1), 0.25F, 0.5F, false);
            }
        }
    }

    private static void minecart(ClientLevel var0, AbstractMinecart var1) {
        if (!var1.isInWater() && (!var1.getPassengers().isEmpty() || !var1.getDisplayBlockState().isAir())) {
            Vec3 var2 = var1.position().subtract(var1.xo, var1.yo, var1.zo);
            double var3 = var2.horizontalDistance();
            if (!(var3 < 0.3)) {
                if (var0.getBlockState(var1.blockPosition()).getBlock() instanceof BaseRailBlock
                    || var0.getBlockState(var1.blockPosition().below()).getBlock() instanceof BaseRailBlock) {
                    float var5 = Fx.amount("item_sparks", var1.getX(), var1.getY(), var1.getZ());
                    if (!(Fx.RANDOM.nextFloat() > var5 * 0.5F)) {
                        Vec3 var6 = var2.normalize();
                        double var7 = Fx.RANDOM.nextBoolean() ? 0.4 : -0.4;
                        double var9 = var1.getX() - var6.x * 0.5 - var6.z * var7;
                        double var11 = var1.getZ() - var6.z * 0.5 + var6.x * var7;

                        for (int var13 = Fx.RANDOM.nextInt(2) + 1; var13 > 0; var13--) {
                            FxField.spawn(
                                Shape.STREAK,
                                var9,
                                var1.getY() + 0.05,
                                var11,
                                (float)(-var6.x) * 0.15F + Fx.signed(0.05F),
                                Fx.range(0.05F, 0.15F),
                                (float)(-var6.z) * 0.15F + Fx.signed(0.05F),
                                0.03F,
                                -24004,
                                0.045F,
                                0.025F,
                                0.5F,
                                0.0F,
                                Fx.RANDOM.nextInt(8) + 8,
                                true,
                                true
                            );
                        }
                    }
                }
            }
        }
    }
}
