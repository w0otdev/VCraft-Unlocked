package com.vcraft.reborn.client.cosmetic;

import java.util.Locale;

public enum ExplosionStyle {
    CLASSIC,
    NEON,
    ANIME,
    PIXEL,
    VANILLA;

    public String id() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public static ExplosionStyle byId(String var0) {
        if (var0 == null) {
            return CLASSIC;
        }

        for (ExplosionStyle var4 : values()) {
            if (var4.id().equalsIgnoreCase(var0)) {
                return var4;
            }
        }

        return CLASSIC;
    }
}
