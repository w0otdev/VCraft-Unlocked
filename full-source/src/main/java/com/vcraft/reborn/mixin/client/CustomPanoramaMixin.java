package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.tweak.CustomPanoramaRenderer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractCommandBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.BookSignScreen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.gui.screens.inventory.JigsawBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.StructureBlockEditScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(Screen.class)
public abstract class CustomPanoramaMixin {
    @Inject(method = "extractPanorama", at = @At("HEAD"), cancellable = true)
    private void vcraft$customBackground(GuiGraphicsExtractor var1, float var2, CallbackInfo var3) {
        if (this instanceof TitleScreen var5 && Config.customMenuBackgroundEnabled() && CustomPanoramaRenderer.getInstance().render(var5, var1)) {
            var3.cancel();
        }
    }

    @Inject(method = "extractTransparentBackground", at = @At("HEAD"), cancellable = true)
    private void vcraft$noInWorldDim(GuiGraphicsExtractor var1, CallbackInfo var2) {
        CustomPanoramaMixin var3 = this;
        if (var3 instanceof AbstractContainerScreen
            || var3 instanceof AbstractSignEditScreen
            || var3 instanceof AbstractCommandBlockEditScreen
            || var3 instanceof BookEditScreen
            || var3 instanceof BookSignScreen
            || var3 instanceof BookViewScreen
            || var3 instanceof JigsawBlockEditScreen
            || var3 instanceof StructureBlockEditScreen) {
            var2.cancel();
        }
    }
}
