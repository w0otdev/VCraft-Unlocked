package com.vcraft.reborn.client.gui.scroll;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class FieldScroll {
    private static final double APPEND_CARET_W = 6.0;
    private final Glide glide = new Glide();
    private boolean primed;
    private boolean manual;
    private double manualTarget;
    private int lastCursor = -1;
    private int lastLength = -1;
    private double lastCaretPx = -1.0;
    private double shownView;

    public double resolve(int var1, int var2, double var3, double var5, int var7, double var8, boolean var10, boolean var11) {
        boolean var14 = var1 != this.lastCursor || var2 != this.lastLength;
        if (var14) {
            this.manual = false;
        }

        double var12 = var10 ? 6.0 : 0.0;
        double var18 = var11 && !(var5 + var12 <= var7)
            ? (this.manual ? Glide.clamp(this.manualTarget, 0.0, Math.max(0.0, var5 - var7)) : this.followCaret(var3, var5, var7, var10))
            : (var11 ? 0.0 : var8);
        this.lastCursor = var1;
        this.lastLength = var2;
        this.lastCaretPx = var3;
        if (this.primed && var11) {
            if (var18 != this.glide.target()) {
                this.glide.aim(var18);
            }

            this.glide.update(ScrollSettings.smoothness(), PixelGrid.epsilon());
        } else {
            this.glide.jump(var18);
            this.primed = true;
        }

        this.shownView = this.glide.value();
        return this.shownView;
    }

    private double followCaret(double var1, double var3, int var5, boolean var6) {
        double var7 = this.glide.target();
        double var9 = 0.1;
        double var11 = Math.min(var9, 0.5) * var5;
        double var13 = var1 + (var6 ? 6.0 : 1.0);
        double var15 = var13 - (var5 - var11);
        double var17 = var1 - var11;
        double var19 = var7;
        if (var9 > 0.5) {
            if (this.lastCaretPx >= 0.0 && var1 > this.lastCaretPx) {
                var19 = Math.max(var19, var15);
            } else if (this.lastCaretPx >= 0.0 && var1 < this.lastCaretPx) {
                var19 = Math.min(var19, var17);
            }

            var19 = Glide.clamp(var19, var13 - var5, var1);
        } else {
            var19 = Glide.clamp(var19, var15, var17);
        }

        double var21 = Math.max(0.0, var3 + (var6 ? 6.0 : 0.0) + var11 - var5);
        return Glide.clamp(var19, 0.0, var21);
    }

    public void wheel(double var1, double var3, int var5) {
        double var6 = Math.max(0.0, var3 - var5);
        double var8 = this.manual ? this.manualTarget : this.glide.target();
        this.manualTarget = Glide.clamp(var8 + var1, 0.0, var6);
        this.manual = true;
    }

    public double shownView() {
        return this.shownView;
    }

    public void reset() {
        this.primed = false;
        this.manual = false;
        this.lastCursor = -1;
        this.lastLength = -1;
        this.lastCaretPx = -1.0;
    }
}
