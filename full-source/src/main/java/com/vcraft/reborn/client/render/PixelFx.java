package com.vcraft.reborn.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class PixelFx {
    public static final double GRID = 16.0;
    public static final float FPS = 12.0F;

    private PixelFx() {
    }

    public static double snap(double var0) {
        return Math.round(var0 * 16.0) / 16.0;
    }

    public static float snapHalf(float var0) {
        return Math.max(1, Math.round(var0 * 2.0F * 16.0F)) / 32.0F;
    }

    public static float texels(int var0) {
        return var0 / 32.0F;
    }

    public static float steppedAge(float var0) {
        return (float)Math.floor(var0 * 12.0F) / 12.0F;
    }

    public static float quarterTurn(float var0) {
        return Math.round(var0 / (float) (Math.PI / 2)) * (float) (Math.PI / 2);
    }
}
