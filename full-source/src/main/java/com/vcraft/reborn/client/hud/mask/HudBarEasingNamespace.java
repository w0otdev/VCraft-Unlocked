package com.vcraft.reborn.client.hud.mask;

import com.vcraft.reborn.client.motion.MotionClock;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public final class HudBarEasingNamespace {
    public static final String EXPERIENCE_BAR_PROGRESS = "experience_bar_progress";
    public static final String JUMP_BAR_PROGRESS = "jump_bar_progress";
    public static final String CROSSHAIR_ATTACK_INDICATOR_PROGRESS = "crosshair_attack_indicator_progress";
    public static final String HUNGER_BAR_PROGRESS = "hunger_bar_progress";
    public static final String BOSS_BAR = "boss_bar";
    private static final long STALE_MS = 750L;
    private static final float TARGET_EPSILON = 1.0E-4F;
    private static final Map<String, HudBarEasingNamespace.Tween> TWEENS = new HashMap<>();

    private HudBarEasingNamespace() {
    }

    public static float ease(String var0, float var1, long var2) {
        return step(var0, var1, var2, false);
    }

    public static float easeInCubic(String var0, float var1, long var2) {
        return step(var0, var1, var2, true);
    }

    private static float step(String var0, float var1, long var2, boolean var4) {
        float var5 = Mth.clamp(var1, 0.0F, 1.0F);
        long var6 = MotionClock.now();
        HudBarEasingNamespace.Tween var8 = TWEENS.get(var0);
        if (var8 != null && var6 - var8.lastAccessMs <= 750L) {
            float var9 = var8.value(var6, var2, var4);
            if (Math.abs(var5 - var8.target) > 1.0E-4F) {
                var8.start = var9;
                var8.target = var5;
                var8.startMs = var6;
                var9 = var8.start;
            }

            var8.lastAccessMs = var6;
            return var9;
        } else {
            var8 = new HudBarEasingNamespace.Tween();
            var8.start = var5;
            var8.target = var5;
            var8.startMs = var6;
            var8.lastAccessMs = var6;
            TWEENS.put(var0, var8);
            return var5;
        }
    }

    private static final class Tween {
        float start;
        float target;
        long startMs;
        long lastAccessMs;

        float value(long var1, long var3, boolean var5) {
            if (var3 <= 0L) {
                return this.target;
            }

            float var6 = Mth.clamp((float)(var1 - this.startMs) / (float)var3, 0.0F, 1.0F);
            float var7 = var5 ? var6 * var6 * var6 : 1.0F - (1.0F - var6) * (1.0F - var6) * (1.0F - var6);
            return Mth.lerp(var7, this.start, this.target);
        }
    }
}
