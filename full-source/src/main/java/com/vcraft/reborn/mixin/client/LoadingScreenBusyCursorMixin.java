package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.cursor.VCraftCursorTypes;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LevelLoadingScreen.class, ProgressScreen.class})
public abstract class LoadingScreenBusyCursorMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void vcraft$requestBusyCursor(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        var1.requestCursor(VCraftCursorTypes.BUSY);
    }
}
