package com.vcraft.reborn.client.hud.widget;

import java.lang.management.ManagementFactory;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class UptimeWidget extends TextPillWidget {
    private static final long HOUR_MS = 3600000L;

    public UptimeWidget() {
        super("uptime", "Uptime");
        this.fallbackLayout(0.5F, 0.5F, false, false);
    }

    private static long uptimeMs() {
        return ManagementFactory.getRuntimeMXBean().getUptime();
    }

    static String format(long var0) {
        long var2 = var0 / 1000L;
        long var4 = var2 / 86400L;
        long var6 = var2 / 3600L % 24L;
        long var8 = var2 / 60L % 60L;
        long var10 = var2 % 60L;
        return var4 > 0L
            ? String.format(Locale.ROOT, "%d:%02d:%02d:%02d", var4, var6, var8, var10)
            : String.format(Locale.ROOT, "%02d:%02d:%02d", var6, var8, var10);
    }

    @Override
    protected String text() {
        return format(uptimeMs());
    }

    @Override
    protected int textColor() {
        long var1 = uptimeMs();
        if (var1 < 3600000L) {
            return -11141291;
        } else if (var1 < 7200000L) {
            return -171;
        } else if (var1 < 10800000L) {
            return -22016;
        } else {
            return var1 < 14400000L ? -43691 : -5636096;
        }
    }
}
