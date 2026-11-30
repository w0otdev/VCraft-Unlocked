package com.vcraft.reborn.client.itemphysic;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class ItemPhysicsState {
    private static final float TUMBLE_DEG_PER_TICK = 36.0F;
    private static final float WATER_SPEED = 0.22F;
    private static final float COBWEB_SPEED = 0.08F;
    private static final float SPEED_EASE_PER_TICK = 0.18F;
    private static final float MAX_STEP_TICKS = 5.0F;
    private static final float BLEND_TICKS = 3.0F;
    private static final float AIR_HOVER = 0.0625F;
    private static final float REST_CLEARANCE = 0.01F;
    private static final double BUOYANT_DEPTH = 0.1;
    private static final double FLOAT_MAX_DEPTH = 0.6;
    private static final float FLOAT_SUBMERGED = 0.3F;
    private static final float FLOAT_BOB = 0.02F;
    private static final float FLOAT_BOB_RATE = 0.1F;
    private static final float FLOAT_SWAY = 0.05235988F;
    private static final float FLOAT_SWAY_RATE = 0.07F;
    private final Vector3f axis;
    private final float initialAngle;
    private final float heading;
    private final float jitter;
    private final float phase;
    private int sampledTick = Integer.MIN_VALUE;
    private ItemPhysicsState.Pose sampledPose = ItemPhysicsState.Pose.AIR;
    private float targetSpeed = 1.0F;
    private float snowOffset;
    private double surfaceY;
    private ItemPhysicsState.Pose pose;
    private float lastAge = Float.NaN;
    private float angle;
    private float speed = 1.0F;
    private final Quaternionf tumbleBase = new Quaternionf();
    private final Quaternionf blendFrom = new Quaternionf();
    private float blendFromLift;
    private float blendStart = Float.NEGATIVE_INFINITY;
    private final Quaternionf target = new Quaternionf();
    private final Quaternionf sway = new Quaternionf();
    private final Vector3f corner = new Vector3f();
    private float rotatedMin;
    private float rotatedMax;
    final Quaternionf orientation = new Quaternionf();
    float lift;
    float pivotX;
    float pivotY;
    float pivotZ;

    ItemPhysicsState(UUID var1) {
        RandomSource var2 = RandomSource.create(var1.getMostSignificantBits() ^ var1.getLeastSignificantBits());
        Vector3f var3 = new Vector3f(var2.nextFloat(), var2.nextFloat(), var2.nextFloat());
        this.axis = var3.lengthSquared() < 1.0E-6F ? new Vector3f(0.0F, 1.0F, 0.0F) : var3.normalize();
        this.initialAngle = var2.nextFloat() * 360.0F;
        this.heading = var2.nextFloat() * 360.0F;
        this.jitter = (var2.nextFloat() - 0.5F) * 0.001F;
        this.phase = var2.nextFloat() * (float) (Math.PI * 2);
    }

    void update(ItemEntity var1, float var2, double var3, AABB var5) {
        this.sample(var1);
        float var8 = Float.isNaN(this.lastAge) ? -1.0F : var2 - this.lastAge;
        boolean var9 = this.pose != null && var8 >= 0.0F && var8 <= 5.0F;
        float var10 = var9 ? var8 : 0.0F;
        this.lastAge = var2;
        this.pivotX = (float)((var5.minX + var5.maxX) * 0.5);
        this.pivotY = (float)((var5.minY + var5.maxY) * 0.5);
        this.pivotZ = (float)((var5.minZ + var5.maxZ) * 0.5);
        if (this.sampledPose != this.pose) {
            if (var9) {
                this.blendFrom.set(this.orientation);
                this.blendFromLift = this.lift;
                this.blendStart = var2;
            } else {
                this.blendStart = Float.NEGATIVE_INFINITY;
            }

            if (this.sampledPose == ItemPhysicsState.Pose.AIR) {
                if (var9) {
                    this.tumbleBase.set(this.orientation);
                    this.angle = 0.0F;
                } else {
                    this.tumbleBase.identity();
                    this.angle = (this.initialAngle + var2 * 36.0F) % 360.0F;
                }
            }

            this.pose = this.sampledPose;
        }

        this.speed = this.speed + (this.targetSpeed - this.speed) * Mth.clamp(var10 * 0.18F, 0.0F, 1.0F);
        switch (this.pose) {
            case AIR:
                this.angle = (this.angle + var10 * 36.0F * this.speed) % 360.0F;
                this.target.rotationAxis(this.angle * (float) (Math.PI / 180.0), this.axis).mul(this.tumbleBase);
                break;
            case REST:
                this.flat(this.target);
                break;
            case FLOAT:
                this.flat(this.target);
                float var7 = Mth.sin(var2 * 0.07F + this.phase) * 0.05235988F;
                float var6 = Mth.cos(var2 * 0.07F * 0.8F + this.phase) * 0.05235988F;
                this.target.premul(this.sway.rotationX(var7).rotateZ(var6));
        }

        float var16 = Mth.clamp((var2 - this.blendStart) / 3.0F, 0.0F, 1.0F);
        float var15 = var16 * var16 * (3.0F - 2.0F * var16);
        if (var16 < 1.0F) {
            this.blendFrom.slerp(this.target, var15, this.orientation);
        } else {
            this.orientation.set(this.target);
        }
        float var11 = switch (this.pose) {
            case AIR -> (float)(-var5.minY) + 0.0625F;
            case REST -> {
                this.measure(var5);
                yield this.snowOffset + 0.01F + this.jitter - this.rotatedMin;
            }
            case FLOAT -> {
                this.measure(var5);
                float var12 = (float)Mth.clamp(this.surfaceY - var3, -0.25, 0.75);
                float var13 = Mth.sin(var2 * 0.1F + this.phase) * 0.02F;
                float var14 = (this.rotatedMax - this.rotatedMin) * 0.3F;
                yield var12 + var13 - var14 - this.rotatedMin;
            }
        };
        this.lift = var16 < 1.0F ? Mth.lerp(var15, this.blendFromLift, var11) : var11;
    }

    private void flat(Quaternionf var1) {
        var1.rotationY(this.heading * (float) (Math.PI / 180.0)).rotateX((float) (Math.PI / 2));
    }

    private void measure(AABB var1) {
        float var2 = Float.POSITIVE_INFINITY;
        float var3 = Float.NEGATIVE_INFINITY;

        for (int var4 = 0; var4 < 8; var4++) {
            this.corner
                .set(
                    (float)((var4 & 1) == 0 ? var1.minX : var1.maxX) - this.pivotX,
                    (float)((var4 & 2) == 0 ? var1.minY : var1.maxY) - this.pivotY,
                    (float)((var4 & 4) == 0 ? var1.minZ : var1.maxZ) - this.pivotZ
                );
            this.orientation.transform(this.corner);
            var2 = Math.min(var2, this.corner.y);
            var3 = Math.max(var3, this.corner.y);
        }

        this.rotatedMin = this.pivotY + var2;
        this.rotatedMax = this.pivotY + var3;
    }

    private void sample(ItemEntity var1) {
        if (var1.tickCount != this.sampledTick) {
            this.sampledTick = var1.tickCount;
            Level var2 = var1.level();
            AABB var3 = var1.getBoundingBox();
            double var4 = floatDepth(var1);
            if (var4 > 0.1 && var4 <= 0.6) {
                this.sampledPose = ItemPhysicsState.Pose.FLOAT;
                this.surfaceY = var3.minY + var4;
                this.targetSpeed = 1.0F;
            } else if (var1.onGround()) {
                this.sampledPose = ItemPhysicsState.Pose.REST;
                this.snowOffset = snowOffset(var2, var1, var3.minY);
            } else {
                this.sampledPose = ItemPhysicsState.Pose.AIR;
                float var6 = 1.0F;
                if (var1.isInWater()) {
                    var6 = Math.min(var6, 0.22F);
                }

                if (var2.getBlockStates(var3).anyMatch(var0 -> var0.is(Blocks.COBWEB))) {
                    var6 = Math.min(var6, 0.08F);
                }

                this.targetSpeed = var6;
            }
        }
    }

    private static double floatDepth(ItemEntity var0) {
        if (var0.isInWater()) {
            return var0.getFluidHeight(FluidTags.WATER);
        } else {
            return var0.isInLava() ? var0.getFluidHeight(FluidTags.LAVA) : 0.0;
        }
    }

    private static float snowOffset(Level var0, ItemEntity var1, double var2) {
        float var4 = 0.0F;

        for (double var8 : new double[]{var2 + 1.0E-4, var2 - 1.0E-4}) {
            BlockPos var10 = BlockPos.containing(var1.getX(), var8, var1.getZ());
            BlockState var11 = var0.getBlockState(var10);
            if (var11.is(Blocks.SNOW)) {
                double var12 = var10.getY() + var11.getValue(SnowLayerBlock.LAYERS).intValue() * 0.125;
                var4 = Math.max(var4, (float)Mth.clamp(var12 - var2, 0.0, 1.0));
            }
        }

        return var4;
    }

    private enum Pose {
        AIR,
        REST,
        FLOAT;
    }
}
