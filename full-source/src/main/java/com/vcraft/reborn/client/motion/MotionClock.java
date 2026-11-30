package com.vcraft.reborn.client.motion;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;

@Environment(EnvType.CLIENT)
public final class MotionClock {
    private MotionClock() {
    }

    public static long now() {
        return Util.getMillis();
    }
}
