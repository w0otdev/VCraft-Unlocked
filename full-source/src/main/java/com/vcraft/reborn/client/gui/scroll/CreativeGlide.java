package com.vcraft.reborn.client.gui.scroll;

import com.vcraft.reborn.client.gui.living.CreativeSlotView;
import java.lang.ref.WeakReference;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.ItemPickerMenu;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.Slot;

@Environment(EnvType.CLIENT)
public final class CreativeGlide {
    public static final int ROW = 18;
    public static final int COLUMNS = 9;
    public static final int GRID_X = 9;
    public static final int GRID_Y = 18;
    public static final int GRID_W = 162;
    public static final int GRID_H = 90;
    private static final int SHOWN_ROWS = 5;
    private static final int LOWER_PART = 60;
    private static WeakReference<Object> lastMenu = new WeakReference<>(null);
    private static int lastMenuRow;
    public static final CreativeSlotView SLOT_VIEW = new CreativeSlotView() {
        @Override
        public float drawnOffsetY(AbstractContainerScreen<?> var1, Slot var2) {
            CreativeGridAccess var3;
            if (var1 instanceof CreativeGridAccess && (var3 = (CreativeGridAccess)var1).vcraft$isGridSlot(var2)) {
                CreativeGlide.State var4 = var3.vcraft$creativeGlide();
                return var4.active ? var4.dy : 0.0F;
            } else {
                return 0.0F;
            }
        }

        @Override
        public int shownItemIndex(AbstractContainerScreen<?> var1, Slot var2) {
            CreativeGridAccess var3;
            if (var1 instanceof CreativeGridAccess && (var3 = (CreativeGridAccess)var1).vcraft$isGridSlot(var2)) {
                int var4 = var2.getContainerSlot();
                return (var3.vcraft$creativeGlide().filledRow + var4 / 9) * 9 + var4 % 9;
            } else {
                return -1;
            }
        }
    };

    private CreativeGlide() {
    }

    public static void noteFill(Object var0, int var1) {
        if (lastMenu.get() != var0) {
            lastMenu = new WeakReference<>(var0);
        }

        lastMenuRow = var1;
    }

    public static float frame(CreativeGlide.State var0, ItemPickerMenu var1, boolean var2, float var3, int var4, double var5) {
        if (lastMenu.get() == var1) {
            var0.filledRow = lastMenuRow;
        }

        int var9;
        var0.rows = var9 = Mth.positiveCeilDiv(var1.items.size(), 9) - 5;
        if (ScrollSettings.active() && var2 && var9 > 0) {
            var0.active = true;
            double var10 = var9 * 18.0;
            if (var0.primed && !(Math.abs(var3 - var0.written) > 1.0E-6F)) {
                if (var0.glide.target() > var10) {
                    var0.glide.aim(var10);
                }

                var0.glide.update(ScrollSettings.smoothness(), PixelGrid.epsilon());
            } else {
                var0.glide.jump(Mth.clamp(var3, 0.0F, 1.0F) * var10);
                var0.primed = true;
            }

            float var8;
            var0.view = var8 = PixelGrid.snap(Mth.clamp(var0.glide.value(), 0.0, var10));
            int var12 = Math.min(var9, (int)Math.floor(var8 / 18.0F));
            float var13 = var8 - var12 * 18;
            int var14 = var12;
            if (var13 > 0.0F && var5 - (var4 + 18) > 60.0 && var12 + 1 <= var9) {
                var14 = var12 + 1;
            }

            var0.realFirst = var14;
            if (var0.filledRow != var14) {
                var1.scrollTo((float)var14 / var9);
                var0.filledRow = var14;
            }

            var0.dy = var14 * 18 - var8;
            var0.extraRow = var13 > 0.0F ? (var14 == var12 ? var12 + 5 : var12) : -1;
            float var7;
            var0.written = var7 = (float)(var8 / var10);
            return var7;
        } else {
            var0.active = false;
            var0.primed = false;
            var0.dy = 0.0F;
            var0.extraRow = -1;
            var0.realFirst = var0.filledRow;
            return var3;
        }
    }

    public static boolean wheel(CreativeGlide.State var0, double var1) {
        if (var0.active && var1 != 0.0) {
            double var3 = var0.rows * 18.0;
            var0.glide.push(-var1 * ScrollSettings.wheelPx, 0.0, var3);
            return true;
        } else {
            return false;
        }
    }

    public static void reset(CreativeGlide.State var0) {
        var0.primed = false;
    }

    public static float rowY(CreativeGlide.State var0, int var1) {
        return 18 + var1 * 18 - var0.view;
    }

    public static final class State {
        final Glide glide = new Glide();
        boolean primed;
        float written = -1.0F;
        boolean active;
        int rows;
        float view;
        int realFirst;
        float dy;
        int extraRow = -1;
        int filledRow;

        public boolean active() {
            return this.active;
        }

        public float dy() {
            return this.dy;
        }

        public int extraRow() {
            return this.extraRow;
        }

        public float view() {
            return this.view;
        }

        public int filledRow() {
            return this.filledRow;
        }
    }
}
