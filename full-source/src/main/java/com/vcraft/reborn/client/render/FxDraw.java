package com.vcraft.reborn.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.util.LightmapUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class FxDraw {
    public static final int FULL_BRIGHT = 15728880;
    private static final int NO_OVERLAY = 0;

    private FxDraw() {
    }

    public static void billboard(
        VertexConsumer var0,
        Matrix4f var1,
        Vector3f var2,
        Vector3f var3,
        Vec3 var4,
        double var5,
        double var7,
        double var9,
        float var11,
        float var12,
        float var13,
        float var14,
        float var15,
        float var16,
        float var17,
        float var18,
        int var19
    ) {
        billboard(var0, var1, var2, var3, var4, var5, var7, var9, var11, var12, var13, var14, var15, var16, var17, 0.0F, var18, 1.0F, var19);
    }

    public static void billboard(
        VertexConsumer var0,
        Matrix4f var1,
        Vector3f var2,
        Vector3f var3,
        Vec3 var4,
        double var5,
        double var7,
        double var9,
        float var11,
        float var12,
        float var13,
        float var14,
        float var15,
        float var16,
        float var17,
        float var18,
        float var19,
        float var20,
        int var21
    ) {
        float var22 = Mth.cos(var12) * var11;
        float var23 = Mth.sin(var12) * var11;
        float var24 = var2.x * var22 + var3.x * var23;
        float var25 = var2.y * var22 + var3.y * var23;
        float var26 = var2.z * var22 + var3.z * var23;
        float var27 = var3.x * var22 - var2.x * var23;
        float var28 = var3.y * var22 - var2.y * var23;
        float var29 = var3.z * var22 - var2.z * var23;
        float var30 = (float)(var5 - var4.x);
        float var31 = (float)(var7 - var4.y);
        float var32 = (float)(var9 - var4.z);
        vertex(var0, var1, var30 - var24 - var27, var31 - var25 - var28, var32 - var26 - var29, var17, var20, var13, var14, var15, var16, var21);
        vertex(var0, var1, var30 - var24 + var27, var31 - var25 + var28, var32 - var26 + var29, var17, var18, var13, var14, var15, var16, var21);
        vertex(var0, var1, var30 + var24 + var27, var31 + var25 + var28, var32 + var26 + var29, var19, var18, var13, var14, var15, var16, var21);
        vertex(var0, var1, var30 + var24 - var27, var31 + var25 - var28, var32 + var26 - var29, var19, var20, var13, var14, var15, var16, var21);
    }

    public static void horizontalQuad(
        VertexConsumer var0,
        Matrix4f var1,
        Vec3 var2,
        double var3,
        double var5,
        double var7,
        float var9,
        float var10,
        float var11,
        float var12,
        float var13,
        float var14,
        float var15,
        float var16,
        int var17
    ) {
        float var18 = Mth.cos(var10) * var9;
        float var19 = Mth.sin(var10) * var9;
        float var20 = (float)(var3 - var2.x);
        float var21 = (float)(var5 - var2.y);
        float var22 = (float)(var7 - var2.z);
        vertex(var0, var1, var20 - var18 + var19, var21, var22 - var19 - var18, var15, 0.0F, var11, var12, var13, var14, var17);
        vertex(var0, var1, var20 - var18 - var19, var21, var22 - var19 + var18, var15, 1.0F, var11, var12, var13, var14, var17);
        vertex(var0, var1, var20 + var18 - var19, var21, var22 + var19 + var18, var16, 1.0F, var11, var12, var13, var14, var17);
        vertex(var0, var1, var20 + var18 + var19, var21, var22 + var19 - var18, var16, 0.0F, var11, var12, var13, var14, var17);
    }

    public static void streak(
        VertexConsumer var0,
        Matrix4f var1,
        Vec3 var2,
        double var3,
        double var5,
        double var7,
        Vector3f var9,
        float var10,
        float var11,
        float var12,
        float var13,
        float var14,
        int var15,
        Vector3f var16,
        Vector3f var17
    ) {
        float var18 = (float)(var3 - var2.x);
        float var19 = (float)(var5 - var2.y);
        float var20 = (float)(var7 - var2.z);
        float var21 = var18 - var9.x;
        float var22 = var19 - var9.y;
        float var23 = var20 - var9.z;
        var16.set(-var18, -var19, -var20);
        var9.cross(var16, var17);
        if (!(var17.lengthSquared() < 1.0E-8F)) {
            var17.normalize(var10);
            vertex(var0, var1, var21 - var17.x, var22 - var17.y, var23 - var17.z, 0.0F, 0.0F, var11, var12, var13, var14, var15);
            vertex(var0, var1, var18 - var17.x, var19 - var17.y, var20 - var17.z, 0.0F, 1.0F, var11, var12, var13, var14, var15);
            vertex(var0, var1, var18 + var17.x, var19 + var17.y, var20 + var17.z, 1.0F, 1.0F, var11, var12, var13, var14, var15);
            vertex(var0, var1, var21 + var17.x, var22 + var17.y, var23 + var17.z, 1.0F, 0.0F, var11, var12, var13, var14, var15);
        }
    }

    public static void vertex(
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
        int var11
    ) {
        var0.addVertex(var1, var2, var3, var4).setColor(var7, var8, var9, var10).setUv(var5, var6).setOverlay(0).setLight(var11).setNormal(0.0F, 1.0F, 0.0F);
    }

    public static int worldLight(ClientLevel var0, double var1, double var3, double var5) {
        return LightmapUtil.getLightColor(var0, BlockPos.containing(var1, var3, var5));
    }

    public static float smoothstep(float var0, float var1, float var2) {
        float var3 = Mth.clamp((var2 - var0) / (var1 - var0), 0.0F, 1.0F);
        return var3 * var3 * (3.0F - 2.0F * var3);
    }
}
