package com.vcraft.reborn.client.cosmetic;

import java.util.Locale;
import net.minecraft.util.Mth;

public enum BlockHighlight {
    VANILLA(0),
    AQUA(3993800),
    PINK(16740039),
    GOLD(16763200),
    WHITE(16777215),
    RAINBOW(0);

    private static final float RAINBOW_SECONDS = 6.0F;
    private final int rgb;

    BlockHighlight(int nullxx) {
        this.rgb = nullxx;
    }

    public String id() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public String displayName() {
        String var1 = this.id();
        return Character.toUpperCase(var1.charAt(0)) + var1.substring(1);
    }

    public boolean replacesVanilla() {
        return this != VANILLA;
    }

    public int lineColor(long var1) {
        return 0xFF000000 | this.rgb(var1);
    }

    private int rgb(long var1) {
        if (this != RAINBOW) {
            return this.rgb;
        }

        float var3 = (float)(var1 % 6000L) / 6000.0F;
        return Mth.hsvToRgb(var3, 0.65F, 1.0F) & 16777215;
    }

    public static BlockHighlight byId(String var0) {
        if (var0 == null) {
            return null;
        }

        for (BlockHighlight var4 : values()) {
            if (var4.id().equalsIgnoreCase(var0)) {
                return var4;
            }
        }

        return null;
    }
}
