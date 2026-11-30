package com.vcraft.reborn.client.performance.ui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class Ui {
    public static final int ACCENT = -13719297;
    public static final int BACKGROUND = 1711276032;
    public static final int PANEL = -434496998;
    public static final int PANEL_EDGE = 1715629446;
    public static final int HEADER = -266523852;
    public static final int CARD = -435350245;
    public static final int CARD_ACTIVE_EDGE = -1724995329;
    public static final int BUTTON = -14931404;
    public static final int BUTTON_HOVER = -13719297;
    public static final int BUTTON_DISABLED = -15132391;
    public static final int BUTTON_EDGE = -12423802;
    public static final int TEXT = -1;
    public static final int MUTED = -5592406;
    public static final int GOOD = -8532225;
    public static final int WARN = -11930;
    public static final int CUSTOM = -11141240;
    public static final int SLIDER_TRACK = 1143908607;
    public static final int SLIDER_FILL = -13719297;
    public static final int SLIDER_HANDLE = -1;
    private static final String ELLIPSIS = "...";

    private Ui() {
    }

    public static void joinedPanel(GuiGraphicsExtractor var0, ScreenLayout var1) {
        int var2 = var1.contentX();
        int var3 = var2 + var1.contentWidth();
        byte var4 = 28;
        int var5 = var1.panelBottom();
        var0.fill(var2, var4, var3, var5, -434496998);
        var0.fill(var2 + 1, var4 + 1, var3 - 1, var4 + 34, -266523852);
        var0.outline(var2, var4, var3 - var2, var5 - var4, 1715629446);
        int var6 = var2 + var1.sidebarWidth();
        var0.fill(var6, var4 + 1, var6 + 1, var5 - 1, 1715629446);
    }

    public static void card(GuiGraphicsExtractor var0, int var1, int var2, int var3, int var4, boolean var5) {
        var0.fill(var1, var2, var1 + var3, var2 + var4, -435350245);
        if (var5) {
            var0.fill(var1, var2, var1 + 2, var2 + var4, -1724995329);
        }
    }

    public static String fitText(Font var0, String var1, int var2) {
        if (var1 != null && var2 > 0) {
            if (var0.width(var1) <= var2) {
                return var1;
            }

            int var4 = var2 - var0.width("...");
            if (var4 < 0) {
                return "";
            }

            int var3 = var1.length();

            while (var3 > 0 && var0.width(var1.substring(0, var3)) > var4) {
                var3--;
            }

            return var1.substring(0, var3) + "...";
        } else {
            return "";
        }
    }

    public static String truncate(Font var0, String var1, int var2) {
        if (var1 != null && !var1.isEmpty() && var0.width(var1) > var2) {
            int var3 = var0.width("...");
            if (var2 <= var3) {
                return "...";
            }

            int var4 = var2 - var3;
            StringBuilder var5 = new StringBuilder();

            for (int var6 = 0; var6 < var1.length(); var6++) {
                char var7 = var1.charAt(var6);
                if (var0.width(var5.toString() + var7) > var4) {
                    break;
                }

                var5.append(var7);
            }

            return var5.append("...").toString();
        } else {
            return var1;
        }
    }
}
