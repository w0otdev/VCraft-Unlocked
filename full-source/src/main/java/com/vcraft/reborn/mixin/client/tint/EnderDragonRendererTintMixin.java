package com.vcraft.reborn.mixin.client.tint;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.vcraft.reborn.client.rendering.HitFlash;
import com.vcraft.reborn.client.rendering.TintOverlay;
import com.vcraft.reborn.client.rendering.access.DragonTintState;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.client.renderer.entity.state.EnderDragonRenderState;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(EnderDragonRenderer.class)
public abstract class EnderDragonRendererTintMixin {
    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/boss/enderdragon/EnderDragon;Lnet/minecraft/client/renderer/entity/state/EnderDragonRenderState;F)V",
        at = @At("TAIL")
    )
    private void vcraft$sampleDragonFlash(EnderDragon var1, EnderDragonRenderState var2, float var3, CallbackInfo var4) {
        ((DragonTintState)var2).vcraft$setHitProgress(HitFlash.progress(var1));
    }

    @ModifyExpressionValue(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/EnderDragonRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/OverlayTexture;pack(FZ)I")
    )
    private int vcraft$dragonFlashCell(int var1, @Local(argsOnly = true) EnderDragonRenderState var2) {
        return TintOverlay.dragonCoords(var1, var2.hasRedOverlay, ((DragonTintState)var2).vcraft$hitProgress());
    }
}
