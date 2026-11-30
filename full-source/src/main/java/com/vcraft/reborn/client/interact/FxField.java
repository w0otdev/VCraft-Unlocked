package com.vcraft.reborn.client.interact;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.compat.IrisCompat;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.render.compat.DeferredBuffers;
import com.vcraft.reborn.client.render.compat.MultiBufferSource;
import com.vcraft.reborn.client.render.pipeline.VCraftRenderTypes;
import com.vcraft.reborn.client.util.BillboardUtil;
import com.vcraft.reborn.client.util.LightmapUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class FxField {
    public static final int CAPACITY = 4096;
    private static final double MAX_DRAW_DIST2 = 4096.0;
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/pixel_square.png");
    private static final Identifier SOFT = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/explosion_glow.png");
    private static final Identifier RING_TEX = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/explosion_ring.png");
    private static final int NO_OVERLAY = 0;
    private static final Shape[] SHAPES = Shape.values();
    private static int count;
    private static final double[] x = new double[4096];
    private static final double[] y = new double[4096];
    private static final double[] z = new double[4096];
    private static final double[] ox = new double[4096];
    private static final double[] oy = new double[4096];
    private static final double[] oz = new double[4096];
    private static final float[] vx = new float[4096];
    private static final float[] vy = new float[4096];
    private static final float[] vz = new float[4096];
    private static final float[] size = new float[4096];
    private static final float[] grow = new float[4096];
    private static final float[] gravity = new float[4096];
    private static final float[] drag = new float[4096];
    private static final float[] bounce = new float[4096];
    private static final float[] pitch = new float[4096];
    private static final float[] yaw = new float[4096];
    private static final float[] oPitch = new float[4096];
    private static final float[] oYaw = new float[4096];
    private static final float[] spinP = new float[4096];
    private static final float[] spinY = new float[4096];
    private static final int[] color = new int[4096];
    private static final int[] light = new int[4096];
    private static final short[] age = new short[4096];
    private static final short[] life = new short[4096];
    private static final byte[] shape = new byte[4096];
    private static final byte[] flags = new byte[4096];
    private static final byte GROUNDED = 1;
    private static final byte EMISSIVE = 2;
    private static final byte NO_COLLIDE = 4;
    private static final byte SHRINK = 8;
    private static final byte SWIRL = 16;
    private static final byte PULSE = 32;
    private static final MutableBlockPos CELL = new MutableBlockPos();
    private static boolean packLighting;
    private static final Vector3f RIGHT = new Vector3f();
    private static final Vector3f UP = new Vector3f();
    private static final Vector3f AX = new Vector3f();
    private static final Vector3f AY = new Vector3f();
    private static final Vector3f AZ = new Vector3f();
    private static final Vector3f TAIL = new Vector3f();
    private static final Vector3f TO_CAM = new Vector3f();
    private static final Vector3f SIDE = new Vector3f();

    private FxField() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(var0 -> tick(var0));
        LevelRenderEvents.COLLECT_SUBMITS.register(FxField::render);
    }

    public static int size() {
        return count;
    }

    public static void clear() {
        count = 0;
    }

    public static int spawn(
        Shape var0,
        double var1,
        double var3,
        double var5,
        float var7,
        float var8,
        float var9,
        float var10,
        int var11,
        Material var12,
        int var13,
        boolean var14,
        boolean var15
    ) {
        return spawn(var0, var1, var3, var5, var7, var8, var9, var10, var11, var12.gravity, var12.drag, var12.bounce, var12.spin, var13, var14, var15);
    }

    public static int spawn(
        Shape var0,
        double var1,
        double var3,
        double var5,
        float var7,
        float var8,
        float var9,
        float var10,
        int var11,
        float var12,
        float var13,
        float var14,
        float var15,
        int var16,
        boolean var17,
        boolean var18
    ) {
        if (count >= 4096) {
            return -1;
        }

        int var19 = count++;
        x[var19] = ox[var19] = var1;
        y[var19] = oy[var19] = var3;
        z[var19] = oz[var19] = var5;
        vx[var19] = var7;
        vy[var19] = var8;
        vz[var19] = var9;
        size[var19] = var10;
        grow[var19] = 0.0F;
        gravity[var19] = var12;
        drag[var19] = var13;
        bounce[var19] = var14;
        float var20 = Fx.RANDOM.nextFloat();
        float var21 = Fx.RANDOM.nextFloat();
        pitch[var19] = oPitch[var19] = var20 * (float) (Math.PI * 2);
        yaw[var19] = oYaw[var19] = var21 * (float) (Math.PI * 2);
        float var22 = Fx.RANDOM.nextFloat() - 0.5F;
        float var23 = Fx.RANDOM.nextFloat() - 0.5F;
        float var24 = var0 == Shape.CUBE ? 0.5F : var15;
        spinP[var19] = var22 * 2.0F * var24;
        spinY[var19] = var23 * 2.0F * var24;
        color[var19] = var11;
        light[var19] = LightmapUtil.FULL_BRIGHT;
        age[var19] = 0;
        life[var19] = (short)Math.max(2, Math.min(32767, var16));
        shape[var19] = (byte)var0.ordinal();
        byte var25 = 0;
        if (var17) {
            var25 = (byte)(var25 | 2);
        }

        if (!var18) {
            var25 = (byte)(var25 | 4);
        }

        if (var0 == Shape.CUBE || var0 == Shape.FLAKE || var0 == Shape.BLADE) {
            var25 = (byte)(var25 | 8);
        }

        flags[var19] = (byte)var25;
        return var19;
    }

    public static int spawnRing(double var0, double var2, double var4, float var6, float var7, float var8, float var9, int var10, int var11) {
        int var12 = spawn(Shape.RING, var0, var2, var4, 0.0F, 0.0F, 0.0F, var8, var10, 0.0F, 0.0F, 0.0F, 0.0F, var11, true, false);
        if (var12 >= 0) {
            grow[var12] = var9;
            pitch[var12] = oPitch[var12] = var6;
            yaw[var12] = oYaw[var12] = var7;
            spinP[var12] = 0.0F;
            spinY[var12] = 0.0F;
        }

        return var12;
    }

    public static void pulse(int var0) {
        if (var0 >= 0 && var0 < count) {
            int var1 = var0;
            flags[var1] = (byte)(flags[var1] | 32);
        }
    }

    public static void swirl(int var0) {
        if (var0 >= 0 && var0 < count) {
            int var1 = var0;
            flags[var1] = (byte)(flags[var1] | 16);
        }
    }

    private static void tick(Minecraft var0) {
        ClientLevel var1 = var0.level;
        if (var1 == null) {
            count = 0;
        } else if (!var0.isPaused() && count != 0) {
            Config.get();
            boolean var2 = Config.particleInteractionsEnabled();
            LocalPlayer var3 = var0.player;
            AABB var4 = var2 && var3 != null ? var3.getBoundingBox().inflate(0.25) : null;
            Vec3 var5 = var4 != null ? var3.getDeltaMovement() : Vec3.ZERO;
            boolean var6 = var4 != null && var5.horizontalDistanceSqr() > 0.0025;
            int var7 = 0;

            while (var7 < count) {
                int var8 = var7;
                age[var8]++;
                if (age[var8] >= life[var7]) {
                    remove(var7);
                } else {
                    ox[var7] = x[var7];
                    oy[var7] = y[var7];
                    oz[var7] = z[var7];
                    oPitch[var7] = pitch[var7];
                    oYaw[var7] = yaw[var7];
                    if ((flags[var7] & 16) != 0) {
                        float var9 = yaw[var7] + age[var7] * 0.35F;
                        int var10 = var7;
                        vx[var10] = vx[var10] + Mth.sin(var9) * 0.004F;
                        int var11 = var7;
                        vz[var11] = vz[var11] + Mth.cos(var9) * 0.004F;
                    }

                    boolean var18 = (flags[var7] & 1) != 0;
                    if (!var18) {
                        int var19 = var7;
                        vy[var19] = vy[var19] - gravity[var7];
                        float var12 = 1.0F - drag[var7];
                        int var13 = var7;
                        vx[var13] = vx[var13] * var12;
                        int var14 = var7;
                        vz[var14] = vz[var14] * var12;
                        int var15 = var7;
                        vy[var15] = vy[var15] * (1.0F - drag[var7] * 0.5F);
                        int var16 = var7;
                        pitch[var16] = pitch[var16] + spinP[var7];
                        int var17 = var7;
                        yaw[var17] = yaw[var17] + spinY[var7];
                    } else {
                        int var20 = var7;
                        vx[var20] = vx[var20] * 0.6F;
                        int var23 = var7;
                        vz[var23] = vz[var23] * 0.6F;
                    }

                    if (var6 && var4.contains(x[var7], y[var7], z[var7])) {
                        int var21 = var7;
                        vx[var21] = vx[var21] + (float)var5.x * 0.6F;
                        int var24 = var7;
                        vz[var24] = vz[var24] + (float)var5.z * 0.6F;
                        vy[var7] = Math.max(vy[var7], 0.06F);
                        int var25 = var7;
                        flags[var25] = (byte)(flags[var25] & -2);
                    }

                    double var22 = x[var7] + vx[var7];
                    double var26 = y[var7] + vy[var7];
                    double var27 = z[var7] + vz[var7];
                    if ((flags[var7] & 4) == 0) {
                        if (!move(var1, var7, var22, var26, var27, var2)) {
                            remove(var7);
                            continue;
                        }
                    } else {
                        x[var7] = var22;
                        y[var7] = var26;
                        z[var7] = var27;
                    }

                    if ((flags[var7] & 2) == 0 && (age[var7] & 3) == 1) {
                        light[var7] = LightmapUtil.getEffectLight(var1, CELL.set(x[var7], y[var7] + 0.05, z[var7]));
                    }

                    var7++;
                }
            }
        }
    }

    private static boolean move(ClientLevel var0, int var1, double var2, double var4, double var6, boolean var8) {
        CELL.set(var2, var4, var6);
        BlockState var10 = var0.getBlockState(CELL);
        if (!var10.getFluidState().isEmpty()) {
            if ((flags[var1] & 2) != 0) {
                return false;
            }

            int var11 = var1;
            vx[var11] = vx[var11] * 0.7F;
            int var12 = var1;
            vz[var12] = vz[var12] * 0.7F;
            vy[var1] = vy[var1] * 0.6F - gravity[var1] * 0.2F;
        }

        VoxelShape var9;
        if ((var9 = var10.getCollisionShape(var0, CELL)).isEmpty()) {
            x[var1] = var2;
            y[var1] = var4;
            z[var1] = var6;
            if ((flags[var1] & 1) != 0) {
                CELL.set(var2, var4 - 0.04, var6);
                if (var0.getBlockState(CELL).getCollisionShape(var0, CELL).isEmpty()) {
                    int var25 = var1;
                    flags[var25] = (byte)(flags[var25] & -2);
                }
            }

            return true;
        } else {
            AABB var24 = var9.bounds();
            double var26 = CELL.getY() + var24.maxY;
            double var14 = CELL.getY() + var24.minY;
            if (!(var4 < var14) && !(var4 > var26 + 1.0E-4)) {
                float var16 = SHAPES[shape[var1]] == Shape.CUBE ? size[var1] * 0.5F : 0.004F;
                if (vy[var1] < 0.0F && y[var1] >= var26 - 0.05) {
                    x[var1] = var2;
                    z[var1] = var6;
                    y[var1] = var26 + var16;
                    float var27 = var8 ? bounce[var1] : 0.0F;
                    if (-vy[var1] * var27 > 0.04F) {
                        vy[var1] = -vy[var1] * var27;
                        int var20 = var1;
                        vx[var20] = vx[var20] * 0.7F;
                        int var21 = var1;
                        vz[var21] = vz[var21] * 0.7F;
                        int var22 = var1;
                        spinP[var22] = spinP[var22] * 0.5F;
                        int var23 = var1;
                        spinY[var23] = spinY[var23] * 0.5F;
                    } else {
                        vy[var1] = 0.0F;
                        int var28 = var1;
                        flags[var28] = (byte)(flags[var28] | 1);
                        if (SHAPES[shape[var1]] != Shape.CUBE) {
                            pitch[var1] = (float) (Math.PI / 2);
                        }

                        spinP[var1] = 0.0F;
                        spinY[var1] = 0.0F;
                    }

                    return true;
                } else {
                    if ((flags[var1] & 2) != 0 && !var8) {
                        return false;
                    }

                    float var18 = var8 ? bounce[var1] : 0.0F;
                    vx[var1] = -vx[var1] * var18;
                    vz[var1] = -vz[var1] * var18;
                    if (vy[var1] > 0.0F) {
                        vy[var1] = -vy[var1] * var18;
                    }

                    return true;
                }
            } else {
                x[var1] = var2;
                y[var1] = var4;
                z[var1] = var6;
                return true;
            }
        }
    }

    private static void remove(int var0) {
        int var1 = --count;
        if (var0 != count) {
            x[var0] = x[var1];
            y[var0] = y[var1];
            z[var0] = z[var1];
            ox[var0] = ox[var1];
            oy[var0] = oy[var1];
            oz[var0] = oz[var1];
            vx[var0] = vx[var1];
            vy[var0] = vy[var1];
            vz[var0] = vz[var1];
            size[var0] = size[var1];
            grow[var0] = grow[var1];
            gravity[var0] = gravity[var1];
            drag[var0] = drag[var1];
            bounce[var0] = bounce[var1];
            pitch[var0] = pitch[var1];
            yaw[var0] = yaw[var1];
            oPitch[var0] = oPitch[var1];
            oYaw[var0] = oYaw[var1];
            spinP[var0] = spinP[var1];
            spinY[var0] = spinY[var1];
            color[var0] = color[var1];
            light[var0] = light[var1];
            age[var0] = age[var1];
            life[var0] = life[var1];
            shape[var0] = shape[var1];
            flags[var0] = flags[var1];
        }
    }

    private static void render(LevelRenderContext var0) {
        if (count != 0) {
            PoseStack var10 = var0.poseStack();
            DeferredBuffers var11 = DeferredBuffers.afterTerrain(var0.submitNodeCollector());
            if (var10 != null && var11 != null) {
                Minecraft var12 = Minecraft.getInstance();
                Camera var13 = var12.gameRenderer.mainCamera();
                Vec3 var14 = var13.position();
                Matrix4f var15 = var10.last().pose();
                float var16 = var12.getDeltaTracker().getGameTimeDeltaPartialTick(false);
                BillboardUtil.setCameraBasis(var13, RIGHT, UP);
                packLighting = IrisCompat.shaderPackInUse();
                boolean var17 = false;
                boolean var18 = false;
                boolean var19 = false;

                for (int var20 = 0; var20 < count; var20++) {
                    if (SHAPES[shape[var20]] == Shape.RING) {
                        var19 = true;
                    } else if ((flags[var20] & 2) != 0) {
                        var18 = true;
                    } else {
                        var17 = true;
                    }
                }

                if (var17) {
                    VertexConsumer var46 = VCraftRenderTypes.solidFxConsumer(var11, WHITE);

                    for (int var9 = 0; var9 < count; var9++) {
                        if ((flags[var9] & 2) == 0) {
                            double var7 = Mth.lerp(var16, ox[var9], x[var9]);
                            double var5 = Mth.lerp(var16, oy[var9], y[var9]);
                            double var3 = Mth.lerp(var16, oz[var9], z[var9]);
                            if (!(var14.distanceToSqr(var7, var5, var3) > 4096.0)) {
                                float var21 = shrink(var9, var16);
                                float var2 = var21;
                                if (!(var21 <= 0.01F)) {
                                    orient(Mth.lerp(var16, oPitch[var9], pitch[var9]), Mth.lerp(var16, oYaw[var9], yaw[var9]));
                                    float var1 = (float)(var7 - var14.x);
                                    float var22 = (float)(var5 - var14.y);
                                    float var23 = (float)(var3 - var14.z);
                                    float var24 = size[var9] * 0.5F * var2;
                                    switch (SHAPES[shape[var9]]) {
                                        case CUBE:
                                            cube(var46, var15, var1, var22, var23, var24, color[var9], light[var9]);
                                            break;
                                        case FLAKE:
                                            flake(var46, var15, var1, var22, var23, var24, var24, color[var9], light[var9]);
                                            break;
                                        case BLADE:
                                            flake(var46, var15, var1, var22, var23, var24 * 0.3F, var24 * 1.4F, color[var9], light[var9]);
                                    }
                                }
                            }
                        }
                    }
                }

                if (var18) {
                    VertexConsumer var47 = VCraftRenderTypes.additiveParticleConsumer(var11, SOFT);

                    for (int var45 = 0; var45 < count; var45++) {
                        if ((flags[var45] & 2) != 0 && SHAPES[shape[var45]] != Shape.RING) {
                            double var44 = Mth.lerp(var16, ox[var45], x[var45]);
                            double var43 = Mth.lerp(var16, oy[var45], y[var45]);
                            double var42 = Mth.lerp(var16, oz[var45], z[var45]);
                            if (!(var14.distanceToSqr(var44, var43, var42) > 4096.0)) {
                                float var41 = (age[var45] + var16) / life[var45];
                                float var39 = var41 < 0.7F ? 1.0F : 1.0F - (var41 - 0.7F) / 0.3F;
                                if ((flags[var45] & 32) != 0) {
                                    var39 *= 0.15F + 0.85F * Math.max(0.0F, Mth.sin((age[var45] + var16) * 0.18F + yaw[var45]));
                                }

                                double var29 = var44 - var14.x;
                                double var31 = var43 - var14.y;
                                double var33 = var42 - var14.z;
                                var39 *= Mth.clamp((float)((Math.sqrt(var29 * var29 + var31 * var31 + var33 * var33) - 0.6) / 1.2), 0.0F, 1.0F);
                                if (!(var39 <= 0.01F)) {
                                    int var35 = color[var45];
                                    float var36 = (var35 >> 16 & 0xFF) / 255.0F;
                                    float var37 = (var35 >> 8 & 0xFF) / 255.0F;
                                    float var38 = (var35 & 0xFF) / 255.0F;
                                    if (SHAPES[shape[var45]] == Shape.STREAK) {
                                        TAIL.set((float)(x[var45] - ox[var45]), (float)(y[var45] - oy[var45]), (float)(z[var45] - oz[var45])).mul(1.6F);
                                        if (TAIL.lengthSquared() < 1.0E-6F) {
                                            TAIL.set(0.0F, size[var45], 0.0F);
                                        }

                                        streak(var47, var15, var14, var44, var43, var42, size[var45] * 0.5F, var36, var37, var38, var39);
                                    } else {
                                        glow(
                                            var47,
                                            var15,
                                            (float)(var44 - var14.x),
                                            (float)(var43 - var14.y),
                                            (float)(var42 - var14.z),
                                            size[var45] * (1.0F - var41 * 0.4F),
                                            var36,
                                            var37,
                                            var38,
                                            var39
                                        );
                                    }
                                }
                            }
                        }
                    }
                }

                if (var19) {
                    renderRings(var11, var15, var14, var16);
                }
            }
        }
    }

    private static void renderRings(MultiBufferSource var0, Matrix4f var1, Vec3 var2, float var3) {
        VertexConsumer var4 = VCraftRenderTypes.smoothAdditiveParticleConsumer(var0, RING_TEX);

        for (int var5 = 0; var5 < count; var5++) {
            if (SHAPES[shape[var5]] == Shape.RING) {
                float var6 = (age[var5] + var3) / life[var5];
                float var7 = 1.0F - (1.0F - var6) * (1.0F - var6);
                float var8 = size[var5] + grow[var5] * var7;
                float var9 = (1.0F - var6) * (1.0F - var6 * 0.5F);
                orient(pitch[var5], yaw[var5]);
                int var10 = color[var5];
                float var11 = (var10 >> 16 & 0xFF) / 255.0F;
                float var12 = (var10 >> 8 & 0xFF) / 255.0F;
                float var13 = (var10 & 0xFF) / 255.0F;
                float var14 = (float)(x[var5] - var2.x);
                float var15 = (float)(y[var5] - var2.y);
                float var16 = (float)(z[var5] - var2.z);
                float var17 = AX.x * var8;
                float var18 = AX.y * var8;
                float var19 = AX.z * var8;
                float var20 = AZ.x * var8;
                float var21 = AZ.y * var8;
                float var22 = AZ.z * var8;
                int var23 = LightmapUtil.FULL_BRIGHT;
                vertex(
                    var4,
                    var1,
                    var14 - var17 - var20,
                    var15 - var18 - var21,
                    var16 - var19 - var22,
                    0.0F,
                    0.0F,
                    var11,
                    var12,
                    var13,
                    var9,
                    var23,
                    AY.x,
                    AY.y,
                    AY.z
                );
                vertex(
                    var4,
                    var1,
                    var14 - var17 + var20,
                    var15 - var18 + var21,
                    var16 - var19 + var22,
                    0.0F,
                    1.0F,
                    var11,
                    var12,
                    var13,
                    var9,
                    var23,
                    AY.x,
                    AY.y,
                    AY.z
                );
                vertex(
                    var4,
                    var1,
                    var14 + var17 + var20,
                    var15 + var18 + var21,
                    var16 + var19 + var22,
                    1.0F,
                    1.0F,
                    var11,
                    var12,
                    var13,
                    var9,
                    var23,
                    AY.x,
                    AY.y,
                    AY.z
                );
                vertex(
                    var4,
                    var1,
                    var14 + var17 - var20,
                    var15 + var18 - var21,
                    var16 + var19 - var22,
                    1.0F,
                    0.0F,
                    var11,
                    var12,
                    var13,
                    var9,
                    var23,
                    AY.x,
                    AY.y,
                    AY.z
                );
            }
        }
    }

    private static float shrink(int var0, float var1) {
        if ((flags[var0] & 8) == 0) {
            return 1.0F;
        }

        float var2 = (age[var0] + var1) / life[var0];
        return var2 < 0.8F ? 1.0F : 1.0F - (var2 - 0.8F) / 0.2F;
    }

    private static void orient(float var0, float var1) {
        float var2 = Mth.cos(var0);
        float var3 = Mth.sin(var0);
        float var4 = Mth.cos(var1);
        float var5 = Mth.sin(var1);
        AX.set(var4, 0.0F, -var5);
        AY.set(var5 * var3, var2, var4 * var3);
        AZ.set(var5 * var2, -var3, var4 * var2);
    }

    private static void cube(VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, int var6, int var7) {
        face(var0, var1, var2, var3, var4, var5, AY, AZ, AX, var6, var7);
        face(var0, var1, var2, var3, var4, var5, -1, AY, AZ, AX, var6, var7);
        face(var0, var1, var2, var3, var4, var5, AX, AY, AZ, var6, var7);
        face(var0, var1, var2, var3, var4, var5, -1, AX, AY, AZ, var6, var7);
        face(var0, var1, var2, var3, var4, var5, AZ, AX, AY, var6, var7);
        face(var0, var1, var2, var3, var4, var5, -1, AZ, AX, AY, var6, var7);
    }

    private static void face(
        VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, Vector3f var6, Vector3f var7, Vector3f var8, int var9, int var10
    ) {
        face(var0, var1, var2, var3, var4, var5, 1, var6, var7, var8, var9, var10);
    }

    private static void face(
        VertexConsumer var0,
        Matrix4f var1,
        float var2,
        float var3,
        float var4,
        float var5,
        int var6,
        Vector3f var7,
        Vector3f var8,
        Vector3f var9,
        int var10,
        int var11
    ) {
        float var12 = var7.x * var6;
        float var13 = var7.y * var6;
        float var14 = var7.z * var6;
        float var15 = packLighting ? 1.0F : 0.72F + 0.28F * var13;
        float var16 = (var10 >> 16 & 0xFF) / 255.0F * var15;
        float var17 = (var10 >> 8 & 0xFF) / 255.0F * var15;
        float var18 = (var10 & 0xFF) / 255.0F * var15;
        float var19 = var2 + var12 * var5;
        float var20 = var3 + var13 * var5;
        float var21 = var4 + var14 * var5;
        float var22 = var6;
        float var23 = var8.x * var5;
        float var24 = var8.y * var5;
        float var25 = var8.z * var5;
        float var26 = var9.x * var5 * var22;
        float var27 = var9.y * var5 * var22;
        float var28 = var9.z * var5 * var22;
        vertex(
            var0, var1, var19 - var23 - var26, var20 - var24 - var27, var21 - var25 - var28, 0.0F, 0.0F, var16, var17, var18, 1.0F, var11, var12, var13, var14
        );
        vertex(
            var0, var1, var19 + var23 - var26, var20 + var24 - var27, var21 + var25 - var28, 1.0F, 0.0F, var16, var17, var18, 1.0F, var11, var12, var13, var14
        );
        vertex(
            var0, var1, var19 + var23 + var26, var20 + var24 + var27, var21 + var25 + var28, 1.0F, 1.0F, var16, var17, var18, 1.0F, var11, var12, var13, var14
        );
        vertex(
            var0, var1, var19 - var23 + var26, var20 - var24 + var27, var21 - var25 + var28, 0.0F, 1.0F, var16, var17, var18, 1.0F, var11, var12, var13, var14
        );
    }

    private static void flake(VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, int var7, int var8) {
        float var9 = (var7 >> 16 & 0xFF) / 255.0F;
        float var10 = (var7 >> 8 & 0xFF) / 255.0F;
        float var11 = (var7 & 0xFF) / 255.0F;
        float var12 = AX.x * var5;
        float var13 = AX.y * var5;
        float var14 = AX.z * var5;
        float var15 = AZ.x * var6;
        float var16 = AZ.y * var6;
        float var17 = AZ.z * var6;
        float var18 = packLighting ? 1.0F : 0.8F + 0.2F * Math.abs(AY.y);
        vertex(
            var0,
            var1,
            var2 - var12 - var15,
            var3 - var13 - var16,
            var4 - var14 - var17,
            0.0F,
            0.0F,
            var9 * var18,
            var10 * var18,
            var11 * var18,
            1.0F,
            var8,
            AY.x,
            AY.y,
            AY.z
        );
        vertex(
            var0,
            var1,
            var2 - var12 + var15,
            var3 - var13 + var16,
            var4 - var14 + var17,
            0.0F,
            1.0F,
            var9 * var18,
            var10 * var18,
            var11 * var18,
            1.0F,
            var8,
            AY.x,
            AY.y,
            AY.z
        );
        vertex(
            var0,
            var1,
            var2 + var12 + var15,
            var3 + var13 + var16,
            var4 + var14 + var17,
            1.0F,
            1.0F,
            var9 * var18,
            var10 * var18,
            var11 * var18,
            1.0F,
            var8,
            AY.x,
            AY.y,
            AY.z
        );
        vertex(
            var0,
            var1,
            var2 + var12 - var15,
            var3 + var13 - var16,
            var4 + var14 - var17,
            1.0F,
            0.0F,
            var9 * var18,
            var10 * var18,
            var11 * var18,
            1.0F,
            var8,
            AY.x,
            AY.y,
            AY.z
        );
        float var19 = packLighting ? 1.0F : var18 * 0.85F;
        vertex(
            var0,
            var1,
            var2 - var12 - var15,
            var3 - var13 - var16,
            var4 - var14 - var17,
            0.0F,
            0.0F,
            var9 * var19,
            var10 * var19,
            var11 * var19,
            1.0F,
            var8,
            -AY.x,
            -AY.y,
            -AY.z
        );
        vertex(
            var0,
            var1,
            var2 + var12 - var15,
            var3 + var13 - var16,
            var4 + var14 - var17,
            1.0F,
            0.0F,
            var9 * var19,
            var10 * var19,
            var11 * var19,
            1.0F,
            var8,
            -AY.x,
            -AY.y,
            -AY.z
        );
        vertex(
            var0,
            var1,
            var2 + var12 + var15,
            var3 + var13 + var16,
            var4 + var14 + var17,
            1.0F,
            1.0F,
            var9 * var19,
            var10 * var19,
            var11 * var19,
            1.0F,
            var8,
            -AY.x,
            -AY.y,
            -AY.z
        );
        vertex(
            var0,
            var1,
            var2 - var12 + var15,
            var3 - var13 + var16,
            var4 - var14 + var17,
            0.0F,
            1.0F,
            var9 * var19,
            var10 * var19,
            var11 * var19,
            1.0F,
            var8,
            -AY.x,
            -AY.y,
            -AY.z
        );
    }

    private static void glow(VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
        float var10 = RIGHT.x * var5;
        float var11 = RIGHT.y * var5;
        float var12 = RIGHT.z * var5;
        float var13 = UP.x * var5;
        float var14 = UP.y * var5;
        float var15 = UP.z * var5;
        int var16 = LightmapUtil.FULL_BRIGHT;
        vertex(var0, var1, var2 - var10 - var13, var3 - var11 - var14, var4 - var12 - var15, 0.0F, 1.0F, var6, var7, var8, var9, var16, 0.0F, 1.0F, 0.0F);
        vertex(var0, var1, var2 - var10 + var13, var3 - var11 + var14, var4 - var12 + var15, 0.0F, 0.0F, var6, var7, var8, var9, var16, 0.0F, 1.0F, 0.0F);
        vertex(var0, var1, var2 + var10 + var13, var3 + var11 + var14, var4 + var12 + var15, 1.0F, 0.0F, var6, var7, var8, var9, var16, 0.0F, 1.0F, 0.0F);
        vertex(var0, var1, var2 + var10 - var13, var3 + var11 - var14, var4 + var12 - var15, 1.0F, 1.0F, var6, var7, var8, var9, var16, 0.0F, 1.0F, 0.0F);
    }

    private static void streak(
        VertexConsumer var0, Matrix4f var1, Vec3 var2, double var3, double var5, double var7, float var9, float var10, float var11, float var12, float var13
    ) {
        float var14 = (float)(var3 - var2.x);
        float var15 = (float)(var5 - var2.y);
        float var16 = (float)(var7 - var2.z);
        float var17 = var14 - TAIL.x;
        float var18 = var15 - TAIL.y;
        float var19 = var16 - TAIL.z;
        TO_CAM.set(-var14, -var15, -var16);
        TAIL.cross(TO_CAM, SIDE);
        if (!(SIDE.lengthSquared() < 1.0E-10F)) {
            SIDE.normalize(var9);
            int var20 = LightmapUtil.FULL_BRIGHT;
            vertex(var0, var1, var17 - SIDE.x, var18 - SIDE.y, var19 - SIDE.z, 0.0F, 0.0F, var10, var11, var12, var13, var20, 0.0F, 1.0F, 0.0F);
            vertex(var0, var1, var14 - SIDE.x, var15 - SIDE.y, var16 - SIDE.z, 0.0F, 1.0F, var10, var11, var12, var13, var20, 0.0F, 1.0F, 0.0F);
            vertex(var0, var1, var14 + SIDE.x, var15 + SIDE.y, var16 + SIDE.z, 1.0F, 1.0F, var10, var11, var12, var13, var20, 0.0F, 1.0F, 0.0F);
            vertex(var0, var1, var17 + SIDE.x, var18 + SIDE.y, var19 + SIDE.z, 1.0F, 0.0F, var10, var11, var12, var13, var20, 0.0F, 1.0F, 0.0F);
        }
    }

    private static void vertex(
        VertexConsumer var0,
        Matrix4f var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        int var11,
        float var12,
        float var13,
        float var14
    ) {
        var0.addVertex(var1, var2, var3, var4)
            .setColor(var7, var8, var9, var10)
            .setUv(var5, var6)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(var11)
            .setNormal(var12, var13, var14);
    }
}
