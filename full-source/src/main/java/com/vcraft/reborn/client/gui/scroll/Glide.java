package com.vcraft.reborn.client.gui.scroll;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public final class Glide {
    private static final double REFERENCE_MS = 50.0;
    private double value;
    private double target;
    private long lastNanos;

    public Glide() {
    }

    public Glide(double var1) {
        this.jump(var1);
    }

    public double value() {
        return this.value;
    }

    public double target() {
        return this.target;
    }

    public boolean settled() {
        return this.value == this.target;
    }

    public void jump(double var1) {
        this.value = var1;
        this.target = var1;
        this.lastNanos = System.nanoTime();
    }

    public void aim(double var1) {
        if (this.value == this.target) {
            this.lastNanos = System.nanoTime();
        }

        this.target = var1;
    }

    public void push(double var1, double var3, double var5) {
        this.aim(clamp(this.target + var1, var3, var5));
    }

    public void shift(double var1) {
        this.value += var1;
        this.target += var1;
    }

    public double update(double var1, double var3) {
        long var5 = System.nanoTime();
        double var7 = (var5 - this.lastNanos) / 1000000.0;
        this.lastNanos = var5;
        if (this.value == this.target) {
            return this.value;
        }

        if (!(var1 <= 0.0) && !(var7 <= 0.0)) {
            double var9 = (this.value - this.target) * Math.pow(var1, var7 / 50.0);
            this.value = Math.abs(var9) < var3 ? this.target : this.target + var9;
            return this.value;
        }

        if (var1 <= 0.0) {
            this.value = this.target;
        }

        return this.value;
    }

    public static double follow(double var0, double var2, double var4, double var6) {
        if (var4 <= 0.0) {
            return var2;
        }

        double var8 = (var0 - var2) * Math.pow(var4, Minecraft.getInstance().getDeltaTracker().getRealtimeDeltaTicks());
        return Math.abs(var8) < var6 ? var2 : var2 + var8;
    }

    public static double clamp(double var0, double var2, double var4) {
        return var0 < var2 ? var2 : Math.min(var0, var4);
    }
}
