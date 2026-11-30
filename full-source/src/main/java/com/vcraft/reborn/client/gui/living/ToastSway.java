package com.vcraft.reborn.client.gui.living;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class ToastSway {
    private static final double CYCLE_S = 3.4;
    private static final float TILT_RAD = 0.15F;
    private static final float BOB_PX = 0.9F;

    private ToastSway() {
    }

    public static boolean push(Matrix3x2fStack var0, int var1, int var2, int var3) {
        if (!LivingGuiSettings.toastSway) {
            return false;
        }

        double var4 = (var1 & 65535) / 65536.0 * Math.PI * 2.0;
        double var6 = System.nanoTime() / 1.0E9 / 3.4 * Math.PI * 2.0 + var4;
        double var8 = Math.sin(var6);
        var8 = Math.signum(var8) * Math.pow(Math.abs(var8), 0.8);
        float var10 = (float)(0.15F * var8);
        float var11 = (float)(0.9F * Math.sin(var6 * 2.0));
        float var12 = var2 + 8.0F;
        float var13 = var3 + 8.0F;
        var0.pushMatrix();
        var0.translate(var12, var13 + var11);
        var0.rotate(var10);
        var0.translate(-var12, -var13);
        return true;
    }
}
