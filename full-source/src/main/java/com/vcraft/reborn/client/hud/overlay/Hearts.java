package com.vcraft.reborn.client.hud.overlay;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class Hearts {
    static final int EMPTY = 0;
    static final int HALF = 1;
    static final int FULL = 2;

    private Hearts() {
    }

    static float centreX(int var0, int var1) {
        return var0 / 2 - 91 + var1 % 10 * 8 + 4;
    }

    static float centreY(int var0, int var1, int var2) {
        int var3 = Math.max(10 - (var2 - 2), 3);
        return var0 - 39 + 4 - var1 / 10 * var3;
    }

    static float mountCentreX(int var0, int var1) {
        return var0 / 2 + 91 - var1 % 10 * 8 - 5;
    }

    static float mountCentreY(int var0, int var1) {
        return var0 - 39 + 4 - var1 / 10 * 10;
    }

    static int state(float var0, int var1) {
        int var2 = 2 * var1 + 1;
        int var3 = (int)Math.ceil(var0);
        if (var2 < var3) {
            return 2;
        } else {
            return var2 == var3 ? 1 : 0;
        }
    }

    static boolean lost(int var0, int var1) {
        return var1 < var0;
    }

    static int ceilHalf(float var0) {
        return (int)Math.ceil(var0 / 2.0F);
    }
}
