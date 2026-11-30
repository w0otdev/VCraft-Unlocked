package com.vcraft.reborn.client.hud.widget;

import com.vcraft.reborn.client.hud.manager.HudWidget;
import com.vcraft.reborn.client.hud.util.BedWarsHudUtil;
import com.vcraft.reborn.client.hud.util.HudDraw;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public final class TeamBedStatusHud extends HudWidget {
    private static final int ICON = 8;
    private static final int GAP = 2;
    private static final int SLOT = 10;
    private static final int TEAM_GAP = 4;
    private static final Identifier TICK = HudDraw.texture("hud/bedwars/tick.png");
    private static final Identifier CROSS = HudDraw.texture("hud/bedwars/x.png");
    private static final Identifier CHAMPION = HudDraw.texture("hud/bedwars/champion.png");
    private static final String ELIMINATED_GLYPHS = "✗✘✕✖❌×";
    private static final String ALIVE_GLYPHS = "✓✔√";
    private final Map<TeamBedStatusHud.Team, TeamBedStatusHud.Status> statuses = new EnumMap<>(TeamBedStatusHud.Team.class);
    private List<TeamBedStatusHud.Status> shown = List.of();
    private boolean champion;

    public TeamBedStatusHud() {
        super("team_bed_status", "Team Bed Status");
        this.fallbackLayout(0.5F, 0.05F, null, false);
    }

    @Override
    public void tick() {
        boolean var1 = false;

        for (BedWarsHudUtil.SidebarLine var3 : BedWarsHudUtil.sidebar(mc())) {
            List var4 = tokensBeforeColon(var3.normalized());

            for (TeamBedStatusHud.Team var8 : TeamBedStatusHud.Team.values()) {
                TeamBedStatusHud.Status var9;
                if (!var4.stream().noneMatch(var8::matchesToken) && (var9 = parseStatus(var8, var3)) != null) {
                    this.statuses.put(var8, var9);
                    var1 = true;
                }
            }
        }

        if (!var1) {
            this.statuses.clear();
        }

        this.rebuild();
    }

    private void rebuild() {
        ArrayList var1 = new ArrayList<>(this.statuses.values());
        var1.sort(Comparator.comparing(var0 -> var0.team().aliases[0]));
        long var2 = var1.stream().filter(TeamBedStatusHud.Status::eliminated).count();
        List var4 = var1.stream().filter(var0 -> !var0.eliminated()).toList();
        this.champion = var2 >= 1L && var4.size() == 1;
        this.shown = this.champion ? var4 : var1;
    }

    static List<String> tokensBeforeColon(String var0) {
        int var1 = var0.indexOf(58);
        String var2 = var1 >= 0 ? var0.substring(0, var1) : var0;
        ArrayList var3 = new ArrayList();
        int var4 = -1;

        for (int var5 = 0; var5 <= var2.length(); var5++) {
            boolean var6 = var5 < var2.length() && var2.charAt(var5) >= 'a' && var2.charAt(var5) <= 'z';
            if (var6 && var4 < 0) {
                var4 = var5;
            } else if (!var6 && var4 >= 0) {
                var3.add(var2.substring(var4, var5));
                var4 = -1;
            }
        }

        return var3;
    }

    private static TeamBedStatusHud.Status parseStatus(TeamBedStatusHud.Team var0, BedWarsHudUtil.SidebarLine var1) {
        String var3 = var1.raw();

        for (int var2 = 0; var2 < var3.length(); var2++) {
            if ("✗✘✕✖❌×".indexOf(var3.charAt(var2)) >= 0) {
                return new TeamBedStatusHud.Status(var0, false, true, 0);
            }
        }

        for (int var5 = 0; var5 < var3.length(); var5++) {
            if ("✓✔√".indexOf(var3.charAt(var5)) >= 0) {
                return new TeamBedStatusHud.Status(var0, true, false, 0);
            }
        }

        int var4 = BedWarsHudUtil.parseFirstIntAfterColon(var1.normalized());
        if (var4 < 0) {
            return null;
        } else {
            return var4 == 0 ? new TeamBedStatusHud.Status(var0, false, true, 0) : new TeamBedStatusHud.Status(var0, false, false, var4);
        }
    }

    private static int width(int var0) {
        return var0 * 20 + 4 * Math.max(0, var0 - 1) + 8;
    }

    @Override
    public int getWidth() {
        return width(this.shown.isEmpty() ? 3 : this.shown.size());
    }

    @Override
    public int getHeight() {
        return 13;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        if (!this.shown.isEmpty()) {
            this.draw(var1, this.shown, this.champion);
        }
    }

    @Override
    public void extractEditorRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        if (!this.shown.isEmpty()) {
            this.draw(var1, this.shown, this.champion);
        } else {
            this.draw(
                var1,
                List.of(
                    new TeamBedStatusHud.Status(TeamBedStatusHud.Team.RED, true, false, 0),
                    new TeamBedStatusHud.Status(TeamBedStatusHud.Team.BLUE, false, false, 2),
                    new TeamBedStatusHud.Status(TeamBedStatusHud.Team.GREEN, false, true, 0)
                ),
                false
            );
        }
    }

    private void draw(GuiGraphicsExtractor var1, List<TeamBedStatusHud.Status> var2, boolean var3) {
        Font var4 = mc().font;
        HudDraw.background(var1, this.config(), 0, 0, width(var2.size()), 12);
        byte var5 = 4;
        byte var6 = 2;

        for (TeamBedStatusHud.Status var8 : var2) {
            HudDraw.icon(var1, var8.team().icon, var5, var6, 8, 8);
            int var9 = var5 + 8 + 2;
            if (var3) {
                HudDraw.icon(var1, CHAMPION, var9 + 1, var6, 8, 8);
            } else if (var8.alive()) {
                HudDraw.icon(var1, TICK, var9 + 1, var6, 8, 8);
            } else if (var8.eliminated()) {
                HudDraw.icon(var1, CROSS, var9 + 1, var6, 8, 8);
            } else {
                String var10 = Integer.toString(var8.count());
                var1.text(var4, var10, var9 + (10 - var4.width(var10)) / 2, 2, 0xFF000000 | var8.team().color, true);
            }

            var5 += 24;
        }
    }

    record Status(TeamBedStatusHud.Team team, boolean alive, boolean eliminated, int count) {
    }

    enum Team {
        RED("hud/bedwars/red.png", 16733525, "red", "r"),
        BLUE("hud/bedwars/blue.png", 5592575, "blue", "b"),
        GREEN("hud/bedwars/green.png", 5635925, "green", "g"),
        YELLOW("hud/bedwars/yellow.png", 16777045, "yellow", "yel", "y"),
        AQUA("hud/bedwars/aqua.png", 5636095, "aqua", "a"),
        WHITE("hud/bedwars/white.png", 16777215, "white", "w"),
        PINK("hud/bedwars/pink.png", 16733695, "pink", "p"),
        GRAY("hud/bedwars/gray.png", 11184810, "gray", "grey", "s");

        final Identifier icon;
        final int color;
        final String[] aliases;

        Team(String nullxx, int nullxxx, String... nullxxxx) {
            this.icon = HudDraw.texture(nullxx);
            this.color = nullxxx;
            this.aliases = nullxxxx;
        }

        boolean matchesToken(String var1) {
            for (String var5 : this.aliases) {
                if (var5.equals(var1)) {
                    return true;
                }
            }

            return false;
        }
    }
}
