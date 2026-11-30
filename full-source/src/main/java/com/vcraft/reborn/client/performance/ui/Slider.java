package com.vcraft.reborn.client.performance.ui;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class Slider extends AbstractWidget {
    private static final double KEY_STEP = 0.0125;
    private static final double MIN_CHANGE = 1.0E-4;
    private final Supplier<String> displayValue;
    private final DoubleSupplier normalizedValue;
    private final DoubleConsumer applyValue;
    private final Runnable save;
    private double value;
    private boolean dragging;
    private Clip clip;

    public Slider(int var1, int var2, int var3, int var4, Supplier<String> var5, DoubleSupplier var6, DoubleConsumer var7, Runnable var8) {
        super(var1, var2, var3, var4, Component.literal((String)var5.get()));
        this.displayValue = var5;
        this.normalizedValue = var6;
        this.applyValue = var7;
        this.save = var8;
        this.value = clamp01(var6.getAsDouble());
    }

    public Slider setClip(Clip var1) {
        this.clip = var1;
        return this;
    }

    private int trackX() {
        return this.getX() + 6;
    }

    private int trackWidth() {
        return Math.max(1, this.width - 12);
    }

    private int trackY() {
        return this.getY() + this.height - 5;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
        if (this.clip == null || this.clip.intersects(this.getX(), this.getY(), this.width, this.height)) {
            if (this.clip != null) {
                this.clip.render(var1, () -> this.draw(var1));
            } else {
                this.draw(var1);
            }
        }
    }

    private void draw(GuiGraphicsExtractor var1) {
        int var2 = this.trackX();
        int var3 = this.trackY();
        int var4 = var2 + (int)Math.round(this.value * this.trackWidth());
        var1.fill(var2, var3, var2 + this.trackWidth(), var3 + 1, 1143908607);
        var1.fill(var2, var3, var4, var3 + 1, -13719297);
        int var5 = Math.min(var4, var2 + this.trackWidth() - 2);
        var1.fill(var5, var3 - 3, var5 + 2, var3 + 4, this.active ? -1 : -5592406);
        Font var6 = Minecraft.getInstance().font;
        String var7 = Ui.fitText(var6, this.getMessage().getString(), this.width - 4);
        var1.text(var6, var7, this.getX() + (this.width - var6.width(var7)) / 2, this.getY() + 4, this.active ? -1 : -5592406, false);
    }

    @Override
    public boolean isMouseOver(double var1, double var3) {
        boolean var5 = var1 >= this.trackX() - 2 && var1 < this.trackX() + this.trackWidth() + 2 && var3 >= this.trackY() - 5 && var3 <= this.trackY() + 5;
        return this.active && this.visible && var5 && (this.clip == null || this.clip.contains(var1, var3));
    }

    @Override
    public void onClick(MouseButtonEvent var1, boolean var2) {
        this.setFocused(true);
        this.dragging = true;
        this.setFromMouse(var1.x());
        this.save.run();
    }

    @Override
    public void onDrag(MouseButtonEvent var1, double var2, double var4) {
        if (this.dragging) {
            this.setFromMouse(var1.x());
        }
    }

    @Override
    public void onRelease(MouseButtonEvent var1) {
        if (this.dragging) {
            this.dragging = false;
            this.save.run();
        }
    }

    @Override
    public boolean keyPressed(KeyEvent var1) {
        if (!var1.isLeft() && !var1.isRight()) {
            return false;
        }

        this.nudge(var1.isLeft() ? -1.0 : 1.0);
        this.save.run();
        return true;
    }

    private void setFromMouse(double var1) {
        this.setValue((var1 - this.trackX()) / this.trackWidth());
    }

    private void setValue(double var1) {
        double var3 = clamp01(var1);
        if (!(Math.abs(var3 - this.value) < 1.0E-4)) {
            this.applyValue.accept(var3);
            this.value = clamp01(this.normalizedValue.getAsDouble());
            this.setMessage(Component.literal(this.displayValue.get()));
        }
    }

    private void nudge(double var1) {
        double var5;
        double var7 = var5 = clamp01(this.normalizedValue.getAsDouble());

        do {
            var7 = clamp01(var7 + var1 * 0.0125);
            this.applyValue.accept(var7);
        } while (!(Math.abs(clamp01(this.normalizedValue.getAsDouble()) - var5) >= 1.0E-4) && !(var7 <= 0.0) && !(var7 >= 1.0));

        this.value = clamp01(this.normalizedValue.getAsDouble());
        this.setMessage(Component.literal(this.displayValue.get()));
    }

    private static double clamp01(double var0) {
        return Double.isNaN(var0) ? 0.0 : Math.max(0.0, Math.min(1.0, var0));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput var1) {
        var1.add(NarratedElementType.TITLE, this.getMessage());
    }
}
