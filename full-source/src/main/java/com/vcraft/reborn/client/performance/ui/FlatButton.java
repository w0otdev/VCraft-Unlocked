package com.vcraft.reborn.client.performance.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class FlatButton extends AbstractWidget {
    private final Runnable action;
    private final boolean bordered;
    private final boolean selected;
    private Clip clip;

    public FlatButton(int var1, int var2, int var3, int var4, Component var5, Runnable var6, boolean var7, boolean var8) {
        super(var1, var2, var3, var4, var5);
        this.action = var6;
        this.bordered = var7;
        this.selected = var8;
    }

    public FlatButton setClip(Clip var1) {
        this.clip = var1;
        return this;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
        if (this.clip == null || this.clip.intersects(this.getX(), this.getY(), this.width, this.height)) {
            if (this.clip != null) {
                this.clip.render(var1, () -> this.draw(var1, var2, var3));
            } else {
                this.draw(var1, var2, var3);
            }
        }
    }

    private void draw(GuiGraphicsExtractor var1, int var2, int var3) {
        boolean var4 = this.active && (this.isMouseOver(var2, var3) || this.isFocused());
        if (this.bordered) {
            int var6 = !this.active ? -15132391 : (var4 ? -13719297 : -14931404);
            int var7 = !this.active ? 1715629446 : (!var4 && !this.selected ? -12423802 : -13719297);
            var1.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, var6);
            var1.outline(this.getX(), this.getY(), this.width, this.height, var7);
        }

        Font var9 = Minecraft.getInstance().font;
        String var10 = Ui.fitText(var9, this.getMessage().getString(), this.width - 8);
        int var8 = !this.active ? -5592406 : (this.selected ? -13719297 : (var4 ? -1 : -5592406));
        var1.text(var9, var10, this.getX() + (this.width - var9.width(var10)) / 2, this.getY() + (this.height - 8) / 2, var8, false);
    }

    @Override
    public boolean isMouseOver(double var1, double var3) {
        return super.isMouseOver(var1, var3) && (this.clip == null || this.clip.contains(var1, var3));
    }

    @Override
    public void onClick(MouseButtonEvent var1, boolean var2) {
        if (this.active) {
            this.action.run();
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput var1) {
        this.defaultButtonNarrationText(var1);
    }
}
