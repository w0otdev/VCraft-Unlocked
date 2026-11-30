package com.vcraft.reborn.client.gui.typing;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.vcraft.reborn.client.gui.scroll.PixelGrid;
import com.vcraft.reborn.client.gui.scroll.ScrollSettings;
import com.vcraft.reborn.mixin.client.gui.typing.EditBoxStateAccess;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.IMEPreeditOverlay;
import net.minecraft.client.gui.components.TextCursorUtils;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class FieldPainter {
    private static final int SUGGESTION_COLOR = -8355712;
    private static final int CLIP_PAD_Y = 10;

    private FieldPainter() {
    }

    public static boolean wanted() {
        return TypingSettings.enabled || ScrollSettings.active();
    }

    public static void release(FieldState var0) {
        var0.lostPainter();
    }

    public static void paint(EditBox var0, FieldState var1, GuiGraphicsExtractor var2) {
        EditBoxStateAccess var5 = (EditBoxStateAccess)var0;
        long var6 = Util.getMillis();
        boolean var8 = TypingSettings.enabled;
        boolean var9 = var5.vcraft$centered();
        boolean var10 = ScrollSettings.active() && !var9;
        Font var11 = var5.vcraft$font();
        String var12 = var5.vcraft$value() == null ? "" : var5.vcraft$value();
        int var13 = var12.length();
        int var14 = clamp(var5.vcraft$cursorPos(), 0, var13);
        int var15 = clamp(var5.vcraft$highlightPos(), 0, var13);
        int var16 = clamp(var5.vcraft$displayPos(), 0, var13);
        int var17 = var0.getInnerWidth();
        int var18 = var5.vcraft$textX();
        int var19 = var5.vcraft$textY();
        boolean var20 = var0.isFocused();
        boolean var21 = var5.vcraft$editable();
        boolean var22 = var5.vcraft$textShadow();
        int var23 = var21 ? var5.vcraft$textColor() : var5.vcraft$textColorUneditable();
        boolean var24 = var14 < var13 || var13 >= var5.vcraft$maxLength();
        if (var0.isBordered()) {
            var2.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                EditBoxStateAccess.vcraft$sprites().get(var0.isActive(), var20),
                var0.getX(),
                var0.getY(),
                var0.getWidth(),
                var0.getHeight()
            );
        }

        String var26 = var12.isEmpty() ? "a" : var12;
        String var27 = plain(var5.vcraft$applyFormat(var26, 0));
        boolean var28 = !var27.equals(var26);
        String var29 = var28 && var27.length() == var13 ? var27 : var12;
        var1.masked = var28;
        int var30 = var11.width(var29.substring(0, var14));
        int var31 = var1.measuredText == var29 ? var1.measuredWidth : var11.width(var29);
        var1.measuredText = var29;
        var1.measuredWidth = var31;
        int var32 = var11.width(var29.substring(0, var16));
        double var33 = var1.view.resolve(var14, var13, var30, var31, var17, var32, !var24, var10);
        float var35 = var10 ? PixelGrid.snap(var33) : var32;
        GlyphTrack.GhostSite var36 = var8 && !var28 && var1.painted
            ? ghostSite(var11, var1.shownView, var1.shownInner, var1.lastStyles, var1.lastStylesFrom)
            : null;
        var1.glyphs.sync(var12, var6, var36, var8);
        int var37 = var10 ? var11.plainSubstrByWidth(var29, (int)Math.floor(var35)).length() : var16;
        var37 = clamp(var37, 0, var13);
        int var38 = var37 == var16 ? var32 : var11.width(var29.substring(0, var37));
        String var39 = var29.substring(var37);
        int var4;
        if (var10) {
            var4 = var37 + var11.plainSubstrByWidth(var39, (int)Math.ceil(var35 - var38) + var17).length();
            if (var4 < var13) {
                var4 += Character.charCount(var12.codePointAt(var4));
            }
        } else {
            var4 = var37 + var11.plainSubstrByWidth(var39, var17).length();
        }

        String var40 = var12.substring(var37, var4);
        FormattedCharSequence var41 = var5.vcraft$applyFormat(var40, var37);
        boolean var42 = var8 && !var28;
        Style[] var43 = var42 ? GlyphPen.explodeStyles(var41, var40.length()) : null;
        float var44 = var18 - var35;
        boolean var45 = var10 && (var31 > var17 || var35 != 0.0F);
        Matrix3x2fStack var46 = var2.pose();
        if (var45) {
            Objects.requireNonNull(var11);
            var2.enableScissor(var18, var19 - 10, var18 + var17, var19 + 9 + 10);
        }

        try {
            if (!var40.isEmpty()) {
                if (var42 && var1.glyphs.growingWithin(var37, var4)) {
                    GlyphPen.drawSegment(var2, var11, var40, var37, var44 + var38, var19, var23, var22, var43, var1.glyphs, var6);
                } else {
                    var46.pushMatrix();
                    var46.translate(var44 + var38, 0.0F);
                    var2.text(var11, var41, 0, var19, var23, var22);
                    var46.popMatrix();
                }
            }

            if (var42) {
                List var47 = var1.glyphs.ghosts();
                int var48 = var47.size();

                for (int var49 = 0; var49 < var48; var49++) {
                    GlyphTrack.Ghost var50 = (GlyphTrack.Ghost)var47.get(var49);
                    GlyphPen.drawGhost(var2, var11, var50, var44 + var50.x, var19, var23, var22, var6);
                }
            }

            drawSelection(var2, var11, var1, var29, var14, var15, var44, var18, var19, var17, var8, var5.vcraft$invertHighlight(), var6);
        } finally {
            if (var45) {
                var2.disableScissor();
            }
        }

        Component var55 = var5.vcraft$hint();
        if (var55 != null && var16 >= var13 && !var20) {
            var2.text(var11, var55, var18, var19, var23);
        }

        float var56 = var30 + (var24 ? 0.0F : 1.0F);
        drawCaret(var2, var11, var5, var1, var20, var24, var56, var44, var18, var19, var17, var23, var22, var8, var6);
        String var57 = var5.vcraft$suggestion();
        if (!var24 && var57 != null) {
            var46.pushMatrix();
            var46.translate(PixelGrid.snap(var44 + var30), 0.0F);
            var2.text(var11, var57, 0, var19, -8355712, var22);
            var46.popMatrix();
        }

        if (var0.isHovered()) {
            var2.requestCursor(var21 ? CursorTypes.IBEAM : CursorTypes.NOT_ALLOWED);
        }

        IMEPreeditOverlay var3;
        if ((var3 = var5.vcraft$preeditOverlay()) != null) {
            var3.updateInputPosition(Math.round(var44 + var56), var19);
            var2.setPreeditOverlay(var3);
        }

        var1.painted = true;
        var1.shownView = var35;
        var1.shownTextX = var18;
        var1.shownInner = var17;
        var1.lastStyles = var43;
        var1.lastStylesFrom = var37;
        var1.lastCaretTextX = var30;
    }

    private static String plain(FormattedCharSequence var0) {
        StringBuilder var1 = new StringBuilder();
        var0.accept((var1x, var2, var3) -> {
            var1.appendCodePoint(var3);
            return true;
        });
        return var1.toString();
    }

    private static GlyphTrack.GhostSite ghostSite(Font var0, float var1, int var2, Style[] var3, int var4) {
        return (var5, var6, var7, var8, var10) -> {
            StringSplitter var13 = var0.getSplitter();
            float var14 = var0.width(var5.substring(0, var6));
            float var15 = var1 + var2;
            int var16 = var6;

            while (var16 < var7 && var14 <= var15) {
                int var17 = var5.codePointAt(var16);
                int var11 = Character.charCount(var17);
                int var18 = var16 - var4;
                Style var19 = var3 != null && var18 >= 0 && var18 < var3.length && var3[var18] != null ? var3[var18] : Style.EMPTY;
                float var12 = var13.stringWidth(FormattedCharSequence.codepoint(var17, var19));
                if (var14 + var12 >= var1 && !Character.isWhitespace(var17)) {
                    var10.add(new GlyphTrack.Ghost(var5.substring(var16, var16 + var11), var19, var14, 0.0F, var8));
                }

                var14 += var12;
                var16 += var11;
            }
        };
    }

    private static void drawSelection(
        GuiGraphicsExtractor var0,
        Font var1,
        FieldState var2,
        String var3,
        int var4,
        int var5,
        float var6,
        int var7,
        int var8,
        int var9,
        boolean var10,
        boolean var11,
        long var12
    ) {
        if (var4 == var5) {
            var2.wasAllSelected = false;
        } else {
            int var14 = Math.min(var4, var5);
            int var15 = Math.max(var4, var5);
            float var16 = var1.width(var3.substring(0, var14));
            float var17 = var1.width(var3.substring(0, var15));
            boolean var18 = var14 == 0 && var15 == var3.length();
            if (var18 && !var2.wasAllSelected) {
                boolean var20 = var10 && var2.painted && var2.lastCaretTextX > 0.5F;
                var2.sweepStart = var20 ? var12 : 0L;
                var2.sweepFrom = var2.lastCaretTextX;
            }

            var2.wasAllSelected = var18;
            if (var18 && var10) {
                float var26 = TypingCurves.progress(var12 - var2.sweepStart, 140L);
                if (var26 < 1.0F) {
                    var16 = var2.sweepFrom + (var16 - var2.sweepFrom) * TypingCurves.quadOut(var26);
                }
            }

            float var27 = Math.max(var6 + var16, var7);
            float var21 = Math.min(var6 + var17, var7 + var9 + 1);
            int var22 = PixelGrid.scale();
            int var23 = Math.round(var27 * var22);
            int var24 = Math.round(var21 * var22);
            if (var24 > var23) {
                Matrix3x2fStack var25 = var0.pose();
                var25.pushMatrix();
                var25.scale(1.0F / var22, 1.0F);
                Objects.requireNonNull(var1);
                var0.textHighlight(var23, var8 - 1, var24, var8 + 1 + 9, var11);
                var25.popMatrix();
            }
        }
    }

    private static void drawCaret(
        GuiGraphicsExtractor var0,
        Font var1,
        EditBoxStateAccess var2,
        FieldState var3,
        boolean var4,
        boolean var5,
        float var6,
        float var7,
        int var8,
        int var9,
        int var10,
        int var11,
        boolean var12,
        boolean var13,
        long var14
    ) {
        long var17 = var2.vcraft$focusedTime();
        if (!var4) {
            var3.wasFocused = false;
            var3.caret.reset();
        } else {
            if (!var3.wasFocused) {
                var3.wasFocused = true;
                var3.caret.reset();
                var3.blinkPhaseStart = Math.max(var14, var17);
            }

            float var19 = var3.caret.update(var6, var14, var13 && TypingSettings.caretGlide);
            boolean var16;
            if (var13) {
                boolean var20 = var3.caret.sliding(var14) || var14 - var3.glyphs.lastEdit() < 220L;
                if (var20) {
                    var3.blinkPhaseStart = var14;
                }

                long var22 = Math.max(var3.blinkPhaseStart, var17);
                var16 = var20 || TextCursorUtils.isCursorVisible(var14 - var22);
            } else {
                var16 = TextCursorUtils.isCursorVisible(var14 - var17);
            }

            float var25 = var7 + var19;
            if (var16 && !(var25 < var8 - 1) && !(var25 > var8 + var10 + 1)) {
                float var21 = PixelGrid.snap(var25);
                Matrix3x2fStack var26 = var0.pose();
                if (var5) {
                    int var23 = PixelGrid.scale();
                    int var24 = Math.round(var21 * var23);
                    var26.pushMatrix();
                    var26.scale(1.0F / var23, 1.0F);
                    Objects.requireNonNull(var1);
                    var0.fill(var24, var9 - 1, var24 + var23, var9 + 9 + 1, var11);
                    var26.popMatrix();
                } else {
                    var26.pushMatrix();
                    var26.translate(var21, 0.0F);
                    TextCursorUtils.extractAppendCursor(var0, var1, 0, var9, var11, var12);
                    var26.popMatrix();
                }
            }
        }
    }

    private static int clamp(int var0, int var1, int var2) {
        return var0 < var1 ? var1 : Math.min(var0, var2);
    }
}
