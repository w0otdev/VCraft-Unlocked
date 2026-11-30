package com.vcraft.reborn.client.performance.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public record Clip(int left, int top, int right, int bottom) {
    public boolean contains(double var1, double var3) {
        return var1 >= this.left && var1 < this.right && var3 >= this.top && var3 < this.bottom;
    }

    public boolean intersects(int var1, int var2, int var3, int var4) {
        return var1 < this.right && var1 + var3 > this.left && var2 < this.bottom && var2 + var4 > this.top;
    }

    public void render(GuiGraphicsExtractor var1, Runnable var2) {
        var1.enableScissor(this.left, this.top, this.right, this.bottom);

        try {
            var2.run();
        } finally {
            var1.disableScissor();
        }
    }
}
