package com.vcraft.reborn.client.gui.scroll;

import com.vcraft.reborn.client.performance.Config;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;

@Environment(EnvType.CLIENT)
public final class ScrollSettings {
    public static volatile boolean enabled = true;
    public static volatile float smoothness = 0.5F;
    public static volatile float wheelPx = 30.0F;
    public static volatile boolean hotbarWrap = true;
    public static volatile boolean hotbarCentred = false;
    public static volatile boolean creativePackCompat = false;
    public static final float HOTBAR_SMOOTHNESS = 0.2F;
    public static final float TEXT_WHEEL_PX = 100.0F;
    public static final float CARET_MARGIN = 0.1F;
    public static final boolean CARET_FOLLOW = true;
    private static Boolean refurbishedLoaded;

    private ScrollSettings() {
    }

    public static boolean active() {
        return enabled;
    }

    public static float smoothness() {
        return Math.max(0.0F, Math.min(0.95F, smoothness));
    }

    public static boolean listsActive() {
        if (!enabled) {
            return false;
        }

        if (refurbishedLoaded == null) {
            refurbishedLoaded = FabricLoader.getInstance().isModLoaded("smoothscrollingrefurbished");
        }

        return !refurbishedLoaded;
    }

    public static boolean hotbarActive() {
        return enabled && Config.hotbarSelectorAnimationEnabled();
    }
}
