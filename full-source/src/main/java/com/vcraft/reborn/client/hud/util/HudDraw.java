package com.vcraft.reborn.client.hud.util;

import com.vcraft.reborn.client.hud.manager.HudConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class HudDraw {
    public static final int TEXT_PAD_X = 4;
    public static final int TEXT_PAD_Y = 2;
    public static final int LINE_HEIGHT = 9;
    public static final int TEXT_PILL_HEIGHT = 13;

    private HudDraw() {
    }

    public static void pill(GuiGraphicsExtractor var0, int var1, int var2, int var3, int var4, int var5) {
        if (var3 - var1 >= 2 && var4 - var2 >= 2 && ARGB.alpha(var5) != 0) {
            var0.fill(var1 + 1, var2, var3 - 1, var4, var5);
            var0.fill(var1, var2 + 1, var1 + 1, var4 - 1, var5);
            var0.fill(var3 - 1, var2 + 1, var3, var4 - 1, var5);
        } else {
            if (var3 > var1 && var4 > var2 && ARGB.alpha(var5) != 0) {
                var0.fill(var1, var2, var3, var4, var5);
            }
        }
    }

    public static void pillPhysical(GuiGraphicsExtractor var0, float var1, float var2, float var3, float var4, int var5, float var6, int var7) {
        if (ARGB.alpha(var7) != 0) {
            int var8 = Math.round(var1 * var6);
            int var9 = Math.round(var2 * var6);
            int var10 = Math.round(var3 * var6);
            int var11 = Math.round(var4 * var6);
            if (var10 > var8 && var11 > var9) {
                int var12 = Math.max(0, Math.min(var5, Math.min((var10 - var8) / 2, (var11 - var9) / 2)));
                Matrix3x2fStack var13 = var0.pose();
                var13.pushMatrix();
                var13.scale(1.0F / var6, 1.0F / var6);
                var0.fill(var8 + var12, var9, var10 - var12, var11, var7);
                if (var12 > 0) {
                    var0.fill(var8, var9 + var12, var8 + var12, var11 - var12, var7);
                    var0.fill(var10 - var12, var9 + var12, var10, var11 - var12, var7);
                }

                var13.popMatrix();
            }
        }
    }

    public static void fillPhysical(GuiGraphicsExtractor var0, float var1, float var2, float var3, float var4, float var5, int var6) {
        int var7 = Math.round(var1 * var5);
        int var8 = Math.round(var2 * var5);
        int var9 = Math.round(var3 * var5);
        int var10 = Math.round(var4 * var5);
        if (var9 > var7 && var10 > var8 && ARGB.alpha(var6) != 0) {
            Matrix3x2fStack var11 = var0.pose();
            var11.pushMatrix();
            var11.scale(1.0F / var5, 1.0F / var5);
            var0.fill(var7, var8, var9, var10, var6);
            var11.popMatrix();
        }
    }

    public static void background(GuiGraphicsExtractor var0, HudConfig.WidgetConfig var1, int var2, int var3, int var4, int var5) {
        if (var1.showBackground) {
            pill(var0, var2, var3, var2 + var4, var3 + var5, var1.backgroundColor);
        }
    }

    public static void textPill(GuiGraphicsExtractor var0, Font var1, HudConfig.WidgetConfig var2, String var3, int var4) {
        int var5 = var1.width(var3) + 8;
        background(var0, var2, 0, 0, var5, 12);
        var0.text(var1, var3, 4, 2, var4, true);
    }

    public static int scaleAlpha(int var0, float var1) {
        int var2 = Math.round(ARGB.alpha(var0) * Math.max(0.0F, Math.min(1.0F, var1)));
        return ARGB.color(var2, var0 & 16777215);
    }

    public static void icon(GuiGraphicsExtractor var0, Identifier var1, int var2, int var3, int var4, int var5) {
        var0.blit(var1, var2, var3, var2 + var4, var3 + var5, 0.0F, 1.0F, 0.0F, 1.0F);
    }

    public static void iconPill(GuiGraphicsExtractor var0, Font var1, HudConfig.WidgetConfig var2, Identifier var3, String var4, int var5) {
        int var6 = iconPillWidth(var1, var4);
        background(var0, var2, 0, 0, var6, 12);
        icon(var0, var3, 4, 1, 10, 10);
        var0.text(var1, var4, 16, 2, var5, true);
    }

    public static int iconPillWidth(Font var0, String var1) {
        return 12 + var0.width(var1) + 8;
    }

    public static Identifier texture(String var0) {
        return Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/" + var0);
    }
}
