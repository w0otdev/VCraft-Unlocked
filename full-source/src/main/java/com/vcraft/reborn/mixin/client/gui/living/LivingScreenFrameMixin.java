package com.vcraft.reborn.mixin.client.gui.living;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.gui.living.LivingGui;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(Screen.class)
public abstract class LivingScreenFrameMixin {
    @Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("HEAD"))
    private void vcraft$livingBeginFrame(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        if (this instanceof AbstractContainerScreen var6) {
            LivingGui.beginFrame(var6);
        }
    }

    @WrapOperation(
        method = "extractRenderStateWithTooltipAndSubtitles",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V")
    )
    private void vcraft$livingBackground(Screen var1, GuiGraphicsExtractor var2, int var3, int var4, float var5, Operation<Void> var6) {
        if (!(var1 instanceof AbstractContainerScreen var7)) {
            var6.call(var1, var2, var3, var4, var5);
        } else {
            boolean var8 = LivingGui.pushBackgroundTransform(var7, var2);

            try {
                var6.call(var1, var2, var3, var4, var5);
            } finally {
                LivingGui.popBackgroundTransform(var7, var2, var8);
            }
        }
    }

    @WrapOperation(
        method = "extractRenderStateWithTooltipAndSubtitles",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V")
    )
    private void vcraft$livingForeground(Screen var1, GuiGraphicsExtractor var2, int var3, int var4, float var5, Operation<Void> var6) {
        var6.call(var1, var2, var3, var4, var5);
        if (var1 instanceof AbstractContainerScreen var7) {
            LivingGui.endFrame(var7, var2);
        }
    }

    @Inject(method = "extractBackground", at = @At("HEAD"))
    private void vcraft$livingShieldBackdrop(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        if (this instanceof AbstractContainerScreen var6) {
            LivingGui.shieldBackdrop(var6, var1);
        }
    }

    @Inject(method = "extractBackground", at = @At("RETURN"))
    private void vcraft$livingUnshieldBackdrop(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        if (this instanceof AbstractContainerScreen var6) {
            LivingGui.unshieldBackdrop(var6, var1);
        }
    }
}
