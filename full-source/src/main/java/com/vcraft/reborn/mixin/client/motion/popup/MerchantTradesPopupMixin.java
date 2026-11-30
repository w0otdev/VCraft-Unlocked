package com.vcraft.reborn.mixin.client.motion.popup;

import com.vcraft.reborn.client.motion.popup.ScreenPopups;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(MerchantScreen.class)
public abstract class MerchantTradesPopupMixin {
    @Unique
    private AbstractContainerScreen<?> vcraft$self() {
        return (AbstractContainerScreen<?>)this;
    }

    @Inject(
        method = "extractContents",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractContents(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
            shift = Shift.AFTER
        )
    )
    private void vcraft$popupTradesStart(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        ScreenPopups.merchantListStart(this.vcraft$self(), var1);
    }

    @Inject(
        method = "extractContents",
        at = @At(
            value = "FIELD",
            opcode = 180,
            target = "Lnet/minecraft/client/gui/screens/inventory/MerchantScreen;tradeOfferButtons:[Lnet/minecraft/client/gui/screens/inventory/MerchantScreen$TradeOfferButton;"
        )
    )
    private void vcraft$popupTradesBeforeTooltips(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        ScreenPopups.merchantListEnd(this.vcraft$self(), var1);
    }

    @Inject(method = "extractContents", at = @At("RETURN"))
    private void vcraft$popupTradesEnd(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        ScreenPopups.merchantListEnd(this.vcraft$self(), var1);
    }
}
