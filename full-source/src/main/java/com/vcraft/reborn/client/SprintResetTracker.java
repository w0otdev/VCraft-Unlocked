package com.vcraft.reborn.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class SprintResetTracker {
    private static final int SUPPRESS_TICKS = 3;
    private static int suppressTicks;

    private SprintResetTracker() {
    }

    public static void recordSprintAttackReset() {
        suppressTicks = 3;
    }

    public static boolean consumeAutoSprintSuppression() {
        if (suppressTicks > 0) {
            suppressTicks--;
            return true;
        } else {
            return false;
        }
    }
}
