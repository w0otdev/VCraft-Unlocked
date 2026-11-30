package com.vcraft.reborn.client.gui.typing;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class TypingCurves {
    static final long GROW_MS = 170L;
    static final long SHRINK_MS = 125L;
    static final long CARET_SLIDE_MS = 210L;
    static final long CARET_HOLD_MS = 220L;
    static final long SWEEP_MS = 140L;

    private TypingCurves() {
    }

    static float progress(long var0, long var2) {
        if (var0 <= 0L) {
            return 0.0F;
        } else {
            return var0 >= var2 ? 1.0F : (float)var0 / (float)var2;
        }
    }

    static float cubicOut(float var0) {
        float var1 = 1.0F - var0;
        return 1.0F - var1 * var1 * var1;
    }

    static float quadOut(float var0) {
        return 1.0F - (1.0F - var0) * (1.0F - var0);
    }
}
