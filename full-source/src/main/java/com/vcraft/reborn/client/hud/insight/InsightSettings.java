package com.vcraft.reborn.client.hud.insight;

import com.vcraft.reborn.client.performance.Config;
import java.util.HashSet;
import java.util.Set;

public final class InsightSettings {
    public static int maxLines = 6;
    public static int wrapChars = 32;
    public static boolean respectHideFlags = true;
    public static boolean avoidHeartRows = true;
    public static boolean moreLine = true;
    public static boolean nameLine = true;
    public static int nameGap = 2;
    public static float liftPerExtraLine = 0.333F;
    public static int fadeBaseTicks = 40;
    public static int fadePerExtraLineTicks = 4;
    public static InsightSettings.Background background = InsightSettings.Background.CARD;
    public static boolean signText = true;
    public static boolean hangingEntity = true;
    public static boolean discFragment = true;
    public static boolean buriedItem = true;
    public static boolean commandBlock = true;
    public static boolean spawnerEntity = true;
    public static boolean fishPattern = true;
    public static boolean instrument = true;
    public static boolean mapId = false;
    public static boolean bees = true;
    public static boolean containerLoot = true;
    public static boolean containerItems = true;
    public static boolean mergeContainerItems = true;
    public static boolean containerGrid = true;
    public static int containerGridColumns = 9;
    public static int containerGridRows = 2;
    public static boolean book = true;
    public static boolean crossbowProjectiles = true;
    public static boolean fireworks = true;
    public static boolean fireworkStar = true;
    public static boolean potions = true;
    public static boolean stewEffects = true;
    public static boolean food = true;
    public static boolean saturation = true;
    public static boolean jukeboxSong = true;
    public static boolean enchantments = true;
    public static boolean compactEnchantments = true;
    public static boolean lore = true;
    public static boolean unbreakable = true;
    public static boolean ominousAmplifier = true;
    public static boolean blockState = true;
    public static boolean durability = true;
    public static boolean cooldown = true;
    public static int maxCommandLines = 2;
    public static int maxLoreLines = 3;
    public static final Set<String> enchantmentFilter = new HashSet<>();
    public static boolean enchantmentShowOnly = false;

    private InsightSettings() {
    }

    public static boolean enabled() {
        return Config.heldItemInfoEnabled();
    }

    public static int wrapWidth() {
        return wrapChars * 6;
    }

    public enum Background {
        VANILLA,
        ALWAYS,
        NEVER,
        CARD;
    }
}
