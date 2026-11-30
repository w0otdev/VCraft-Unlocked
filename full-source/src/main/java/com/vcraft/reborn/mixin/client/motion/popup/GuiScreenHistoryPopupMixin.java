package com.vcraft.reborn.mixin.client.motion.popup;

import com.vcraft.reborn.client.motion.popup.ScreenPopups;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(Gui.class)
public abstract class GuiScreenHistoryPopupMixin {
    @Shadow
    private Screen screen;

    @Inject(method = "setScreen", at = @At("HEAD"))
    private void vcraft$rememberOutgoingScreen(Screen var1, CallbackInfo var2) {
        ScreenPopups.screenChanging(this.screen);
    }
}
