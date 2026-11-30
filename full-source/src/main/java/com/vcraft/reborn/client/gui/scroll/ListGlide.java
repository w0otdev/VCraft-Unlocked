package com.vcraft.reborn.client.gui.scroll;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.AbstractScrollArea;

@Environment(EnvType.CLIENT)
public final class ListGlide {
    private ListGlide() {
    }

    public static boolean onWheel(AbstractScrollArea var0, ListGlide.State var1, double var2) {
        if (ScrollSettings.listsActive() && var0.visible && var2 != 0.0) {
            int var4 = var0.maxScrollAmount();
            if (var4 <= 0) {
                return false;
            }

            if (!var1.moving) {
                var1.glide.jump(var0.scrollAmount());
            }

            var1.glide.push(-var2 * ScrollSettings.wheelPx, 0.0, var4);
            var1.moving = true;
            return true;
        } else {
            return false;
        }
    }

    public static void onExternalSet(AbstractScrollArea var0, ListGlide.State var1, double var2) {
        if (!var1.writing && var1.moving) {
            if (!(Math.abs(var2 - var0.scrollAmount()) < 1.0E-6)) {
                var1.moving = false;
                var1.glide.jump(var2);
            }
        }
    }

    public static void advance(AbstractScrollArea var0, ListGlide.State var1) {
        if (var1.moving) {
            if (!ScrollSettings.listsActive()) {
                var1.moving = false;
            } else {
                int var2 = var0.maxScrollAmount();
                if (var1.glide.target() > var2) {
                    var1.glide.aim(Math.max(0, var2));
                }

                double var3 = var1.glide.update(ScrollSettings.smoothness(), PixelGrid.epsilon());
                var1.writing = true;

                try {
                    var0.setScrollAmount(var1.glide.settled() ? var3 : PixelGrid.snap(var3));
                } finally {
                    var1.writing = false;
                }

                if (var1.glide.settled()) {
                    var1.moving = false;
                }
            }
        }
    }

    public static float subPixel(AbstractScrollArea var0) {
        double var1 = var0.scrollAmount();
        return PixelGrid.snap(var1 - Math.floor(var1));
    }

    public static final class State {
        final Glide glide = new Glide();
        boolean moving;
        boolean writing;
    }
}
