package com.vcraft.reborn.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.ServerReconfigScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(Screen.class)
public abstract class ServerReconfigScreenHideRenderMixin {
    @Unique
    private static final long VCRAFT$SHOW_AFTER_NANOS = 3000000000L;
    @Unique
    private long vcraft$firstDrawNanos;

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void vcraft$hideReconfigScreen(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        if (this instanceof ServerReconfigScreen) {
            long var6 = System.nanoTime();
            if (this.vcraft$firstDrawNanos == 0L) {
                this.vcraft$firstDrawNanos = var6;
            }

            if (var6 - this.vcraft$firstDrawNanos < 3000000000L) {
                var5.cancel();
            }
        }
    }
}
