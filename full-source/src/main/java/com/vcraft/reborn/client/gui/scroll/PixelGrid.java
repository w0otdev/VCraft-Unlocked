package com.vcraft.reborn.client.gui.scroll;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public final class PixelGrid {
    private PixelGrid() {
    }

    public static int scale() {
        return Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
    }

    public static float snap(double var0) {
        int var2 = scale();
        return (float)((double)Math.round(var0 * var2) / var2);
    }

    public static float snap(double var0, double var2) {
        double var4 = scale() * var2;
        return var4 <= 0.0 ? (float)var0 : (float)(Math.round(var0 * var4) / var4);
    }

    public static double epsilon() {
        return 0.5 / scale();
    }
}
