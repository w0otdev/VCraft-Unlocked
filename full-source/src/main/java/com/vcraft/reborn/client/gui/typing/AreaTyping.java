package com.vcraft.reborn.client.gui.typing;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Util;

@Environment(EnvType.CLIENT)
public final class AreaTyping {
    private final GlyphTrack glyphs = new GlyphTrack();
    private int[] lineBegins = new int[8];
    private int lineCount;
    private int innerLeft;
    private int innerTop;
    private int lineHeight = 9;
    private int cursor;
    private boolean active;
    private long now;

    public void begin(MultilineTextField var1, Font var2, int var3, int var4, int var5, int var6) {
        this.now = Util.getMillis();
        this.active = TypingSettings.enabled && !(Minecraft.getInstance().gui.screen() instanceof BookEditScreen);
        String var7 = var1.value();
        GlyphTrack.GhostSite var8 = this.active
            ? ghostSite(var2, this.lineBegins, this.lineCount, this.innerLeft, this.innerTop, this.lineHeight, var5, var6)
            : null;
        this.glyphs.sync(var7, this.now, var8, this.active);
        this.innerLeft = var3;
        this.innerTop = var4;
        Objects.requireNonNull(var2);
        this.lineHeight = Math.max(1, 9);
        this.cursor = var1.cursor();
        if (var1 instanceof TextAreaLinesDuck var9) {
            int var10 = var9.vcraft$lineStartCount();
            if (this.lineBegins.length < var10) {
                this.lineBegins = Arrays.copyOf(this.lineBegins, Math.max(var10, this.lineBegins.length * 2));
            }

            System.arraycopy(var9.vcraft$lineStarts(), 0, this.lineBegins, 0, var10);
            this.lineCount = var10;
        } else {
            this.lineCount = 0;
            this.active = false;
        }
    }

    public boolean drawSegment(GuiGraphicsExtractor var1, Font var2, String var3, int var4, int var5, int var6, boolean var7) {
        if (this.active && !var3.isEmpty() && this.glyphs.busy()) {
            int var9 = (var5 - this.innerTop) / this.lineHeight;
            if (var9 >= 0 && var9 < this.lineCount) {
                int var8 = var4 == this.innerLeft ? this.lineBegins[var9] : this.cursor;
                if (!this.glyphs.growingWithin(var8, var8 + var3.length())) {
                    return false;
                }

                GlyphPen.drawSegment(var1, var2, var3, var8, var4, var5, var6, var7, null, this.glyphs, this.now);
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public void finish(GuiGraphicsExtractor var1, Font var2, int var3, boolean var4) {
        if (this.active) {
            List var5 = this.glyphs.ghosts();
            int var6 = var5.size();

            for (int var7 = 0; var7 < var6; var7++) {
                GlyphTrack.Ghost var8 = (GlyphTrack.Ghost)var5.get(var7);
                GlyphPen.drawGhost(var1, var2, var8, var8.x, Math.round(var8.y), var3, var4, this.now);
            }
        }
    }

    private static GlyphTrack.GhostSite ghostSite(Font var0, int[] var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        int[] var8 = Arrays.copyOf(var1, var2);
        return (var8x, var9, var10, var11, var13) -> {
            if (var2 != 0) {
                int var15 = -1;
                float var16 = 0.0F;
                int var17 = var9;

                while (var17 < var10) {
                    int var18 = var8x.codePointAt(var17);
                    int var14 = Character.charCount(var18);
                    int var19 = lineOf(var8, var17);
                    int var20 = var4 + var19 * var5;
                    if (var20 > var7) {
                        break;
                    }

                    if (var19 != var15) {
                        int var21 = Math.min(var8[var19], var17);
                        var16 = var3 + var0.width(var8x.substring(var21, var17));
                        var15 = var19;
                    }

                    String var23 = var8x.substring(var17, var17 + var14);
                    float var22 = var0.width(var23);
                    if (var20 + var5 >= var6 && !Character.isWhitespace(var18)) {
                        var13.add(new GlyphTrack.Ghost(var23, Style.EMPTY, var16, var20, var11));
                    }

                    var16 += var22;
                    var17 += var14;
                }
            }
        };
    }

    private static int lineOf(int[] var0, int var1) {
        int var2 = 0;
        int var3 = var0.length - 1;

        while (var2 < var3) {
            int var4 = var2 + var3 + 1 >>> 1;
            if (var0[var4] <= var1) {
                var2 = var4;
            } else {
                var3 = var4 - 1;
            }
        }

        return var2;
    }
}
