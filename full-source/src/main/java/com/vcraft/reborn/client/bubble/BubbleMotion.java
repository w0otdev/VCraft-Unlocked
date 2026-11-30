package com.vcraft.reborn.client.bubble;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class BubbleMotion {
    public static final double[] VELOCITY = new double[3];
    private static final double LIFT = 0.004;
    private static final Direction[] SIDES = new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
    private static final MutableBlockPos CELL = new MutableBlockPos();

    private BubbleMotion() {
    }

    public static void steer(ClientLevel var0, double var1, double var3, double var5, double var7, int var9, int var10) {
        double[] var12 = VELOCITY;
        var12[1] += 0.004;
        int var13 = var9 / 6;
        float var14 = var9 % 6 / 6.0F;
        float var15 = unit(var10 * 31 + var13) * (float) (Math.PI * 2);
        float var16 = 0.0015F + 0.0045F * var14;
        var12[0] += Mth.cos(var15) * var16;
        var12[2] += Mth.sin(var15) * var16;
        if (BubbleSettings.physics.getAsBoolean()) {
            LocalPlayer var17 = Minecraft.getInstance().player;
            AABB var11;
            if (var17 != null && var17.level() == var0 && (var11 = var17.getBoundingBox().inflate(0.4)).contains(var1, var3, var5)) {
                double var18 = var1 - var17.getX();
                double var20 = var5 - var17.getZ();
                double var22 = Math.sqrt(var18 * var18 + var20 * var20);
                double var24 = var11.getXsize() * 0.5;
                if (var22 > 1.0E-4) {
                    double var26 = 0.03 * Math.max(0.0, 1.0 - var22 / var24);
                    var12[0] += var18 / var22 * var26;
                    var12[2] += var20 / var22 * var26;
                }

                Vec3 var31 = var17.getDeltaMovement();
                var12[0] += var31.x * 0.2;
                var12[2] += var31.z * 0.2;
                if (var31.y < 0.3) {
                    var12[1] += var31.y * 0.2;
                }
            }

            BlockState var28 = var0.getBlockState(CELL.set(var1, var3 + 0.3, var5));
            if (var7 < 0.001 && var12[1] > 0.0 && var9 > 3 && !var28.getFluidState().is(FluidTags.WATER) && !var28.getCollisionShape(var0, CELL).isEmpty()) {
                int var19 = var10 + var9 / 20 & 3;

                for (int var29 = 0; var29 < 4; var29++) {
                    Direction var23 = SIDES[var19 + var29 & 3];
                    double var30 = var1 + var23.getStepX();
                    double var21;
                    if (var0.getFluidState(CELL.set(var30, var3, var21 = var5 + var23.getStepZ())).is(FluidTags.WATER)
                        && var0.getFluidState(CELL.set(var30, var3 + 0.8, var21)).is(FluidTags.WATER)) {
                        var12[0] += var23.getStepX() * 0.03;
                        var12[2] += var23.getStepZ() * 0.03;
                        break;
                    }
                }
            }
        }
    }

    private static float unit(int var0) {
        var0 ^= var0 >>> 16;
        var0 *= 2146121005;
        var0 ^= var0 >>> 15;
        var0 *= -2073254261;
        var0 ^= var0 >>> 16;
        return (var0 >>> 8) / 1.6777216E7F;
    }
}
