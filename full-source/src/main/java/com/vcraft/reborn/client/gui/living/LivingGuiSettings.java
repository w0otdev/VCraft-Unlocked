package com.vcraft.reborn.client.gui.living;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class LivingGuiSettings {
    public static volatile boolean inventory = true;
    public static volatile boolean hoverZoom = true;
    public static volatile boolean carriedMotion = true;
    public static volatile boolean matchWiggle = true;
    public static volatile boolean resultShake = true;
    public static volatile boolean cursedNames = true;
    public static volatile boolean toastSway = true;

    private LivingGuiSettings() {
    }

    public static void applyFullPreset() {
        inventory = true;
        hoverZoom = true;
        carriedMotion = true;
        matchWiggle = true;
        resultShake = true;
        cursedNames = true;
        toastSway = true;
    }

    public static void applyLowPreset() {
        inventory = true;
        hoverZoom = true;
        carriedMotion = false;
        matchWiggle = false;
        resultShake = true;
        cursedNames = true;
        toastSway = true;
    }

    public static boolean isFullPreset() {
        return inventory && hoverZoom && carriedMotion && matchWiggle && resultShake && cursedNames && toastSway;
    }

    public static boolean isLowPreset() {
        return inventory && hoverZoom && !carriedMotion && !matchWiggle && resultShake && cursedNames && toastSway;
    }

    static boolean zoom() {
        return inventory && hoverZoom;
    }

    static boolean motion() {
        return inventory && carriedMotion;
    }

    static boolean wiggle() {
        return inventory && matchWiggle;
    }

    static boolean shake() {
        return inventory && resultShake;
    }
}
