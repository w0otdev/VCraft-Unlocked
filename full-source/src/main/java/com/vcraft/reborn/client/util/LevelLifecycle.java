package com.vcraft.reborn.client.util;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

@Environment(EnvType.CLIENT)
public final class LevelLifecycle {
    private static final List<Runnable> RESETS = new ArrayList<>();
    private static ClientLevel current;

    private LevelLifecycle() {
    }

    public static void onLevelChanged(Runnable var0) {
        RESETS.add(var0);
    }

    public static void initialize() {
        ClientTickEvents.START_CLIENT_TICK.register(var0 -> levelIs(var0.level));
        ClientPlayConnectionEvents.DISCONNECT.register((var0, var1) -> {
            if (var1.isSameThread()) {
                levelIs(null);
            } else {
                var1.execute(() -> levelIs(null));
            }
        });
    }

    public static boolean isShown(ClientLevel var0) {
        return var0 != null && var0 == Minecraft.getInstance().level;
    }

    public static void levelIs(ClientLevel var0) {
        if (var0 != current) {
            current = var0;

            for (Runnable var2 : RESETS) {
                var2.run();
            }
        }
    }
}
