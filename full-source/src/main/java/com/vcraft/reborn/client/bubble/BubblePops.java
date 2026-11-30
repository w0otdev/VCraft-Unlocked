package com.vcraft.reborn.client.bubble;

import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.interact.FxField;
import com.vcraft.reborn.client.interact.Shape;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class BubblePops {
    private static final double SOUND_RANGE_SQ = 256.0;
    private static long budgetTick = Long.MIN_VALUE;
    private static ClientLevel budgetLevel;
    private static int pops;
    private static int sounds;
    private static int ripples;
    private static int droplets;

    private BubblePops() {
    }

    public static void reset() {
        budgetTick = Long.MIN_VALUE;
        budgetLevel = null;
    }

    private static void refreshBudget(ClientLevel var0) {
        long var1 = var0.getGameTime();
        if (var1 != budgetTick || var0 != budgetLevel) {
            budgetTick = var1;
            budgetLevel = var0;
            droplets = 0;
            ripples = 0;
            sounds = 0;
            pops = 0;
        }
    }

    public static void pop(ClientLevel var0, double var1, double var3, double var5, BubblePops.Kind var7, boolean var8) {
        if (BubbleSettings.enabled()) {
            refreshBudget(var0);
            double var10 = var8 ? surfaceY(var0, var1, var3, var5) : Double.NaN;
            boolean var12 = !Double.isNaN(var10);
            double var13 = var12 ? var10 + 0.01 : var3;
            if (pops < BubbleSettings.popParticlesPerTick) {
                pops++;
                var0.addParticle(ParticleTypes.BUBBLE_POP, var1, var13, var5, 0.0, 0.0, 0.0);
            }

            float var17 = var12 ? (var7 == BubblePops.Kind.COLUMN ? 0.12F : 0.6F) : 0.2F;
            if (sounds < BubbleSettings.soundsPerTick && Fx.RANDOM.nextFloat() < var17 && nearCamera(var1, var13, var5)) {
                sounds++;
                float var18 = var12 ? Fx.range(0.05F, 0.12F) : Fx.range(0.02F, 0.06F);
                var0.playLocalSound(var1, var13, var5, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.AMBIENT, var18, Fx.range(0.85F, 1.15F), false);
            }

            if (var12) {
                surfaceBurst(var0, var1, var10, var5, var7);
            }
        }
    }

    private static void surfaceBurst(ClientLevel var0, double var1, double var3, double var5, BubblePops.Kind var7) {
        float var8 = Fx.amount("bubble_pop", var1, var3, var5);
        if (!(var8 <= 0.0F)) {
            int var9 = BiomeColors.getAverageWaterColor(var0, BlockPos.containing(var1, var3 - 0.2, var5));
            float var10 = (var7 == BubblePops.Kind.COLUMN ? 0.3F : 1.0F) * var8;
            if (ripples < BubbleSettings.ripplesPerTick && Fx.RANDOM.nextFloat() < var10) {
                ripples++;
                FxField.spawnRing(
                    var1,
                    var3 + 0.015,
                    var5,
                    0.0F,
                    Fx.RANDOM.nextFloat() * (float) (Math.PI * 2),
                    0.03F,
                    Fx.range(0.18F, 0.3F),
                    ringColor(var9),
                    12 + Fx.RANDOM.nextInt(5)
                );
            }

            int var11 = Fx.count(var7 == BubblePops.Kind.COLUMN ? 0.5F : 1.4F, var8);
            int var12 = 0xFF000000 | mixWhite(var9, 0.7F, 1.0F);

            for (int var13 = 0; var13 < var11 && droplets < BubbleSettings.dropletsPerTick; var13++) {
                float var14 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
                float var15 = Fx.range(0.01F, 0.035F);
                FxField.spawn(
                    Shape.CUBE,
                    var1,
                    var3 + 0.03,
                    var5,
                    Mth.cos(var14) * var15,
                    Fx.range(0.07F, 0.13F),
                    Mth.sin(var14) * var15,
                    Fx.range(0.02F, 0.032F),
                    var12,
                    0.035F,
                    0.02F,
                    0.0F,
                    0.0F,
                    8 + Fx.RANDOM.nextInt(5),
                    false,
                    true
                );
                droplets++;
            }
        }
    }

    private static double surfaceY(ClientLevel var0, double var1, double var3, double var5) {
        BlockPos var7 = BlockPos.containing(var1, var3, var5);
        FluidState var8 = var0.getFluidState(var7);
        if (var8.is(FluidTags.WATER)) {
            if (var0.getFluidState(var7.above()).is(FluidTags.WATER)) {
                return Double.NaN;
            }

            double var11 = var7.getY() + var8.getHeight(var0, var7);
            return var11 - var3 < 0.25 ? var11 : Double.NaN;
        } else {
            if (!var0.getBlockState(var7).getCollisionShape(var0, var7).isEmpty()) {
                return Double.NaN;
            }

            BlockPos var9 = var7.below();
            FluidState var10 = var0.getFluidState(var9);
            return !var10.is(FluidTags.WATER) ? Double.NaN : var9.getY() + var10.getHeight(var0, var9);
        }
    }

    private static boolean nearCamera(double var0, double var2, double var4) {
        Vec3 var6 = Minecraft.getInstance().gameRenderer.mainCamera().position();
        return var6.distanceToSqr(var0, var2, var4) < 256.0;
    }

    private static int ringColor(int var0) {
        return 0xFF000000 | mixWhite(var0, 0.6F, 0.55F);
    }

    private static int mixWhite(int var0, float var1, float var2) {
        int var3 = (int)(((var0 >> 16 & 0xFF) * (1.0F - var1) + 255.0F * var1) * var2);
        int var4 = (int)(((var0 >> 8 & 0xFF) * (1.0F - var1) + 255.0F * var1) * var2);
        int var5 = (int)(((var0 & 0xFF) * (1.0F - var1) + 255.0F * var1) * var2);
        return Math.min(255, var3) << 16 | Math.min(255, var4) << 8 | Math.min(255, var5);
    }

    public static void chestOpened(Level var0, BlockPos var1, BlockState var2) {
        if (BubbleSettings.enabled() && BubbleSettings.containerBursts.getAsBoolean()) {
            if (var2.hasProperty(ChestBlock.WATERLOGGED) && var2.getValue(ChestBlock.WATERLOGGED)) {
                ChestType var4 = var2.hasProperty(ChestBlock.TYPE) ? var2.getValue(ChestBlock.TYPE) : ChestType.SINGLE;
                if (var4 != ChestType.RIGHT) {
                    boolean var6 = var4 == ChestType.LEFT;
                    double var7 = var1.getX() + 0.5;
                    double var9 = var1.getZ() + 0.5;
                    Axis var11 = Axis.X;
                    if (var6) {
                        Direction var12 = ChestBlock.getConnectedDirection(var2);
                        var7 += var12.getStepX() * 0.5;
                        var9 += var12.getStepZ() * 0.5;
                        var11 = var12.getAxis();
                    }

                    float var21 = Fx.amount("bubble_pop", var7, var1.getY() + 0.5, var9);
                    if (!(var21 <= 0.0F)) {
                        int var13 = Fx.count(var6 ? Fx.range(15.0F, 34.0F) : Fx.range(7.0F, 16.0F), var21);

                        for (int var14 = 0; var14 < var13; var14++) {
                            float var15 = Fx.signed(var6 ? 0.4F : 0.15F);
                            float var16 = Fx.signed(0.15F);
                            double var17 = var7 + (var11 == Axis.X ? var15 : var16);
                            double var19 = var9 + (var11 == Axis.X ? var16 : var15);
                            var0.addParticle(ParticleTypes.BUBBLE, var17, var1.getY() + Fx.range(0.2F, 0.7F), var19, 0.0, Fx.range(0.25F, 0.5F), 0.0);
                        }

                        containerSound(var0, var7, var1.getY() + 0.5, var9);
                    }
                }
            }
        }
    }

    public static void barrelOpened(Level var0, BlockPos var1, Direction var2) {
        if (var2 != Direction.DOWN) {
            if (BubbleSettings.enabled() && BubbleSettings.containerBursts.getAsBoolean()) {
                if (var0.getFluidState(var1.relative(var2)).is(FluidTags.WATER)) {
                    double var7 = var1.getX() + 0.5 + var2.getStepX() * 0.51;
                    double var3;
                    double var5;
                    float var9 = Fx.amount(
                        "bubble_pop", var7, var5 = var1.getY() + 0.5 + var2.getStepY() * 0.51, var3 = var1.getZ() + 0.5 + var2.getStepZ() * 0.51
                    );
                    if (!(var9 <= 0.0F)) {
                        int var10 = Fx.count(Fx.range(6.0F, 17.0F), var9);

                        for (int var11 = 0; var11 < var10; var11++) {
                            float var18 = Fx.signed(0.15F);
                            float var19 = Fx.signed(0.15F);
                            double var20 = 0.0;
                            double var12;
                            double var14;
                            double var16;
                            if (var2 == Direction.UP) {
                                var16 = var7 + var18;
                                var14 = var3 + var19;
                                var12 = var5 + Fx.range(0.0F, 0.25F);
                            } else {
                                var16 = var7 + (var2.getAxis() == Axis.Z ? var18 : 0.0);
                                var14 = var3 + (var2.getAxis() == Axis.X ? var18 : 0.0);
                                var12 = var5 + var19;
                                var20 = Fx.range(0.0F, 0.5F);
                            }

                            var0.addParticle(ParticleTypes.BUBBLE, var16, var12, var14, var2.getStepX() * var20, Fx.range(0.25F, 0.5F), var2.getStepZ() * var20);
                        }

                        containerSound(var0, var7, var5, var3);
                    }
                }
            }
        }
    }

    private static void containerSound(Level var0, double var1, double var3, double var5) {
        var0.playLocalSound(
            var1, var3, var5, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, SoundSource.AMBIENT, Fx.range(0.3F, 0.4F), Fx.range(1.3F, 1.6F), false
        );
    }

    public static void explosionTick(ClientLevel var0, double var1, double var3, double var5) {
        if (BubbleSettings.enabled() && BubbleSettings.explosionBubbles.getAsBoolean()) {
            if (var0.getFluidState(BlockPos.containing(var1, var3, var5)).is(FluidTags.WATER)) {
                float var7 = Fx.amount("bubble_pop", var1, var3, var5);
                int var8 = Fx.count(6.0F, var7);

                for (int var9 = 0; var9 < var8; var9++) {
                    float var10 = Fx.signed(2.0F);
                    float var11 = Fx.signed(2.0F);
                    float var12 = Fx.signed(2.0F);
                    var0.addParticle(ParticleTypes.BUBBLE, var1 + var10 * 0.4, var3 + var11 * 0.4, var5 + var12 * 0.4, var10 * 0.6, var11 * 0.6, var12 * 0.6);
                }
            }
        }
    }

    public enum Kind {
        BUBBLE,
        COLUMN,
        CURRENT;
    }
}
