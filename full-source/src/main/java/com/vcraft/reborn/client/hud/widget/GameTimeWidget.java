package com.vcraft.reborn.client.hud.widget;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;

@Environment(EnvType.CLIENT)
public final class GameTimeWidget extends TextPillWidget {
    private String cached = "Time: 06:00";

    public GameTimeWidget() {
        super("game_time", "Game Time");
        this.fallbackLayout(0.01F, 0.4F, true, false);
    }

    @Override
    public void tick() {
        ClientLevel var1 = mc().level;
        this.cached = var1 == null ? "Time: 06:00" : format(var1.getOverworldClockTime());
    }

    static String format(long var0) {
        long var2 = Math.floorMod(var0, 24000L);
        long var4 = (var2 + 6000L) % 24000L;
        long var6 = var4 / 1000L;
        long var8 = var4 % 1000L * 60L / 1000L;
        return String.format(Locale.ROOT, "Time: %02d:%02d", var6, var8);
    }

    @Override
    protected String text() {
        return this.cached;
    }
}
