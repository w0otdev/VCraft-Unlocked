package com.vcraft.reborn.client.particles;

import net.minecraft.client.Minecraft;

public final class FxClock {
    private static int ticks;

    private FxClock() {
    }

    static void advance() {
        ticks++;
    }

    public static int ticks() {
        return ticks;
    }

    public static float partialTick() {
        return Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
    }

    public static float now() {
        return ticks + partialTick();
    }
}
