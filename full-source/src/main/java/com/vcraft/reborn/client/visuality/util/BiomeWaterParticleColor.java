package com.vcraft.reborn.client.visuality.util;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;

public final class BiomeWaterParticleColor {
    private static final float COLOR_INTENSITY = 0.2F;
    private static final float WHITE_INTENSITY = 0.8F;

    private BiomeWaterParticleColor() {
    }

    public static void apply(SingleQuadParticle var0, ClientLevel var1, double var2, double var4, double var6) {
        int var8 = BiomeColors.getAverageWaterColor(var1, BlockPos.containing(var2, var4, var6));
        float var9 = 0.8F + 0.2F * (ARGB.red(var8) / 255.0F);
        float var10 = 0.8F + 0.2F * (ARGB.green(var8) / 255.0F);
        float var11 = 0.8F + 0.2F * (ARGB.blue(var8) / 255.0F);
        var0.setColor(var9, var10, var11);
    }

    public static void applyExact(SingleQuadParticle var0, ClientLevel var1, double var2, double var4, double var6) {
        int var8 = BiomeColors.getAverageWaterColor(var1, BlockPos.containing(var2, var4, var6));
        var0.setColor(ARGB.red(var8) / 255.0F, ARGB.green(var8) / 255.0F, ARGB.blue(var8) / 255.0F);
    }
}
