package com.vcraft.reborn.client.animation;

import com.vcraft.reborn.client.performance.Config;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;

public final class TooltipAnimationState {
    public static float tooltipScale = 0.0F;
    public static float lastKnownFadeSeconds = 0.0F;
    public static ItemStack lastStack = ItemStack.EMPTY;
    public static Component lastTooltipText = Component.empty();
    public static int lastTextWidth = 0;
    private static boolean scaleTransformActive = false;

    private TooltipAnimationState() {
    }

    public static void reset() {
        tooltipScale = 0.0F;
        lastKnownFadeSeconds = 0.0F;
        lastTooltipText = Component.empty();
        lastTextWidth = 0;
        lastStack = ItemStack.EMPTY;
        scaleTransformActive = false;
    }

    public static boolean pushScaleTransform(GuiGraphicsExtractor var0, float var1, float var2) {
        if (Config.hotbarTooltipAnimationEnabled() && !scaleTransformActive && !(tooltipScale <= 0.01F) && !(lastKnownFadeSeconds <= 0.0F)) {
            Matrix3x2fStack var3 = var0.pose();
            var3.pushMatrix();
            var3.translate(var1, var2);
            var3.scale(tooltipScale, tooltipScale);
            var3.translate(-var1, -var2);
            scaleTransformActive = true;
            return true;
        } else {
            return false;
        }
    }

    public static void popScaleTransform(GuiGraphicsExtractor var0) {
        if (scaleTransformActive) {
            var0.pose().popMatrix();
            scaleTransformActive = false;
        }
    }
}
