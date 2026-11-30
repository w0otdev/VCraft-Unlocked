package com.vcraft.reborn.client.interact;

import com.vcraft.reborn.client.performance.Config;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class Fx {
    public static final Random RANDOM = new Random();

    private Fx() {
    }

    public static float amount(String var0, double var1, double var3, double var5) {
        if (!Config.particleEffectEnabled(var0)) {
            return 0.0F;
        }

        Minecraft var9 = Minecraft.getInstance();
        if (var9.level == null) {
            return 0.0F;
        }

        float var10 = particleSetting();
        Config var11 = Config.get();
        if (var11.reduceParticleCaps) {
            var10 *= var11.lowParticleMultiplier;
        }

        Vec3 var12 = var9.gameRenderer.mainCamera().position();
        double var13 = var12.distanceToSqr(var1, var3, var5);
        if (var13 > 2304.0) {
            return 0.0F;
        }

        if (var13 > 1024.0) {
            var10 *= 0.3F;
        } else if (var13 > 256.0) {
            var10 *= 0.6F;
        }

        int var15 = FxField.size();
        if (var15 > 3072) {
            var10 *= 0.4F;
        }

        return var10;
    }

    public static float particleSetting() {
        return switch ((ParticleStatus)Minecraft.getInstance().options.particles().get()) {
            case ALL -> 1.0F;
            case DECREASED -> 0.5F;
            case MINIMAL -> 0.15F;
            default -> 1.0F;
        };
    }

    public static int count(float var0, float var1) {
        float var2 = var0 * var1;
        int var3 = (int)var2;
        return var3 + (RANDOM.nextFloat() < var2 - var3 ? 1 : 0);
    }

    public static float range(float var0, float var1) {
        return var0 + RANDOM.nextFloat() * (var1 - var0);
    }

    public static float signed(float var0) {
        return (RANDOM.nextFloat() * 2.0F - 1.0F) * var0;
    }

    public static int tint(int var0, int var1) {
        if (var1 == -1) {
            return var0;
        }

        int var2 = (var0 >> 16 & 0xFF) * (var1 >> 16 & 0xFF) / 255;
        int var3 = (var0 >> 8 & 0xFF) * (var1 >> 8 & 0xFF) / 255;
        int var4 = (var0 & 0xFF) * (var1 & 0xFF) / 255;
        return var0 & 0xFF000000 | var2 << 16 | var3 << 8 | var4;
    }

    public static int shade(int var0, float var1) {
        int var2 = Math.min(255, (int)((var0 >> 16 & 0xFF) * var1));
        int var3 = Math.min(255, (int)((var0 >> 8 & 0xFF) * var1));
        int var4 = Math.min(255, (int)((var0 & 0xFF) * var1));
        return var0 & 0xFF000000 | var2 << 16 | var3 << 8 | var4;
    }
}
