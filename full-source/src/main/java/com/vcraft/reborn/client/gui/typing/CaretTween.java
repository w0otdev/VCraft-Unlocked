package com.vcraft.reborn.client.gui.typing;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class CaretTween {
    private float from;
    private float to;
    private float shown;
    private long start;
    private boolean primed;

    float update(float var1, long var2, boolean var4) {
        if (this.primed && var4) {
            if (var1 != this.to) {
                this.from = this.shown;
                this.to = var1;
                this.start = var2;
            }

            float var5 = TypingCurves.progress(var2 - this.start, 210L);
            this.shown = this.from + (this.to - this.from) * TypingCurves.cubicOut(var5);
            return this.shown;
        } else {
            this.from = var1;
            this.to = var1;
            this.shown = var1;
            this.start = var2 - 210L;
            this.primed = true;
            return var1;
        }
    }

    boolean sliding(long var1) {
        return this.primed && this.from != this.to && var1 - this.start < 210L;
    }

    long restingSince() {
        return this.start + 210L;
    }

    void reset() {
        this.primed = false;
    }
}
