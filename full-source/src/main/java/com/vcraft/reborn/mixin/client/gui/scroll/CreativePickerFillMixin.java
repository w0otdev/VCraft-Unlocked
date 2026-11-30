package com.vcraft.reborn.mixin.client.gui.scroll;

import com.vcraft.reborn.client.gui.scroll.CreativeGlide;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.ItemPickerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ItemPickerMenu.class)
public abstract class CreativePickerFillMixin {
    @Shadow
    protected abstract int getRowIndexForScroll(float var1);

    @Inject(method = "scrollTo", at = @At("HEAD"))
    private void vcraft$noteFilledRow(float var1, CallbackInfo var2) {
        CreativeGlide.noteFill(this, this.getRowIndexForScroll(var1));
    }
}
