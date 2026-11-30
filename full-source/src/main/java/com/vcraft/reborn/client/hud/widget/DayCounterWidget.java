package com.vcraft.reborn.client.hud.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;

@Environment(EnvType.CLIENT)
public final class DayCounterWidget extends TextPillWidget {
    public DayCounterWidget() {
        super("day_counter", "Day Counter");
        this.fallbackLayout(0.01F, 0.25F, true, false);
    }

    @Override
    protected String text() {
        ClientLevel var1 = mc().level;
        return var1 == null ? "Day: 1" : "Day: " + Math.max(1L, var1.getOverworldClockTime() / 24000L + 1L);
    }
}
