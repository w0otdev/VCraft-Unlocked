package com.vcraft.reborn.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.vcraft.reborn.client.cursor.VCraftSoftwareCursorRenderer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Gui.class, priority = 100)
public abstract class GameRendererCursorMixin {
    @Inject(
        method = "extractRenderState",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;applyCursor(Lcom/mojang/blaze3d/platform/Window;)V")
    )
    private void vcraft$renderSoftwareCursor(
        DeltaTracker var1,
        boolean var2,
        boolean var3,
        CallbackInfo var4,
        @Local(ordinal = 0) GuiGraphicsExtractor var5,
        @Local(ordinal = 0) int var6,
        @Local(ordinal = 1) int var7
    ) {
        VCraftSoftwareCursorRenderer.extractRenderState(var5, var6, var7);
    }
}
