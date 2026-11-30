package com.vcraft.reborn.client.motion;

import java.lang.ref.WeakReference;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class ChatInputBox {
    private static final long OPEN_MS = 400L;
    private static final long CLOSE_MS = 200L;
    private static final int BOX_HEIGHT = 12;
    private static final int MARGIN = 2;
    private static WeakReference<Screen> openedFor = new WeakReference<>(null);
    private static boolean opening;
    private static long openStartMs;
    private static float lastOpenProgress = 1.0F;
    private static boolean closing;
    private static long closeStartMs;
    private static float closeFrom;

    private ChatInputBox() {
    }

    public static void startOpen(Screen var0) {
        if (openedFor.get() != var0) {
            openedFor = new WeakReference<>(var0);
            opening = true;
            openStartMs = MotionClock.now();
            lastOpenProgress = 0.0F;
            closing = false;
        }
    }

    public static void startClose() {
        openedFor = new WeakReference<>(null);
        closing = true;
        closeStartMs = MotionClock.now();
        closeFrom = opening ? lastOpenProgress : 1.0F;
        opening = false;
    }

    public static void renderOpen(GuiGraphicsExtractor var0, int var1, int var2, int var3, int var4, int var5) {
        if (!closing) {
            float var6 = 0.0F;
            if (opening) {
                float var7 = (float)(MotionClock.now() - openStartMs) / 400.0F;
                if (var7 >= 1.0F) {
                    opening = false;
                    lastOpenProgress = 1.0F;
                } else {
                    float var8;
                    lastOpenProgress = var8 = Ease.outCirc(var7);
                    var6 = (1.0F - var8) * (var0.guiHeight() - var2);
                }
            }

            if (var6 == 0.0F) {
                var0.fill(var1, var2, var3, var4, var5);
            } else {
                fillPhysical(var0, var1, var2 + var6, var3, var4 + var6, var5);
            }
        }
    }

    public static void renderClosing(GuiGraphicsExtractor var0) {
        if (closing) {
            float var1 = (float)(MotionClock.now() - closeStartMs) / 200.0F;
            float var2 = closeFrom * (1.0F - Ease.outCirc(var1));
            if (!(var1 >= 1.0F) && !(var2 <= 0.001F)) {
                int var3 = var0.guiHeight() - 2;
                int var4 = var0.guiWidth() - 4;
                int var5 = Minecraft.getInstance().options.getBackgroundColor(Integer.MIN_VALUE);
                fillPhysical(var0, 2.0F, var3 - 12, 2.0F + var4 * var2, var3, var5);
            } else {
                closing = false;
            }
        }
    }

    private static void fillPhysical(GuiGraphicsExtractor var0, float var1, float var2, float var3, float var4, int var5) {
        int var6 = Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
        Matrix3x2fStack var7 = var0.pose();
        var7.pushMatrix();
        var7.scale(1.0F / var6, 1.0F / var6);
        var0.fill(Math.round(var1 * var6), Math.round(var2 * var6), Math.round(var3 * var6), Math.round(var4 * var6), var5);
        var7.popMatrix();
    }
}
