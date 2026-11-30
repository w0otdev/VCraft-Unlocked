package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.hud.util.CpsTracker;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(MouseHandler.class)
public abstract class MouseHandlerCpsMixin {
    @Inject(method = "onButton", at = @At("HEAD"))
    private void vcraft$countClick(long var1, MouseButtonInfo var3, int var4, CallbackInfo var5) {
        if (var4 == 1) {
            CpsTracker.recordMousePress(var3.button());
        }
    }
}
