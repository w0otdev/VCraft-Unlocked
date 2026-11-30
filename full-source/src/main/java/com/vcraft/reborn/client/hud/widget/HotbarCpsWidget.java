package com.vcraft.reborn.client.hud.widget;

import com.vcraft.reborn.client.hud.manager.HudConfig;
import com.vcraft.reborn.client.hud.manager.HudWidget;
import com.vcraft.reborn.client.hud.util.CpsTracker;
import com.vcraft.reborn.client.hud.util.HudDraw;
import com.vcraft.reborn.client.motion.Ease;
import com.vcraft.reborn.client.motion.MotionClock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class HotbarCpsWidget extends HudWidget {
    private static final String SEPARATOR = " | ";
    private static final float POP_SCALE = 1.3F;
    private static final long POP_RISE_MS = 25L;
    private static final long POP_FALL_MS = 220L;
    private final HotbarCpsWidget.Pop left = new HotbarCpsWidget.Pop();
    private final HotbarCpsWidget.Pop right = new HotbarCpsWidget.Pop();
    private long seenLeftClick;
    private long seenRightClick;

    public HotbarCpsWidget() {
        super("hotbar_cps", "Hotbar CPS");
        this.fallbackLayout(0.73F, 0.97F, null, false);
        this.seenLeftClick = CpsTracker.getLastLeftClickMs();
        this.seenRightClick = CpsTracker.getLastRightClickMs();
    }

    @Override
    public void tick() {
        long var1 = MotionClock.now();
        long var3 = CpsTracker.getLastLeftClickMs();
        long var5 = CpsTracker.getLastRightClickMs();
        if (var3 != this.seenLeftClick) {
            this.seenLeftClick = var3;
            this.left.trigger(var1);
        }

        if (var5 != this.seenRightClick) {
            this.seenRightClick = var5;
            this.right.trigger(var1);
        }
    }

    private static String leftText(long var0) {
        return Integer.toString(CpsTracker.getLeftCps(var0));
    }

    private static String rightText(long var0) {
        return Integer.toString(CpsTracker.getRightCps(var0));
    }

    @Override
    public int getWidth() {
        long var1 = MotionClock.now();
        return mc().font.width(leftText(var1) + " | " + rightText(var1)) + 8;
    }

    @Override
    public int getHeight() {
        return 13;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        HudConfig.WidgetConfig var3 = this.config();
        Font var4 = mc().font;
        long var5 = MotionClock.now();
        String var7 = leftText(var5);
        String var8 = rightText(var5);
        int var9 = var4.width(var7 + " | " + var8) + 8;
        HudDraw.background(var1, var3, 0, 0, var9, 12);
        int var10 = 4;
        var10 = drawDigits(var1, var4, var7, var10, this.left.scale(var5), var3.textColor);
        var1.text(var4, " | ", var10, 2, var3.textColor, true);
        drawDigits(var1, var4, var8, var10 + var4.width(" | "), this.right.scale(var5), var3.textColor);
    }

    private static int drawDigits(GuiGraphicsExtractor var0, Font var1, String var2, int var3, float var4, int var5) {
        byte var6 = 2;

        for (int var7 = 0; var7 < var2.length(); var7++) {
            String var8 = String.valueOf(var2.charAt(var7));
            int var9 = var1.width(var8);
            if (var4 == 1.0F) {
                var0.text(var1, var8, var3, var6, var5, true);
            } else {
                float var10 = var3 + var9 / 2.0F;
                float var11 = var6 + 4.5F;
                Matrix3x2fStack var12 = var0.pose();
                var12.pushMatrix();
                var12.translate(var10, var11);
                var12.scale(var4, var4);
                var12.translate(-var10, -var11);
                var0.text(var1, var8, var3, var6, var5, true);
                var12.popMatrix();
            }

            var3 += var9;
        }

        return var3;
    }

    private static final class Pop {
        long start = -1L;
        float from = 1.0F;

        void trigger(long var1) {
            this.from = Mth.clamp(this.scale(var1), 1.0F, 1.3F);
            this.start = var1;
        }

        float scale(long var1) {
            if (this.start < 0L) {
                return 1.0F;
            } else {
                long var3 = var1 - this.start;
                if (var3 < 25L) {
                    return Mth.lerp(Ease.outCubic((float)var3 / 25.0F), this.from, 1.3F);
                } else {
                    return var3 < 245L ? Mth.lerp(Ease.outCirc((float)(var3 - 25L) / 220.0F), 1.3F, 1.0F) : 1.0F;
                }
            }
        }
    }
}
