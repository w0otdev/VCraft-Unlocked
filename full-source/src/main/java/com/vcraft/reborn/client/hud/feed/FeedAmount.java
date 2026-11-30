package com.vcraft.reborn.client.hud.feed;

public enum FeedAmount {
    OFF,
    SPRITE,
    TEXT,
    BOTH;

    public boolean showsText() {
        return this == TEXT || this == BOTH;
    }

    public boolean showsSprite() {
        return this == SPRITE || this == BOTH;
    }

    public FeedAmount next() {
        return switch (this) {
            case OFF -> TEXT;
            case SPRITE -> OFF;
            case TEXT -> BOTH;
            case BOTH -> SPRITE;
        };
    }

    public String label() {
        return switch (this) {
            case OFF -> "Off";
            case SPRITE -> "Sprite";
            case TEXT -> "Text";
            case BOTH -> "Both";
        };
    }

    public static FeedAmount parse(Object var0) {
        if (var0 instanceof FeedAmount) {
            return (FeedAmount)var0;
        }

        if (var0 == null) {
            return TEXT;
        }

        String var1;
        if (var0 instanceof Enum var2) {
            var1 = var2.name();
        } else {
            var1 = var0.toString();
        }

        for (FeedAmount var5 : values()) {
            if (var5.name().equalsIgnoreCase(var1)) {
                return var5;
            }
        }

        return TEXT;
    }
}
