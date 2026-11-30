package com.vcraft.reborn.mixin.client.motion.popup;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.motion.popup.ScreenPopups;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin({InventoryScreen.class, CreativeModeInventoryScreen.class})
public abstract class EffectsListPopupMixin {
    @WrapOperation(
        method = "extractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/EffectsInInventory;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"
        )
    )
    private void vcraft$popupEffects(EffectsInInventory var1, GuiGraphicsExtractor var2, int var3, int var4, Operation<Void> var5) {
        ScreenPopups.drawEffects((AbstractContainerScreen<?>)this, var2, var3, var4, (var3x, var4x) -> var5.call(var1, var2, var3x, var4x));
    }
}
