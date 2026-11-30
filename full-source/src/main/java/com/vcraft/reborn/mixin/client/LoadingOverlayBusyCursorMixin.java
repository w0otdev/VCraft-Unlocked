package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.cursor.VCraftCursorTypes;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.server.packs.resources.ReloadInstance;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayBusyCursorMixin {
    @Shadow
    @Final
    private ReloadInstance reload;

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void vcraft$requestBusyCursor(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        if (!this.reload.isDone()) {
            var1.requestCursor(VCraftCursorTypes.BUSY);
        }
    }
}
