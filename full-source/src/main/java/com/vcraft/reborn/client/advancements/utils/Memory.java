package com.vcraft.reborn.client.advancements.utils;

import com.vcraft.reborn.client.advancements.screens.AdvancementReloadedWidget;
import org.jetbrains.annotations.Nullable;

public final class Memory {
    private static AdvancementReloadedWidget currentWidget;
    private static String currentWidgetId;
    private static String currentTabId;
    private static String currentTabViewId;
    private static double currentTabOriginX;
    private static double currentTabOriginY;
    private static double currentTabZoom = 1.0;

    private Memory() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static void setWidget(AdvancementReloadedWidget var0) {
        currentWidget = var0;
        currentWidgetId = var0 == null ? null : var0.getAdvancementId().toString();
    }

    public static AdvancementReloadedWidget getWidget() {
        return currentWidget;
    }

    @Nullable
    public static String getWidgetId() {
        return currentWidgetId;
    }

    public static void setTabView(String var0, double var1, double var3, double var5) {
        currentTabViewId = var0;
        currentTabOriginX = var1;
        currentTabOriginY = var3;
        currentTabZoom = var5;
    }

    public static boolean hasTabView(String var0) {
        return currentTabViewId != null && currentTabViewId.equals(var0);
    }

    public static double getTabOriginX() {
        return currentTabOriginX;
    }

    public static double getTabOriginY() {
        return currentTabOriginY;
    }

    public static double getTabZoom() {
        return currentTabZoom;
    }

    public static void setTabId(@Nullable String var0) {
        currentTabId = var0;
    }

    @Nullable
    public static String getTabId() {
        return currentTabId;
    }

    public static void clearTabId() {
        currentTabId = null;
    }
}
