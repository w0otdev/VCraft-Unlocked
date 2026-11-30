package com.vcraft.reborn.mixin.client.motion.popup;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(InventoryScreen.class)
public abstract class InventoryMousePopupMixin {
    @Shadow
    private float xMouse;
    @Shadow
    private float yMouse;

    @Inject(method = "extractBackground", at = @At("HEAD"))
    private void vcraft$previewMouse(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        this.xMouse = var2;
        this.yMouse = var3;
    }
}
