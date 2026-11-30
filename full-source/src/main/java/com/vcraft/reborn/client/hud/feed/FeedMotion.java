package com.vcraft.reborn.client.hud.feed;

import net.minecraft.util.Mth;

final class FeedMotion {
    static final int BUMP_TICKS = 18;
    static final int REFLOW_TICKS = 10;

    private FeedMotion() {
    }

    static float easeOutCubic(float var0) {
        float var1 = 1.0F - Mth.clamp(var0, 0.0F, 1.0F);
        return 1.0F - var1 * var1 * var1;
    }

    static float easeInCubic(float var0) {
        float var1 = Mth.clamp(var0, 0.0F, 1.0F);
        return var1 * var1 * var1;
    }

    static float easeOutElastic(float var0) {
        if (var0 <= 0.0F) {
            return 0.0F;
        }

        if (var0 >= 1.0F) {
            return 1.0F;
        }

        float var1 = (float) (Math.PI * 2.0 / 3.0);
        return (float)(Math.pow(2.0, -10.0 * var0) * Math.sin((var0 * 10.0 - 0.75) * var1) + 1.0);
    }

    static float bumpScale(float var0) {
        if (var0 < 0.0F) {
            return 1.0F;
        } else {
            return var0 < 1.0F ? Mth.lerp(var0, 1.0F, 0.5F) : 0.5F + 0.5F * easeOutElastic((var0 - 1.0F) / 17.0F);
        }
    }

    static float slide(float var0, float var1, int var2, boolean var3) {
        float var4 = Math.max(1, var2);
        float var5 = var0 < var4 ? 1.0F - easeOutCubic(var0 / var4) : 0.0F;
        float var6 = var3 && var1 < var4 ? easeInCubic(1.0F - Math.max(0.0F, var1) / var4) : 0.0F;
        return Math.max(var5, var6);
    }

    static String shortAmount(long var0) {
        if (var0 >= 1000000000L) {
            return var0 / 1000000000L + "B";
        } else if (var0 >= 1000000L) {
            return var0 / 1000000L + "M";
        } else {
            return var0 >= 1000L ? var0 / 1000L + "K" : Long.toString(var0);
        }
    }

    static int orbFrame(long var0) {
        if (var0 >= 2477L) {
            return 10;
        } else if (var0 >= 1237L) {
            return 9;
        } else if (var0 >= 617L) {
            return 8;
        } else if (var0 >= 307L) {
            return 7;
        } else if (var0 >= 149L) {
            return 6;
        } else if (var0 >= 73L) {
            return 5;
        } else if (var0 >= 37L) {
            return 4;
        } else if (var0 >= 17L) {
            return 3;
        } else if (var0 >= 7L) {
            return 2;
        } else {
            return var0 >= 3L ? 1 : 0;
        }
    }
}
