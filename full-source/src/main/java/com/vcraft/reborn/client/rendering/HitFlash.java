package com.vcraft.reborn.client.rendering;

import com.vcraft.reborn.client.motion.MotionClock;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.rendering.access.HitFlashAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.LivingEntity;

@Environment(EnvType.CLIENT)
public final class HitFlash {
    public static final long DURATION_MS = 430L;
    private static final float FADE_IN_MS = 30.0F;

    private HitFlash() {
    }

    public static void trigger(LivingEntity var0) {
        HitFlashAccess var1 = (HitFlashAccess)var0;
        var1.vcraft$setHitFlashStart(MotionClock.now());
        var1.vcraft$setHitFlashSuppressing(true);
    }

    public static float progress(LivingEntity var0) {
        if (!Config.hitColorAnimationEnabled()) {
            return -1.0F;
        }

        HitFlashAccess var1 = (HitFlashAccess)var0;
        long var2 = var1.vcraft$hitFlashStart();
        if (var2 >= 0L) {
            long var4 = MotionClock.now() - var2;
            if (var4 < 430L) {
                return Math.max(0.0F, (float)var4 / 430.0F);
            }

            var1.vcraft$setHitFlashStart(-1L);
        }

        if (!var1.vcraft$hitFlashSuppressing() || var0.hurtTime <= 0 && var0.deathTime <= 0) {
            var1.vcraft$setHitFlashSuppressing(false);
            return -1.0F;
        } else {
            return 1.0F;
        }
    }

    public static float opacity(float var0) {
        float var1 = var0 * 430.0F;
        if (var1 <= 0.0F) {
            return 0.0F;
        }

        if (var1 < 30.0F) {
            return var1 / 30.0F;
        }

        float var2 = Math.min(1.0F, (var1 - 30.0F) / 400.0F);
        return (1.0F - var2) * (1.0F - var2);
    }
}
