package com.vcraft.reborn.client.hud.widget;

import com.vcraft.reborn.client.hud.manager.HudConfig;
import com.vcraft.reborn.client.hud.manager.HudWidget;
import com.vcraft.reborn.client.hud.util.HudDraw;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;

@Environment(EnvType.CLIENT)
public final class CoordinatesWidget extends HudWidget {
    private static final int X_COLOR = -11141291;
    private static final int Y_COLOR = -11184641;
    private static final int Z_COLOR = -43691;
    private static final int WHITE = -1;

    public CoordinatesWidget() {
        super("coordinates", "Coordinates");
        this.fallbackLayout(0.01F, 0.3F, true, false);
    }

    private boolean vertical() {
        return this.config().coordinatesLayout() == HudConfig.CoordinatesLayout.VERTICAL;
    }

    private String[] values() {
        LocalPlayer var1 = mc().player;
        return var1 == null ? new String[]{"0.00", "0.00", "0.00"} : new String[]{format(var1.getX()), format(var1.getY()), format(var1.getZ())};
    }

    private static String format(double var0) {
        return String.format(Locale.ROOT, "%.2f", var0);
    }

    private int contentWidth(Font var1, String[] var2) {
        return this.vertical()
            ? Math.max(var1.width("X: " + var2[0]), Math.max(var1.width("Y: " + var2[1]), var1.width("Z: " + var2[2])))
            : var1.width("X: " + var2[0] + " Y: " + var2[1] + " Z: " + var2[2]);
    }

    @Override
    public int getWidth() {
        return this.contentWidth(mc().font, this.values()) + 8;
    }

    @Override
    public int getHeight() {
        return 9 * (this.vertical() ? 3 : 1) + 4;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        Font var3 = mc().font;
        String[] var4 = this.values();
        int var5 = this.contentWidth(var3, var4) + 8;
        int var6 = this.getHeight();
        HudDraw.background(var1, this.config(), 0, 0, var5, var6 - 1);
        int var7 = this.vertical() ? 3 : 1;
        int var8 = (var6 - var7 * 9) / 2;
        int var9 = 4;
        if (this.vertical()) {
            segment(var1, var3, "X", ": " + var4[0], -11141291, var9, var8);
            segment(var1, var3, "Y", ": " + var4[1], -11184641, var9, var8 + 9);
            segment(var1, var3, "Z", ": " + var4[2], -43691, var9, var8 + 18);
        } else {
            var9 = segment(var1, var3, "X", ": " + var4[0] + " ", -11141291, var9, var8);
            var9 = segment(var1, var3, "Y", ": " + var4[1] + " ", -11184641, var9, var8);
            segment(var1, var3, "Z", ": " + var4[2], -43691, var9, var8);
        }
    }

    private static int segment(GuiGraphicsExtractor var0, Font var1, String var2, String var3, int var4, int var5, int var6) {
        var0.text(var1, var2, var5, var6, var4, true);
        int var7 = var5 + var1.width(var2);
        var0.text(var1, var3, var7, var6, -1, true);
        return var7 + var1.width(var3);
    }
}
