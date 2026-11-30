package com.vcraft.reborn.client.advancements.config;

import java.util.List;

public final class Configuration {
    public static boolean displaySidebar = true;
    public static boolean displayDescription = true;
    public static boolean criteriasAlphabeticOrder = true;
    public static Configuration.AdvancementOrder advancementsOrder = Configuration.AdvancementOrder.ALPHABETIC;
    public static Configuration.TabOrder tabsOrder = Configuration.TabOrder.ALPHABETIC;
    public static Configuration.TranslationMode criteriasTranslationMode = Configuration.TranslationMode.ONLY_COMPATIBLE;
    public static int headerHeight = 48;
    public static int footerHeight = 48;
    public static int criteriasWidth = 142;
    public static int aboveWidgetLimit = 14;
    public static int belowWidgetLimit = 14;
    public static List<String> customTabsOrder = List.of();
    public static List<String> customAdvancementsOrder = List.of();

    private Configuration() {
        throw new UnsupportedOperationException("Utility class");
    }

    public enum AdvancementOrder {
        NONE,
        ALPHABETIC,
        CONFIGURED_ORDER;
    }

    public enum TabOrder {
        NONE,
        ALPHABETIC,
        CONFIGURED_ORDER;
    }

    public enum TranslationMode {
        NONE,
        ONLY_COMPATIBLE,
        TRY_TO_TRANSLATE;
    }
}
