package com.vcraft.reborn.client.gui.scroll;

import com.vcraft.reborn.client.gui.living.LivingGui;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

@Environment(EnvType.CLIENT)
public final class SmoothScrolling {
    private static boolean initialized;

    private SmoothScrolling() {
    }

    public static void initialize() {
        if (!initialized) {
            initialized = true;
            LivingGui.useCreativeSlotView(CreativeGlide.SLOT_VIEW);
            ClientPlayConnectionEvents.JOIN.register((var0, var1, var2) -> ChatGlide.reset());
        }
    }
}
