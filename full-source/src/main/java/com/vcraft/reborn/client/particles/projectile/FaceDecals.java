package com.vcraft.reborn.client.particles.projectile;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.render.FxDraw;
import com.vcraft.reborn.client.util.LightmapUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
final class FaceDecals {
    private static final Vector3f U = new Vector3f();
    private static final Vector3f V = new Vector3f();

    private FaceDecals() {
    }

    static int light(ClientLevel var0, double var1, double var3, double var5, Direction var7) {
        return LightmapUtil.getLightColorIfLoaded(
            var0, BlockPos.containing(var1 + var7.getStepX() * 0.1, var3 + var7.getStepY() * 0.1, var5 + var7.getStepZ() * 0.1)
        );
    }

    static void quad(
        VertexConsumer var0,
        Frame var1,
        double var2,
        double var4,
        double var6,
        Direction var8,
        float var9,
        float var10,
        float var11,
        float var12,
        float var13,
        float var14,
        int var15
    ) {
        faceBasis(var8, var9);
        float var16 = (float)(var2 - var1.camPos.x);
        float var17 = (float)(var4 - var1.camPos.y);
        float var18 = (float)(var6 - var1.camPos.z);
        float var19 = var10;
        FxDraw.vertex(
            var0,
            var1.pose,
            var16 - (U.x + V.x) * var19,
            var17 - (U.y + V.y) * var19,
            var18 - (U.z + V.z) * var19,
            0.0F,
            0.0F,
            var11,
            var12,
            var13,
            var14,
            var15
        );
        FxDraw.vertex(
            var0,
            var1.pose,
            var16 + (-U.x + V.x) * var19,
            var17 + (-U.y + V.y) * var19,
            var18 + (-U.z + V.z) * var19,
            0.0F,
            1.0F,
            var11,
            var12,
            var13,
            var14,
            var15
        );
        FxDraw.vertex(
            var0,
            var1.pose,
            var16 + (U.x + V.x) * var19,
            var17 + (U.y + V.y) * var19,
            var18 + (U.z + V.z) * var19,
            1.0F,
            1.0F,
            var11,
            var12,
            var13,
            var14,
            var15
        );
        FxDraw.vertex(
            var0,
            var1.pose,
            var16 + (U.x - V.x) * var19,
            var17 + (U.y - V.y) * var19,
            var18 + (U.z - V.z) * var19,
            1.0F,
            0.0F,
            var11,
            var12,
            var13,
            var14,
            var15
        );
    }

    private static void faceBasis(Direction var0, float var1) {
        float var2;
        float var3;
        float var4;
        float var5;
        float var6;

        float var7 = switch (var0.getAxis()) {
            case Y -> {
                var6 = 1.0F;
                var5 = 0.0F;
                var4 = 0.0F;
                var3 = 0.0F;
                var2 = 0.0F;
                yield 1.0F;
            }
            case X -> {
                var6 = 0.0F;
                var5 = 1.0F;
                var4 = 0.0F;
                var3 = 0.0F;
                var2 = 0.0F;
                yield 1.0F;
            }
            default -> {
                var6 = 1.0F;
                var5 = 0.0F;
                var4 = 0.0F;
                var3 = 0.0F;
                var2 = 1.0F;
                yield 0.0F;
            }
        };
        float var8 = Mth.cos(var1);
        float var9 = Mth.sin(var1);
        U.set(var6 * var8 + var3 * var9, var5 * var8 + var2 * var9, var4 * var8 + var7 * var9);
        V.set(var3 * var8 - var6 * var9, var2 * var8 - var5 * var9, var7 * var8 - var4 * var9);
    }
}
