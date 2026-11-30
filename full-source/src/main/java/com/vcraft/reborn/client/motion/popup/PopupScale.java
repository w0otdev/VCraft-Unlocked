package com.vcraft.reborn.client.motion.popup;

import com.vcraft.reborn.client.motion.Ease;
import com.vcraft.reborn.client.motion.MotionClock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class PopupScale {
    private static final float FROM = 0.95F;
    private static final long DURATION_MS = 210L;
    private final long startMs;
    private boolean settled;

    PopupScale(long var1) {
        this.startMs = var1;
    }

    static PopupScale startingNow() {
        return new PopupScale(MotionClock.now());
    }

    boolean animating(long var1) {
        if (this.settled) {
            return false;
        } else if (var1 - this.startMs >= 210L) {
            this.settled = true;
            return false;
        } else {
            return true;
        }
    }

    float scale(long var1) {
        return !this.animating(var1) ? 1.0F : 0.95F + 0.050000012F * Ease.outCubic(Ease.progress(var1, this.startMs, 210L));
    }
}
