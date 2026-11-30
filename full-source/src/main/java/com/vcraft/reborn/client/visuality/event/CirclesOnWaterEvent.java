package com.vcraft.reborn.client.visuality.event;

import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.visuality.VisualityClient;
import com.vcraft.reborn.client.visuality.config.VisualityConfig;
import com.vcraft.reborn.client.visuality.registry.VisualityParticles;
import com.vcraft.reborn.client.visuality.util.ParticleUtils;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public final class CirclesOnWaterEvent {
    private static final double WATER_CIRCLE_Y_OFFSET = -0.10625;
    private static final double SURFACE_CIRCLE_Y_OFFSET = 0.01;
    private static final int NON_WATER_SURFACE_SPAWN_REDUCTION = 4;
    private static final Random RANDOM = new Random();
    private static final VisualityConfig CONFIG = VisualityClient.CONFIG;

    private CirclesOnWaterEvent() {
    }

    public static boolean trySpawnFromRainSplash(ClientLevel var0, double var1, double var3, double var5) {
        LocalPlayer var8 = Minecraft.getInstance().player;
        if (var8 != null && shown(var0, var8)) {
            int var9 = CONFIG.waterCircles.density;
            int var10 = CONFIG.waterCircles.radius;
            if (var9 > 0 && var10 > 0) {
                Config.get();
                boolean var11 = !Config.vanillaRainSplashesEnabled();
                if (!insideConfiguredRadius(var8, var1, var5, var10)) {
                    return var11;
                }

                if (var9 < 10 && RANDOM.nextInt(10) >= var9) {
                    return var11;
                }

                BlockPos var13 = BlockPos.containing(var1, var3 - 1.0E-4, var5);
                BlockState var14 = var0.getBlockState(var13);
                FluidState var7;
                if (!shouldSpawnOnSurface(var14, var7 = var0.getFluidState(var13))) {
                    return var11;
                }

                boolean var15 = isFullWater(var14, var7);
                if (!var15 && RANDOM.nextInt(4) != 0) {
                    return var11;
                }

                double var16 = var15 ? -0.10625 : 0.01;
                ParticleUtils.add(var0, VisualityParticles.WATER_CIRCLE, var1, var13.getY() + 1.0 + var16, var5);
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private static boolean shouldSpawnOnSurface(BlockState var0, FluidState var1) {
        return isFullWater(var0, var1) || !var0.isAir() && var1.isEmpty();
    }

    private static boolean isFullWater(BlockState var0, FluidState var1) {
        return var0.is(Blocks.WATER) && var1.getAmount() == 8;
    }

    private static boolean insideConfiguredRadius(AbstractClientPlayer var0, double var1, double var3, int var5) {
        double var6 = var5 * 0.5;
        return Math.abs(var1 - var0.getX()) <= var6 && Math.abs(var3 - var0.getZ()) <= var6;
    }

    private static boolean shown(ClientLevel var0, AbstractClientPlayer var1) {
        Minecraft var2 = Minecraft.getInstance();
        if (!CONFIG.waterCircles.enabled) {
            return false;
        } else {
            Config.get();
            if (!Config.particleEffectEnabled("rain_water_circle")) {
                return false;
            } else if (var2.isPaused()) {
                return false;
            } else if (var2.options.particles().get() == ParticleStatus.MINIMAL) {
                return false;
            } else {
                return !var1.isUnderWater() && Level.OVERWORLD.equals(var0.dimension()) ? var0.isRaining() : false;
            }
        }
    }
}
