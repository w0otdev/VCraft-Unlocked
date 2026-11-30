package com.vcraft.reborn.client.gui.typing;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Util;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class SignTyping {
    private GlyphTrack[] rows = new GlyphTrack[0];
    private float[] rowStarts = new float[0];
    private final CaretTween caret = new CaretTween();
    private int caretRow = -1;
    private float caretShown;
    private float caretTarget;
    private int lineHeight = 10;
    private int lastColor = -16777216;
    private boolean active;
    private long now;

    public void begin(String[] var1, int var2, int var3, Font var4, int var5) {
        this.now = Util.getMillis();
        this.active = TypingSettings.enabled && TypingSettings.signs && !var4.isBidirectional();
        this.lineHeight = Math.max(1, var5);
        if (this.rows.length != var1.length) {
            this.rows = new GlyphTrack[var1.length];
            this.rowStarts = new float[var1.length];

            for (int var6 = 0; var6 < this.rows.length; var6++) {
                this.rows[var6] = new GlyphTrack();
            }
        }

        int var12 = 2 * this.lineHeight;

        for (int var7 = 0; var7 < var1.length; var7++) {
            String var8 = var1[var7] == null ? "" : var1[var7];
            float var9 = this.rowStarts[var7];
            int var10 = var7 * this.lineHeight - var12;
            GlyphTrack.GhostSite var11 = this.active ? (var3x, var4x, var5x, var6x, var8x) -> {
                float var10x = var9 + var4.width(var3x.substring(0, var4x));
                int var11x = var4x;

                while (var11x < var5x) {
                    int var12x = var3x.codePointAt(var11x);
                    int var9x = Character.charCount(var12x);
                    String var13x = var3x.substring(var11x, var11x + var9x);
                    if (!Character.isWhitespace(var12x)) {
                        var8x.add(new GlyphTrack.Ghost(var13x, Style.EMPTY, var10x, var10, var6x));
                    }

                    var10x += var4.width(var13x);
                    var11x += var9x;
                }
            } : null;
            this.rows[var7].sync(var8, this.now, var11, this.active);
            this.rowStarts[var7] = -var4.width(var8) / 2;
        }

        if (var2 >= 0 && var2 < var1.length && var1[var2] != null) {
            String var13 = var1[var2];
            int var14 = Math.max(0, Math.min(var3, var13.length()));
            this.caretTarget = var4.width(var13.substring(0, var14)) - var4.width(var13) / 2;
            if (var2 != this.caretRow) {
                this.caret.reset();
                this.caretRow = var2;
            }

            this.caretShown = this.caret.update(this.caretTarget, this.now, this.active && TypingSettings.caretGlide);
        } else {
            this.caret.reset();
            this.caretRow = -1;
            this.caretTarget = 0.0F;
            this.caretShown = 0.0F;
        }
    }

    public boolean drawRow(GuiGraphicsExtractor var1, Font var2, String var3, int var4, int var5, int var6, boolean var7) {
        this.lastColor = var6;
        if (this.active && !var3.isEmpty()) {
            int var8 = Math.floorDiv(var5 + 2 * this.lineHeight, this.lineHeight);
            if (var8 >= 0 && var8 < this.rows.length && this.rows[var8].growingWithin(0, var3.length())) {
                GlyphPen.drawSegment(var1, var2, var3, 0, var4, var5, var6, var7, null, this.rows[var8], this.now);
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public boolean pushCaretShift(GuiGraphicsExtractor var1) {
        float var2 = this.caretShown - this.caretTarget;
        if (this.active && var2 != 0.0F) {
            Matrix3x2fStack var3 = var1.pose();
            var3.pushMatrix();
            var3.translate(var2, 0.0F);
            return true;
        } else {
            return false;
        }
    }

    public void finish(GuiGraphicsExtractor var1, Font var2) {
        if (this.active) {
            for (GlyphTrack var6 : this.rows) {
                List var7 = var6.ghosts();
                int var8 = var7.size();

                for (int var9 = 0; var9 < var8; var9++) {
                    GlyphTrack.Ghost var10 = (GlyphTrack.Ghost)var7.get(var9);
                    GlyphPen.drawGhost(var1, var2, var10, var10.x, Math.round(var10.y), this.lastColor, false, this.now);
                }
            }
        }
    }
}
