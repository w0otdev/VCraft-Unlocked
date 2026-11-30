package com.vcraft.reborn.client.hud.util;

import com.vcraft.reborn.client.motion.MotionClock;
import java.util.ArrayDeque;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public final class CpsTracker {
    private static final long WINDOW_MS = 1000L;
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();
    private static long lastLeftMs = -1L;
    private static long lastRightMs = -1L;

    private CpsTracker() {
    }

    public static synchronized void recordMousePress(int var0) {
        Minecraft var1 = Minecraft.getInstance();
        if (var1.player != null && var1.level != null && var1.gui.screen() == null && var1.gui.overlay() == null) {
            long var2 = MotionClock.now();
            if (var0 == 1 || var0 == 0) {
                prune(LEFT, var2);
                LEFT.addLast(var2);
                lastLeftMs = var2;
            } else if (var0 == 3) {
                prune(RIGHT, var2);
                RIGHT.addLast(var2);
                lastRightMs = var2;
            }
        }
    }

    public static synchronized int getLeftCps(long var0) {
        return count(LEFT, var0);
    }

    public static synchronized int getRightCps(long var0) {
        return count(RIGHT, var0);
    }

    public static synchronized long getLastLeftClickMs() {
        return lastLeftMs;
    }

    public static synchronized long getLastRightClickMs() {
        return lastRightMs;
    }

    private static int count(ArrayDeque<Long> var0, long var1) {
        prune(var0, var1);
        return var0.size();
    }

    private static void prune(ArrayDeque<Long> var0, long var1) {
        while (!var0.isEmpty()) {
            long var3 = var1 - (Long)var0.peekFirst();
            if (var3 > 1000L || var3 < 0L) {
                var0.pollFirst();
                continue;
            }
            break;
        }
    }
}
