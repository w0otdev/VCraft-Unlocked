package com.vcraft.reborn.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerSkipLevelLoadingScreenMixin {
    @WrapOperation(
        method = "startWaitingForNewLevel",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setScreenAndShow(Lnet/minecraft/client/gui/screens/Screen;)V")
    )
    private void vcraft$skipLoadingScreen(Minecraft var1, Screen var2, Operation<Void> var3) {
        if (!(var2 instanceof LevelLoadingScreen) || var1.gui.screen() != null || var1.player == null) {
            var3.call(var1, var2);
        }
    }
}
