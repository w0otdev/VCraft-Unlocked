package com.vcraft.reborn.client.hud.widget;

import com.vcraft.reborn.client.hud.manager.HudWidget;
import com.vcraft.reborn.client.hud.util.HudDraw;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

@Environment(EnvType.CLIENT)
public abstract class TextPillWidget extends HudWidget {
    protected TextPillWidget(String var1, String var2) {
        super(var1, var2);
    }

    protected abstract String text();

    protected int textColor() {
        return this.config().textColor;
    }

    @Override
    public int getWidth() {
        return mc().font.width(this.text()) + 8;
    }

    @Override
    public int getHeight() {
        return 13;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        HudDraw.textPill(var1, mc().font, this.config(), this.text(), this.textColor());
    }
}
