package com.vcraft.reborn.client.performance.config;

public enum Category {
    QUICK("Overview", "Quickly switch between a lightweight setup for performance and a full-effects setup."),
    HUD("HUD", "Adjust HUD widgets and movable display elements."),
    OVERLAY("Overlay", "Adjust text, tooltips and effects drawn directly on the screen."),
    ANIMATIONS("Animations", "Adjust animations and motion for blocks, items and projectiles."),
    PARTICLES("Particles", "Adjust physics, particle counts and world effects."),
    SETTINGS("Settings", "Change the settings panel key and general interface options.");

    private final String title;
    private final String description;

    Category(String nullxx, String nullxxx) {
        this.title = nullxx;
        this.description = nullxxx;
    }

    public String title() {
        return this.title;
    }

    public String description() {
        return this.description;
    }

    public static Category byName(String var0) {
        if (var0 != null) {
            for (Category var4 : values()) {
                if (var4.name().equals(var0)) {
                    return var4;
                }
            }
        }

        return QUICK;
    }
}
