package com.vcraft.reborn.client.tweak;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.Screen;

public final class StuckLoadingScreenFix {
    private static int stuckTicks;
    private static boolean registered;

    private StuckLoadingScreenFix() {
    }

    public static void initialize() {
        if (!registered) {
            registered = true;
            ClientTickEvents.END_CLIENT_TICK.register(StuckLoadingScreenFix::tick);
        }
    }

    private static void tick(Minecraft var0) {
        Screen var2 = var0.gui.screen();
        boolean var1 = (var2 instanceof LevelLoadingScreen || var2 instanceof ConnectScreen)
            && var0.level != null
            && var0.getConnection() != null
            && var0.player != null
            && var0.player.tickCount >= 40;
        if (!var1) {
            stuckTicks = 0;
        } else {
            if (++stuckTicks >= 40) {
                stuckTicks = 0;
                var0.gui.setScreen(null);
            }
        }
    }
}
