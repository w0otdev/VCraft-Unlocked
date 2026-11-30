package com.vcraft.reborn.client.particles;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.render.FxDraw;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public final class Quads {
    public static final int FULL_BRIGHT = 15728880;

    private Quads() {
    }

    public static float red(int var0) {
        return (var0 >> 16 & 0xFF) / 255.0F;
    }

    public static float green(int var0) {
        return (var0 >> 8 & 0xFF) / 255.0F;
    }

    public static float blue(int var0) {
        return (var0 & 0xFF) / 255.0F;
    }

    public static void billboard(
        Frame var0,
        VertexConsumer var1,
        double var2,
        double var4,
        double var6,
        float var8,
        float var9,
        int var10,
        float var11,
        float var12,
        float var13,
        float var14,
        float var15,
        int var16
    ) {
        FxDraw.billboard(
            var1,
            var0.pose,
            var0.right,
            var0.up,
            var0.camPos,
            var2,
            var4,
            var6,
            var8,
            var9,
            red(var10),
            green(var10),
            blue(var10),
            var11,
            var12,
            var13,
            var14,
            var15,
            var16
        );
    }

    public static void billboard(
        Frame var0, VertexConsumer var1, double var2, double var4, double var6, float var8, float var9, int var10, float var11, int var12
    ) {
        billboard(var0, var1, var2, var4, var6, var8, var9, var10, var11, 0.0F, 0.0F, 1.0F, 1.0F, var12);
    }

    public static void flat(
        Frame var0,
        VertexConsumer var1,
        double var2,
        double var4,
        double var6,
        float var8,
        float var9,
        int var10,
        float var11,
        float var12,
        float var13,
        float var14,
        float var15,
        int var16
    ) {
        float var17 = Mth.cos(var9) * var8;
        float var18 = Mth.sin(var9) * var8;
        float var19 = (float)(var2 - var0.camPos.x);
        float var20 = (float)(var4 - var0.camPos.y);
        float var21 = (float)(var6 - var0.camPos.z);
        float var22 = red(var10);
        float var23 = green(var10);
        float var24 = blue(var10);
        FxDraw.vertex(var1, var0.pose, var19 - var17 + var18, var20, var21 - var18 - var17, var12, var13, var22, var23, var24, var11, var16);
        FxDraw.vertex(var1, var0.pose, var19 - var17 - var18, var20, var21 - var18 + var17, var12, var15, var22, var23, var24, var11, var16);
        FxDraw.vertex(var1, var0.pose, var19 + var17 - var18, var20, var21 + var18 + var17, var14, var15, var22, var23, var24, var11, var16);
        FxDraw.vertex(var1, var0.pose, var19 + var17 + var18, var20, var21 + var18 - var17, var14, var13, var22, var23, var24, var11, var16);
    }

    public static void openBox(Frame var0, VertexConsumer var1, double var2, double var4, double var6, float var8, float var9, int var10, float var11) {
        float var12 = (float)(var2 - var8 - var0.camPos.x);
        float var13 = (float)(var2 + var8 - var0.camPos.x);
        float var14 = (float)(var6 - var8 - var0.camPos.z);
        float var15 = (float)(var6 + var8 - var0.camPos.z);
        float var16 = (float)(var4 - var0.camPos.y);
        float var17 = var16 + var9;
        float var18 = red(var10);
        float var19 = green(var10);
        float var20 = blue(var10);
        wall(var1, var0, var12, var14, var13, var14, var16, var17, var18, var19, var20, var11);
        wall(var1, var0, var13, var14, var13, var15, var16, var17, var18, var19, var20, var11);
        wall(var1, var0, var13, var15, var12, var15, var16, var17, var18, var19, var20, var11);
        wall(var1, var0, var12, var15, var12, var14, var16, var17, var18, var19, var20, var11);
    }

    private static void wall(
        VertexConsumer var0,
        Frame var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11
    ) {
        int var12 = 15728880;
        FxDraw.vertex(var0, var1.pose, var2, var6, var3, 0.0F, 1.0F, var8, var9, var10, var11, var12);
        FxDraw.vertex(var0, var1.pose, var4, var6, var5, 1.0F, 1.0F, var8, var9, var10, var11, var12);
        FxDraw.vertex(var0, var1.pose, var4, var7, var5, 1.0F, 0.0F, var8, var9, var10, var11, var12);
        FxDraw.vertex(var0, var1.pose, var2, var7, var3, 0.0F, 0.0F, var8, var9, var10, var11, var12);
    }

    public static void wall(
        Frame var0,
        VertexConsumer var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        int var8,
        int var9,
        int var10,
        int var11,
        float var12
    ) {
        int var13 = 15728880;
        FxDraw.vertex(var1, var0.pose, var2, var6, var3, 0.0F, 1.0F, red(var8), green(var8), blue(var8), var12, var13);
        FxDraw.vertex(var1, var0.pose, var4, var6, var5, 1.0F, 1.0F, red(var9), green(var9), blue(var9), var12, var13);
        FxDraw.vertex(var1, var0.pose, var4, var7, var5, 1.0F, 0.0F, red(var10), green(var10), blue(var10), var12, var13);
        FxDraw.vertex(var1, var0.pose, var2, var7, var3, 0.0F, 0.0F, red(var11), green(var11), blue(var11), var12, var13);
    }
}
