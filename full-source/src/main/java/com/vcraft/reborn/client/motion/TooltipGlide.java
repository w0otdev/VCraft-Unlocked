package com.vcraft.reborn.client.motion;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public final class TooltipGlide {
    private static final long GLIDE_MS = 220L;
    private static final long FRESH_GAP_MS = 100L;
    @Nullable
    private static ItemStack pending;
    private static ItemStack shown = ItemStack.EMPTY;
    private static boolean drawnBefore;
    private static long lastDrawMs;
    private static float drawnX;
    private static float drawnY;
    private static boolean gliding;
    private static long glideStartMs;
    private static float glideFromX;
    private static float glideFromY;
    private static boolean pushed;

    private TooltipGlide() {
    }

    public static void request(ItemStack var0) {
        pending = var0;
    }

    public static void beginTooltip(GuiGraphicsExtractor var0, int var1, int var2) {
        pushed = false;
        ItemStack var6 = pending;
        if (var6 != null) {
            long var7 = MotionClock.now();
            boolean var5 = !drawnBefore || var7 - lastDrawMs > 100L;
            if (var5) {
                gliding = false;
                shown = var6.copy();
            } else if (!ItemStack.matches(var6, shown)) {
                gliding = true;
                glideStartMs = var7;
                glideFromX = drawnX;
                glideFromY = drawnY;
                shown = var6.copy();
            }

            float var10 = var1;
            float var11 = var2;
            if (gliding) {
                float var4 = (float)(var7 - glideStartMs) / 220.0F;
                if (var4 >= 1.0F) {
                    gliding = false;
                } else {
                    float var3 = Ease.outCubic(var4);
                    var10 = glideFromX + (var1 - glideFromX) * var3;
                    var11 = glideFromY + (var2 - glideFromY) * var3;
                }
            }

            drawnX = var10;
            drawnY = var11;
            lastDrawMs = var7;
            drawnBefore = true;
            float var13 = var10 - var1;
            float var12 = var11 - var2;
            if (Math.abs(var13) >= 0.01F || Math.abs(var12) >= 0.01F) {
                var0.pose().pushMatrix();
                var0.pose().translate(var13, var12);
                pushed = true;
            }
        }
    }

    public static void endTooltip(GuiGraphicsExtractor var0) {
        if (pushed) {
            pushed = false;
            var0.pose().popMatrix();
        }

        pending = null;
    }

    public static void endFrame() {
        pending = null;
    }

    public static void reset() {
        pending = null;
        shown = ItemStack.EMPTY;
        drawnBefore = false;
        gliding = false;
        pushed = false;
    }
}
