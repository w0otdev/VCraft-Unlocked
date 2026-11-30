package com.vcraft.reborn.client.hud.rings;

public final class RingSettings {
    public static boolean enabled = true;
    public static boolean vanillaHudRings = true;
    public static RingColorMode colorMode = RingColorMode.EFFECT;
    public static int customBeneficial = -2130706433;
    public static int customHarmful = -2130706433;
    public static int customNeutral = -2130706433;
    public static int trackColor = 1409286144;
    public static int maxRemainingTicks = -1;
    public static int minAmbientAgeTicks = 90;
    public static int greenBoost = 60;
    public static boolean blinkWhenExpiring = true;
    public static int blinkThresholdTicks = 200;
    public static int ringSegments = 48;
    public static final RingLayout HUD = RingLayout.hudDefaults();
    public static final RingLayout INVENTORY = RingLayout.inventoryDefaults();

    private RingSettings() {
    }

    public static void setStyle(RingStyle var0) {
        HUD.style = var0;
        INVENTORY.style = var0;
    }

    public static RingStyle style() {
        return HUD.style;
    }
}
