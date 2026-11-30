package com.vcraft.reborn.mixin.client.tint;

import com.mojang.blaze3d.platform.NativeImage;
import com.vcraft.reborn.client.rendering.TintOverlay;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(OverlayTexture.class)
public abstract class OverlayTextureTintMixin {
    @Shadow
    @Final
    private DynamicTexture texture;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void vcraft$paintTints(CallbackInfo var1) {
        NativeImage var2 = this.texture.getPixels();
        if (var2 != null) {
            TintOverlay.paint(var2);
            this.texture.upload();
        }
    }
}
