package com.vcraft.reborn.client.hud.util;

import com.vcraft.reborn.mixin.client.hud.PlayerTabOverlayAccessor;
import java.text.Normalizer;
import java.text.Normalizer.Form;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

@Environment(EnvType.CLIENT)
public final class BedWarsHudUtil {
    private static final Pattern FORMATTING = Pattern.compile("(?i)§[0-9a-fk-or]");
    private static final Pattern TIMER = Pattern.compile("\\d{1,2}:\\d{2}");
    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{Mn}+");
    private static ClientLevel snapshotLevel;
    private static long snapshotTime = Long.MIN_VALUE;
    private static List<BedWarsHudUtil.SidebarLine> snapshot = List.of();

    private BedWarsHudUtil() {
    }

    public static void reset() {
        snapshotLevel = null;
        snapshotTime = Long.MIN_VALUE;
        snapshot = List.of();
    }

    public static List<BedWarsHudUtil.SidebarLine> sidebar(Minecraft var0) {
        ClientLevel var1 = var0.level;
        if (var1 == null) {
            snapshotLevel = null;
            snapshotTime = Long.MIN_VALUE;
            snapshot = List.of();
            return snapshot;
        }

        long var2 = var1.getGameTime();
        if (var1 == snapshotLevel && var2 == snapshotTime) {
            return snapshot;
        }

        snapshotLevel = var1;
        snapshotTime = var2;
        snapshot = buildSidebar(var1.getScoreboard());
        return snapshot;
    }

    private static List<BedWarsHudUtil.SidebarLine> buildSidebar(Scoreboard var0) {
        Objective var1 = var0.getDisplayObjective(DisplaySlot.SIDEBAR);
        if (var1 == null) {
            return List.of();
        }

        ArrayList var2 = new ArrayList();

        for (PlayerScoreEntry var4 : var0.listPlayerScores(var1)) {
            if (!var4.isHidden()) {
                Component var7 = var4.display();
                String var6;
                if (var7 != null) {
                    var6 = var7.getString();
                } else {
                    String var5 = var4.owner();
                    if (var5.startsWith("#")) {
                        continue;
                    }

                    PlayerTeam var8 = var0.getPlayersTeam(var5);
                    var6 = PlayerTeam.formatNameForTeam(var8, Component.literal(var5)).getString();
                }

                String var9;
                if (!var6.isEmpty() && !(var9 = clean(var6)).isEmpty()) {
                    var2.add(new BedWarsHudUtil.SidebarLine(var6, var9, normalized(var9)));
                }
            }
        }

        return List.copyOf(var2);
    }

    public static String tabListText(Minecraft var0) {
        if (var0.gui != null && var0.gui.hud != null) {
            PlayerTabOverlayAccessor var1 = (PlayerTabOverlayAccessor)var0.gui.hud.getTabList();
            Component var2 = var1.vcraft$getHeader();
            Component var3 = var1.vcraft$getFooter();
            String var4 = var2 == null ? "" : var2.getString();
            String var5 = var3 == null ? "" : var3.getString();
            return var4 + " " + var5;
        } else {
            return "";
        }
    }

    public static String clean(String var0) {
        if (var0 != null && !var0.isEmpty()) {
            String var1 = FORMATTING.matcher(var0).replaceAll("");
            StringBuilder var2 = new StringBuilder(var1.length());
            boolean var3 = false;

            for (int var4 = 0; var4 < var1.length(); var4++) {
                char var5 = var1.charAt(var4);
                if (!Character.isWhitespace(var5) && var5 > 31 && !Character.isSpaceChar(var5)) {
                    if (var3 && var2.length() > 0) {
                        var2.append(' ');
                    }

                    var3 = false;
                    var2.append(var5);
                } else {
                    var3 = true;
                }
            }

            return var2.toString();
        } else {
            return "";
        }
    }

    public static String normalized(String var0) {
        String var1 = clean(var0).toLowerCase(Locale.ROOT);
        String var2 = Normalizer.normalize(var1, Form.NFD);
        return COMBINING_MARKS.matcher(var2).replaceAll("").replace('đ', 'd');
    }

    public static int parseFirstIntAfterColon(String var0) {
        if (var0 == null) {
            return -1;
        }

        int var1 = var0.indexOf(58);
        return var1 < 0 ? -1 : parseFirstInt(var0, var1 + 1, var0.length());
    }

    public static int parseFirstInt(String var0, int var1, int var2) {
        int var4 = Math.min(var2, var0.length());
        int var3 = Math.max(0, var1);

        while (var3 < var4 && !Character.isDigit(var0.charAt(var3))) {
            var3++;
        }

        if (var3 >= var4) {
            return -1;
        }

        long var5 = 0L;

        while (var3 < var4 && Character.isDigit(var0.charAt(var3))) {
            if ((var5 = var5 * 10L + (var0.charAt(var3) - '0')) > 2147483647L) {
                return Integer.MAX_VALUE;
            }

            var3++;
        }

        return (int)var5;
    }

    public static int parseTabValue(String var0, String var1) {
        int var2 = var0.indexOf(var1);
        if (var2 < 0) {
            return -1;
        }

        int var3 = var0.indexOf(58, var2 + var1.length());
        return var3 < 0 ? -1 : parseFirstInt(var0, var3 + 1, var3 + 1 + 12);
    }

    public static String findTimer(String var0) {
        if (var0 == null) {
            return null;
        }

        Matcher var1 = TIMER.matcher(var0);
        return var1.find() ? var1.group() : null;
    }

    public record SidebarLine(String raw, String clean, String normalized) {
    }
}
