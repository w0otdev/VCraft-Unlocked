package com.vcraft.reborn.client.motion;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class Ease {
    private static final float BACK_OVERSHOOT = 1.70158F;
    private static final float ELASTIC_PERIOD = 0.3F;
    private static final float[] POP_KEYS = new float[]{
        0.0F,
        0.110703F,
        0.372796F,
        0.685033F,
        0.966867F,
        1.168881F,
        1.273508F,
        1.2889F,
        1.239306F,
        1.155069F,
        1.064416F,
        0.988227F,
        0.937939F,
        0.916069F,
        0.918432F,
        0.937079F,
        0.963109F,
        0.988822F,
        1.008953F,
        1.021022F,
        1.024993F,
        1.02253F,
        1.016126F,
        1.00833F,
        1.001196F,
        0.996008F,
        0.993249F,
        0.992747F,
        0.993912F,
        0.995988F,
        0.998262F,
        1.000199F,
        1.001498F
    };
    public static final double POP_CURVE_MS = 782.58;

    private Ease() {
    }

    public static float clamp01(float var0) {
        return var0 < 0.0F ? 0.0F : Math.min(var0, 1.0F);
    }

    public static float progress(long var0, long var2, long var4) {
        return clamp01((float)(var0 - var2) / (float)var4);
    }

    public static float outQuad(float var0) {
        float var1 = 1.0F - clamp01(var0);
        return 1.0F - var1 * var1;
    }

    public static float outCubic(float var0) {
        float var1 = 1.0F - clamp01(var0);
        return 1.0F - var1 * var1 * var1;
    }

    public static float outQuart(float var0) {
        float var1 = 1.0F - clamp01(var0);
        return 1.0F - var1 * var1 * var1 * var1;
    }

    public static float outQuint(float var0) {
        float var1 = 1.0F - clamp01(var0);
        return 1.0F - var1 * var1 * var1 * var1 * var1;
    }

    public static float outCirc(float var0) {
        float var1 = clamp01(var0) - 1.0F;
        return (float)Math.sqrt(1.0F - var1 * var1);
    }

    public static float inQuad(float var0) {
        float var1 = clamp01(var0);
        return var1 * var1;
    }

    public static float outExpo(float var0) {
        if (var0 <= 0.0F) {
            return 0.0F;
        } else {
            return var0 >= 1.0F ? 1.0F : 1.0F - (float)Math.pow(2.0, -10.0 * var0);
        }
    }

    public static float outBack(float var0) {
        float var1 = clamp01(var0) - 1.0F;
        return 1.0F + 2.70158F * var1 * var1 * var1 + 1.70158F * var1 * var1;
    }

    public static float outElastic(float var0) {
        if (var0 <= 0.0F) {
            return 0.0F;
        }

        if (var0 >= 1.0F) {
            return 1.0F;
        }

        double var1 = Math.sin((var0 - 0.075F) * (Math.PI * 2) / 0.3F);
        return (float)(Math.pow(2.0, -10.0 * var0) * var1 + 1.0);
    }

    public static float popCurve(double var0) {
        if (var0 <= 0.0) {
            return 0.0F;
        }

        if (var0 >= 782.58) {
            return 1.0F;
        }

        double var2 = var0 / 782.58 * (POP_KEYS.length - 1);
        int var4 = (int)var2;
        float var5 = (float)(var2 - var4);
        return POP_KEYS[var4] + (POP_KEYS[var4 + 1] - POP_KEYS[var4]) * var5;
    }
}
