package com.vcraft.reborn.client.visuality.util;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.Level;

public final class ParticleUtils {
    private ParticleUtils() {
    }

    public static void add(Level var0, ParticleOptions var1, double var2, double var4, double var6) {
        var0.addParticle(var1, var2, var4, var6, 0.0, 0.0, 0.0);
    }

    public static void add(Level var0, ParticleOptions var1, double var2, double var4, double var6, int var8) {
        var0.addParticle(var1, var2, var4, var6, var8, 0.0, 0.0);
    }

    public static void add(Level var0, ParticleOptions var1, double var2, double var4, double var6, int var8, double var9) {
        var0.addParticle(var1, var2, var4, var6, var8, var9, 0.0);
    }
}
