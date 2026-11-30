package com.vcraft.reborn.mixin.client.motion.popup;

import com.vcraft.reborn.client.motion.popup.ScreenPopups;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(AbstractContainerScreen.class)
public abstract class ContainerContentsPopupMixin {
    @Unique
    private AbstractContainerScreen<?> vcraft$self() {
        return (AbstractContainerScreen<?>)this;
    }

    @Inject(method = "extractContents", at = @At("HEAD"))
    private void vcraft$popupContentsStart(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        ScreenPopups.beginContents(this.vcraft$self(), var1);
    }

    @Inject(method = "extractContents", at = @At("RETURN"))
    private void vcraft$popupContentsEnd(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        ScreenPopups.endContents(this.vcraft$self(), var1);
    }

    @ModifyArg(
        method = "extractContents",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"),
        index = 1
    )
    private int vcraft$popupWidgetMouse(int var1) {
        return ScreenPopups.widgetMouseX(this.vcraft$self(), var1);
    }
}
