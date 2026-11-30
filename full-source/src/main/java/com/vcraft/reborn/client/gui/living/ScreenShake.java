package com.vcraft.reborn.client.gui.living;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ScreenShake {
    private static final float PEAK_PX = 1.6F;
    private static final float DECAY_S = 0.1F;
    private static final float LENGTH_S = 0.42F;
    private static final float FREQ_X_HZ = 16.5F;
    private static final float FREQ_Y_HZ = 21.0F;
    private static long startNs = Long.MIN_VALUE;
    private static float phaseX;
    private static float phaseY;

    private ScreenShake() {
    }

    public static void kick() {
        ThreadLocalRandom var0 = ThreadLocalRandom.current();
        phaseX = var0.nextFloat() * (float) (Math.PI * 2);
        phaseY = var0.nextFloat() * (float) (Math.PI * 2);
        startNs = System.nanoTime();
    }

    public static void stop() {
        startNs = Long.MIN_VALUE;
    }

    static boolean offset(long var0, float[] var2) {
        if (startNs == Long.MIN_VALUE) {
            var2[0] = 0.0F;
            var2[1] = 0.0F;
            return false;
        } else {
            float var3 = (float)(var0 - startNs) / 1.0E9F;
            if (!(var3 < 0.0F) && !(var3 >= 0.42F)) {
                float var4 = 1.0F - var3 / 0.42F;
                float var5 = 1.6F * (float)Math.exp(-var3 / 0.1F) * Math.min(1.0F, var4 * 4.0F);
                double var6 = (Math.PI * 2) * var3;
                var2[0] = var5 * (float)Math.sin(var6 * 16.5 + phaseX);
                var2[1] = var5 * 0.8F * (float)Math.sin(var6 * 21.0 + phaseY);
                return true;
            } else {
                startNs = Long.MIN_VALUE;
                var2[0] = 0.0F;
                var2[1] = 0.0F;
                return false;
            }
        }
    }
}
