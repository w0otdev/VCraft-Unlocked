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
public final class BedCounterHud extends HudWidget {
    private static final Identifier ICON = HudDraw.texture("hud/bedwars/bed.png");
    private int beds;
    private boolean found;

    public BedCounterHud() {
        super("bed_counter", "Bed Counter");
        this.fallbackLayout(0.95F, 0.15F, null, false);
    }

    @Override
    public void tick() {
        int var1 = -1;

        for (BedWarsHudUtil.SidebarLine var3 : BedWarsHudUtil.sidebar(mc())) {
            String var5 = var3.normalized();
            int var4;
            if ((var5.contains("beds") || var5.contains("giuong")) && (var4 = BedWarsHudUtil.parseFirstIntAfterColon(var5)) >= 0) {
                var1 = var4;
            }
        }

        if (var1 < 0) {
            String var6 = BedWarsHudUtil.normalized(BedWarsHudUtil.tabListText(mc()));
            var1 = BedWarsHudUtil.parseTabValue(var6, var6.contains("beds") ? "beds" : "giuong");
        }

        boolean var7 = this.found = var1 >= 0;
        if (this.found) {
            this.beds = var1;
        }
    }

    private String text() {
        return Integer.toString(this.beds);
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
        HudDraw.iconPill(var1, mc().font, this.config(), ICON, this.text(), this.config().textColor);
    }
}
