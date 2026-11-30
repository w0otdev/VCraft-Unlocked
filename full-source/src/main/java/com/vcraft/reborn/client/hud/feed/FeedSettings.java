package com.vcraft.reborn.client.hud.feed;

public final class FeedSettings {
    public static FeedSettings.Combine combine = FeedSettings.Combine.EXCLUDE_NAMED;
    public static boolean includeItems = true;
    public static boolean includeExperience = true;
    public static boolean includeArrows = true;
    public static boolean ignoreRarity = false;
    public static int displayTicks = 110;
    public static int slideTicks = 10;
    public static int itemMergeTicks = 138;
    public static int experienceMergeTicks = 120;
    public static float maxHeightFraction = 0.5F;
    public static boolean accentStripe = true;

    private FeedSettings() {
    }

    public enum Combine {
        EXCLUDE_NAMED,
        ALWAYS,
        NEVER;
    }
}
