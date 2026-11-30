package com.vcraft.reborn.client.gui.typing;

import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
final class GlyphPen {
    private GlyphPen() {
    }

    static void drawSegment(
        GuiGraphicsExtractor var0, Font var1, String var2, int var3, float var4, int var5, int var6, boolean var7, Style[] var8, GlyphTrack var9, long var10
    ) {
        StringSplitter var13 = var1.getSplitter();
        Objects.requireNonNull(var1);
        float var14 = var5 + 9 - 1;
        int var15 = 0;
        float var16 = var4;
        float var17 = var4;
        int var18 = var2.length();
        int var19 = 0;

        while (var19 < var18) {
            int var20 = var2.codePointAt(var19);
            int var12 = Character.charCount(var20);
            Style var21 = styleAt(var8, var19);
            float var22 = var13.stringWidth(FormattedCharSequence.codepoint(var20, var21));
            float var23 = var9.growth(var3 + var19, var10);
            if (var23 < 1.0F) {
                drawRun(var0, var1, var2, var8, var15, var19, var16, var5, var6, var7);
                if (var23 > 0.01F) {
                    Matrix3x2fStack var24 = var0.pose();
                    var24.pushMatrix();
                    var24.translate(var17, var14);
                    var24.scale(1.0F, var23);
                    var0.text(var1, FormattedCharSequence.codepoint(var20, var21), 0, Math.round(var5 - var14), var6, var7);
                    var24.popMatrix();
                }

                var15 = var19 + var12;
                var16 = var17 + var22;
            }

            var17 += var22;
            var19 += var12;
        }

        drawRun(var0, var1, var2, var8, var15, var18, var16, var5, var6, var7);
    }

    static void drawGhost(GuiGraphicsExtractor var0, Font var1, GlyphTrack.Ghost var2, float var3, int var4, int var5, boolean var6, long var7) {
        float var9 = GlyphTrack.shrink(var2, var7);
        if (!(var9 <= 0.01F)) {
            Objects.requireNonNull(var1);
            float var10 = var4 + 9 - 1;
            Matrix3x2fStack var11 = var0.pose();
            var11.pushMatrix();
            var11.translate(var3, var10);
            var11.scale(1.0F, var9);
            Style var12 = var2.style == null ? Style.EMPTY : var2.style;
            var0.text(var1, FormattedCharSequence.forward(var2.glyph, var12), 0, Math.round(var4 - var10), var5, var6);
            var11.popMatrix();
        }
    }

    private static void drawRun(
        GuiGraphicsExtractor var0, Font var1, String var2, Style[] var3, int var4, int var5, float var6, int var7, int var8, boolean var9
    ) {
        if (var4 < var5) {
            FormattedCharSequence var10 = var4x -> {
                int var6x = var4;

                while (var6x < var5) {
                    int var5x = var2.codePointAt(var6x);
                    if (!var4x.accept(var6x - var4, styleAt(var3, var6x), var5x)) {
                        return false;
                    }

                    var6x += Character.charCount(var5x);
                }

                return true;
            };
            Matrix3x2fStack var11 = var0.pose();
            var11.pushMatrix();
            var11.translate(var6, 0.0F);
            var0.text(var1, var10, 0, var7, var8, var9);
            var11.popMatrix();
        }
    }

    private static Style styleAt(Style[] var0, int var1) {
        return var0 != null && var1 < var0.length && var0[var1] != null ? var0[var1] : Style.EMPTY;
    }

    static Style[] explodeStyles(FormattedCharSequence var0, int var1) {
        Style[] var2 = new Style[var1];
        int[] var3 = new int[]{0};
        var0.accept((var3x, var4, var5) -> {
            int var6 = var3[0];
            int var7 = Character.charCount(var5);

            for (int var8 = 0; var8 < var7 && var6 + var8 < var1; var8++) {
                var2[var6 + var8] = var4;
            }

            var3[0] = var6 + var7;
            return var3[0] < var1;
        });
        return var2;
    }
}
