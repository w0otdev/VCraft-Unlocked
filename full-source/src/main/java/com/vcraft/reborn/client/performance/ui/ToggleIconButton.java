package com.vcraft.reborn.client.performance.ui;

import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class ToggleIconButton extends AbstractWidget {
    public static final int ICON_WIDTH = 30;
    public static final int ICON_HEIGHT = 16;
    private static final Identifier ON = texture("toggle_on");
    private static final Identifier ON_HOVER = texture("toggle_on_hover");
    private static final Identifier OFF = texture("toggle_off");
    private static final Identifier OFF_HOVER = texture("toggle_off_hover");
    private final Runnable action;
    private final BooleanSupplier state;
    private Clip clip;

    public ToggleIconButton(int var1, int var2, Runnable var3, BooleanSupplier var4) {
        super(var1, var2, 30, 16, Component.empty());
        this.action = var3;
        this.state = var4;
    }

    private static Identifier texture(String var0) {
        return Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/hud/ui/" + var0 + ".png");
    }

    public ToggleIconButton setClip(Clip var1) {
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
        boolean var4 = this.active && this.state.getAsBoolean();
        boolean var5 = this.active && (this.isMouseOver(var2, var3) || this.isFocused());
        Identifier var6 = var4 ? (var5 ? ON_HOVER : ON) : (var5 ? OFF_HOVER : OFF);
        if (Minecraft.getInstance().getResourceManager().getResource(var6).isPresent()) {
            var1.blit(RenderPipelines.GUI_TEXTURED, var6, this.getX(), this.getY(), 0.0F, 0.0F, 30, 16, 30, 16);
        } else {
            Identifier var7 = Identifier.fromNamespaceAndPath(
                "vcraft-reborn", "textures/hud/ui/" + (var4 ? (var5 ? "toggle_on_hover" : "toggle_on") : (var5 ? "toggle_off_hover" : "toggle_off")) + ".png"
            );
            if (Minecraft.getInstance().getResourceManager().getResource(var7).isPresent()) {
                var1.blit(RenderPipelines.GUI_TEXTURED, var7, this.getX(), this.getY(), 0.0F, 0.0F, 30, 16, 30, 16);
            } else {
                int var8 = this.getX();
                int var9 = this.getY() + 2;
                int var10 = var4 ? (var5 ? -10765057 : -13719297) : (var5 ? -11904410 : -13418422);
                var1.fill(var8, var9, var8 + 30, var9 + 16 - 4, var10);
                int var11 = var4 ? var8 + 30 - 12 : var8;
                var1.fill(var11, this.getY(), var11 + 12, this.getY() + 16, -1);
            }
        }
    }

    @Override
    public boolean isMouseOver(double var1, double var3) {
        return super.isMouseOver(var1, var3) && (this.clip == null || this.clip.contains(var1, var3));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
        if (this.active && this.visible && this.isMouseOver(var1.x(), var1.y())) {
            this.playDownSound(Minecraft.getInstance().getSoundManager());
            this.action.run();
            return true;
        } else {
            return false;
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput var1) {
        var1.add(NarratedElementType.TITLE, Component.literal(this.state.getAsBoolean() ? "On" : "Off"));
    }
}
