package com.vcraft.reborn.client.particles.world;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.render.FxDraw;
import com.vcraft.reborn.client.util.LightmapUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
final class Droplet {
    double x;
    double y;
    double z;
    double ox;
    double oy;
    double oz;
    double vx;
    double vy;
    double vz;
    float size;
    float widthScale;
    float alpha;
    float rotation;
    int color;
    int light;
    int age;
    int life;
    int impactAge = -1;
    int ignoreFluidUntil;
    boolean primary;
    private static final MutableBlockPos CELL = new MutableBlockPos();
    private static final Vector3f TAIL = new Vector3f();
    private static final Vector3f TO_CAM = new Vector3f();
    private static final Vector3f SIDE = new Vector3f();

    boolean landed() {
        return this.impactAge >= 0;
    }

    boolean step(ClientLevel var1, double var2, double var4, double var6, TagKey<Fluid> var8, double var9, int var11) {
        this.ox = this.x;
        this.oy = this.y;
        this.oz = this.z;
        this.age++;
        if ((this.age & 3) == 1) {
            this.light = LightmapUtil.getLightColorIfLoaded(var1, CELL.set(this.x, this.y, this.z));
        }

        if (this.landed()) {
            return false;
        }

        this.vy -= var2;
        this.vx *= var4;
        this.vz *= var4;
        double var12 = this.x + this.vx;
        double var14 = this.y + this.vy;
        double var16 = this.z + this.vz;
        double var18 = this.collide(var1, new AABB(var12 - var6, var14 - var6, var16 - var6, var12 + var6, var14 + var6, var16 + var6), var8);
        if (Double.isNaN(var18)) {
            this.x = var12;
            this.y = var14;
            this.z = var16;
            return false;
        }

        if (!Double.isNaN(var9)) {
            this.x = var12;
            this.z = var16;
            this.y = var18 + var9;
        }

        this.vz = 0.0;
        this.vy = 0.0;
        this.vx = 0.0;
        this.impactAge = this.age;
        this.life = Math.min(this.life, this.age + var11);
        return true;
    }

    void drawStreak(Frame var1, VertexConsumer var2, float var3, float var4) {
        float var5 = var1.partialTick;
        double var6 = Mth.lerp(var5, this.ox, this.x);
        double var8 = Mth.lerp(var5, this.oy, this.y);
        double var10 = Mth.lerp(var5, this.oz, this.z);
        TAIL.set((float)(this.x - this.ox), (float)(this.y - this.oy), (float)(this.z - this.oz)).mul(2.5F);
        float var12 = TAIL.length();
        if (var12 < var3) {
            if (var12 < 1.0E-5F) {
                TAIL.set(0.0F, 1.0F, 0.0F);
            }

            TAIL.normalize(var3);
        }

        FxDraw.streak(
            var2,
            var1.pose,
            var1.cam,
            var6,
            var8,
            var10,
            TAIL,
            var3 * 0.5F * this.widthScale,
            Quads.red(this.color),
            Quads.green(this.color),
            Quads.blue(this.color),
            var4,
            this.light,
            TO_CAM,
            SIDE
        );
    }

    private double collide(ClientLevel var1, AABB var2, TagKey<Fluid> var3) {
        double var4 = Double.NaN;
        boolean var6 = this.age >= this.ignoreFluidUntil && this.vy < 0.0;

        for (int var7 = Mth.floor(var2.minX); var7 <= Mth.floor(var2.maxX); var7++) {
            for (int var8 = Mth.floor(var2.minY); var8 <= Mth.floor(var2.maxY); var8++) {
                for (int var9 = Mth.floor(var2.minZ); var9 <= Mth.floor(var2.maxZ); var9++) {
                    CELL.set(var7, var8, var9);
                    if (LightmapUtil.hasLoadedChunk(var1, CELL)) {
                        BlockState var13 = var1.getBlockState(CELL);
                        VoxelShape var14 = var13.getCollisionShape(var1, CELL);
                        if (!var14.isEmpty()) {
                            for (AABB var16 : var14.toAabbs()) {
                                if (var16.move(var7, var8, var9).intersects(var2)) {
                                    double var17 = var8 + var16.maxY;
                                    if (Double.isNaN(var4) || var17 > var4) {
                                        var4 = var17;
                                    }
                                }
                            }
                        }

                        FluidState var12;
                        if (var6 && !(var12 = var13.getFluidState()).isEmpty() && var12.is(var3)) {
                            double var19 = var8 + var12.getHeight(var1, CELL);
                            if (var2.minY <= var19 && (Double.isNaN(var4) || var19 > var4)) {
                                var4 = var19;
                            }
                        }
                    }
                }
            }
        }

        return var4;
    }

    static double findSurface(ClientLevel var0, AABB var1, TagKey<Fluid> var2, boolean[] var3) {
        double var4 = Double.NaN;
        AABB var6 = var1.inflate(0.0, 0.2, 0.0);

        for (int var7 = Mth.floor(var6.minX); var7 <= Mth.floor(var6.maxX); var7++) {
            for (int var8 = Mth.floor(var6.minY); var8 <= Mth.floor(var6.maxY); var8++) {
                for (int var9 = Mth.floor(var6.minZ); var9 <= Mth.floor(var6.maxZ); var9++) {
                    CELL.set(var7, var8, var9);
                    FluidState var10 = var0.getFluidState(CELL);
                    if (!var10.isEmpty() && var10.is(var2) && !var0.getFluidState(CELL.move(Direction.UP)).is(var2)) {
                        CELL.move(Direction.DOWN);
                        float var11 = var10.getHeight(var0, CELL);
                        double var12 = var8 + var11;
                        if (!(var12 < var1.minY - 0.05) && !(var12 > var1.maxY + 0.05) && (Double.isNaN(var4) || var12 > var4)) {
                            var4 = var12;
                            var3[0] = var11 <= 0.45F;
                        }
                    }
                }
            }
        }

        return var4;
    }
}
