package com.vcraft.reborn.client.gui.scroll;

import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.multiplayer.chat.GuiMessage.Line;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

@Environment(EnvType.CLIENT)
public final class ChatGlide {
    private static final int YOUNG_TICKS = 200;
    private static final long FADE_IN_MS = 280L;
    private static final long SLIDE_MS = 400L;
    private static final int RECENT = 48;
    private static final Glide VIEW = new Glide();
    private static final Glide HEIGHT = new Glide();
    private static boolean primed;
    private static int basePos;
    private static boolean extraLine;
    private static float lineShift;
    private static float thumbLift;
    private static float fraction;
    private static int realLinesPerPage;
    private static int lineHeight = 9;
    private static boolean focused;
    private static boolean fadeOff;
    private static double heightTarget;
    private static boolean rendering;
    private static int drawnLines;
    private static float slideFrom;
    private static long slideStart;
    private static final GuiMessage[] RECENT_MESSAGES = new GuiMessage[48];
    private static final long[] RECENT_TIMES = new long[48];
    private static int recentHead;
    private static boolean rebuilding;
    private static int posBeforeAdd;

    private ChatGlide() {
    }

    public static boolean active() {
        return ScrollSettings.active();
    }

    public static void prepare(List<Line> var0, int var1, int var2, boolean var3, int var4, int var5, double var6) {
        long var9 = Util.getMillis();
        float var11 = ScrollSettings.smoothness();
        if (focused && !var3) {
            VIEW.jump(var1);
        }

        focused = var3;
        fadeOff = var11 > 0.0F;
        lineHeight = Math.max(1, var4);
        realLinesPerPage = var5;
        int var12 = var0.size();
        double var13 = PixelGrid.epsilon() / (lineHeight * Math.max(0.05, var6));
        if (!primed) {
            VIEW.jump(var1);
        } else if (VIEW.target() != var1) {
            VIEW.aim(var1);
        }

        double var15 = VIEW.update(var11, var13);
        var15 = Math.max(0.0, Math.min(var15, Math.max(0, var12 - 1)));
        basePos = (int)Math.floor(var15);
        fraction = (float)(var15 - basePos);
        extraLine = fraction > 0.0F;
        boolean var17 = extraLine;
        int var8;
        if (var3) {
            var8 = Math.min(var12, var5);
        } else {
            var8 = 0;

            for (int var18 = var1; var18 < var12 && var8 < var5 && var2 - ((Line)var0.get(var18)).addedTime() < 200; var18++) {
                var8++;
            }
        }

        heightTarget = (double)var8 * lineHeight;
        if (primed && (!var3 || var1 <= 0)) {
            if (HEIGHT.target() != heightTarget) {
                HEIGHT.aim(heightTarget);
            }

            HEIGHT.update(var11, PixelGrid.epsilon() / Math.max(0.05, var6));
        } else {
            HEIGHT.jump(heightTarget);
        }

        primed = true;
        float var20 = currentSlide(var9);
        lineShift = PixelGrid.snap(fraction * lineHeight + var20, var6);
        thumbLift = 0.0F;
    }

    private static float currentSlide(long var0) {
        if (slideFrom == 0.0F) {
            return 0.0F;
        } else {
            float var2 = (float)(var0 - slideStart) / 400.0F;
            if (var2 >= 1.0F) {
                slideFrom = 0.0F;
                return 0.0F;
            } else {
                float var3 = 1.0F - Math.max(0.0F, var2);
                return slideFrom * var3 * var3 * var3 * var3 * var3;
            }
        }
    }

    public static ScreenRectangle clipRect(int var0, int var1, double var2, boolean var4, long var5) {
        double var7 = Math.max(0.05, var2);
        int var9 = Mth.floor((var1 - 40) / (float)var7);
        double var10 = var9 - HEIGHT.value() - (var4 ? lineHeight + 2 : 0);
        double var12 = var9 + (var5 > 0L ? 10 : 0);
        int var14 = (int)Math.floor(var10 * var7);
        int var15 = (int)Math.ceil(var12 * var7);
        return new ScreenRectangle(0, var14, var0, Math.max(0, var15 - var14));
    }

    public static boolean collapsed(long var0) {
        return !focused && fadeOff && heightTarget == 0.0 && HEIGHT.value() <= 0.01 && var0 <= 0L;
    }

    public static void beginDraw() {
        rendering = true;
    }

    public static void endDraw() {
        rendering = false;
    }

    public static boolean rendering() {
        return rendering;
    }

    public static int basePos() {
        return basePos;
    }

    public static int linesPerPage(int var0) {
        return rendering && extraLine ? var0 + 1 : var0;
    }

    public static int drawnCount(int var0) {
        if (!rendering) {
            return var0;
        }

        drawnLines = Math.min(var0, realLinesPerPage);
        return drawnLines;
    }

    public static float lineShift() {
        return rendering ? lineShift : 0.0F;
    }

    public static float thumbLift(int var0) {
        if (rendering && var0 > 0) {
            thumbLift = fraction * drawnLines * lineHeight / var0;
            return thumbLift;
        } else {
            return 0.0F;
        }
    }

    public static float alpha(float var0, Line var1) {
        if (!rendering) {
            return var0;
        }

        float var2 = !focused && fadeOff ? 1.0F : var0;
        GuiMessage var3 = var1.parent();
        long var4 = Util.getMillis();

        for (int var6 = 0; var6 < 48; var6++) {
            if (RECENT_MESSAGES[var6] == var3) {
                long var7 = var4 - RECENT_TIMES[var6];
                if (var7 < 280L) {
                    var2 *= Math.max(0.0F, (float)var7 / 280.0F);
                } else {
                    RECENT_MESSAGES[var6] = null;
                }
                break;
            }
        }

        return var2;
    }

    public static void beforeAdd(int var0) {
        posBeforeAdd = var0;
    }

    public static void afterAdd(GuiMessage var0, List<Line> var1, int var2) {
        if (!rebuilding && active()) {
            long var3 = Util.getMillis();
            RECENT_MESSAGES[recentHead] = var0;
            RECENT_TIMES[recentHead] = var3;
            recentHead = (recentHead + 1) % 48;
            int var5 = 0;
            int var6 = var1.size();

            for (int var7 = 0; var7 < var6 && ((Line)var1.get(var7)).parent() == var0; var7++) {
                var5++;
            }

            if (posBeforeAdd == 0 && var2 == 0) {
                slideFrom = currentSlide(var3) + var5 * lineHeight;
                slideStart = var3;
            } else if (var2 != posBeforeAdd) {
                VIEW.shift(var2 - posBeforeAdd);
            }
        }
    }

    public static void beginRebuild() {
        rebuilding = true;
    }

    public static void endRebuild(int var0) {
        rebuilding = false;
        VIEW.jump(var0);
        slideFrom = 0.0F;
    }

    public static void reset() {
        primed = false;
        slideFrom = 0.0F;
        Arrays.fill(RECENT_MESSAGES, null);
    }

    public static long queueSize() {
        Minecraft var0 = Minecraft.getInstance();
        return var0.gui == null ? 0L : var0.gui.chatListener().queueSize();
    }
}
