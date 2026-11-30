package com.vcraft.reborn.client.hud.widget;

import com.vcraft.reborn.client.hud.manager.HudWidget;
import com.vcraft.reborn.client.hud.util.BedWarsHudUtil;
import com.vcraft.reborn.client.hud.util.HudDraw;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public final class KillCounterHud extends HudWidget {
    private static final Identifier ICON = HudDraw.texture("hud/bedwars/kill.png");
    private int kills;
    private int finals;
    private boolean found;

    public KillCounterHud() {
        super("kill_counter", "Kill Counter");
        this.fallbackLayout(0.95F, 0.1F, null, false);
    }

    @Override
    public void tick() {
        boolean var1 = false;

        for (BedWarsHudUtil.SidebarLine var3 : BedWarsHudUtil.sidebar(mc())) {
            String var4 = var3.normalized();
            if (var4.startsWith("kills")) {
                this.kills = Math.max(0, BedWarsHudUtil.parseFirstIntAfterColon(var4));
                var1 = true;
            } else if (var4.startsWith("final kills") || var4.startsWith("finals")) {
                this.finals = Math.max(0, BedWarsHudUtil.parseFirstIntAfterColon(var4));
                var1 = true;
            }
        }

        if (!var1) {
            String var5 = BedWarsHudUtil.normalized(BedWarsHudUtil.tabListText(mc()));
            this.kills = Math.max(0, BedWarsHudUtil.parseTabValue(var5, "kills"));
            this.finals = Math.max(0, BedWarsHudUtil.parseTabValue(var5, "finals"));
            var1 = this.kills > 0 || this.finals > 0 || var5.contains("kills:");
        }

        this.found = var1;
    }

    private String text() {
        return Integer.toString(this.kills);
    }

    @Override
    public int getWidth() {
        return HudDraw.iconPillWidth(mc().font, this.text());
    }

    @Override
    public int getHeight() {
        return 13;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        if (this.found) {
            this.draw(var1);
        }
    }

    @Override
    public void extractEditorRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        this.draw(var1);
    }

    private void draw(GuiGraphicsExtractor var1) {
        HudDraw.iconPill(var1, mc().font, this.config(), ICON, this.text(), -1);
    }
}
