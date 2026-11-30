package com.vcraft.reborn.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vcraft.reborn.client.hud.overlay.FireOverlayHudRenderer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererFireOverlayMixin {
    @Inject(method = "submitFire", at = @At("HEAD"), cancellable = true)
    private static void vcraft$hideVanillaFire(PoseStack var0, SubmitNodeCollector var1, TextureAtlasSprite var2, CallbackInfo var3) {
        if (FireOverlayHudRenderer.enabled()) {
            var3.cancel();
        }
    }
}
