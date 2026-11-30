package com.vcraft.reborn.client.motion.popup;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class PreviewTransform {
    private static boolean active;
    private static float centerX;
    private static float centerY;
    private static float scale = 1.0F;
    private static float offsetX;

    private PreviewTransform() {
    }

    static void open(float var0, float var1, float var2, float var3) {
        active = true;
        centerX = var0;
        centerY = var1;
        scale = var2;
        offsetX = var3;
    }

    static void close() {
        active = false;
        scale = 1.0F;
        offsetX = 0.0F;
    }

    public static boolean active() {
        return active;
    }

    public static int mapX(int var0) {
        return active ? Math.round(centerX + (var0 - centerX) * scale + offsetX) : var0;
    }

    public static int mapY(int var0) {
        return active ? Math.round(centerY + (var0 - centerY) * scale) : var0;
    }

    public static float mapScale(float var0) {
        return active ? var0 * scale : var0;
    }
}
