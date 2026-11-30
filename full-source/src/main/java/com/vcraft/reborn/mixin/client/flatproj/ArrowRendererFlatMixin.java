package com.vcraft.reborn.mixin.client.flatproj;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.vcraft.reborn.client.flatproj.FlatSprites;
import com.vcraft.reborn.client.flatproj.access.FlatStateAccess;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArrowRenderer.class)
public abstract class ArrowRendererFlatMixin {
    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/projectile/arrow/AbstractArrow;Lnet/minecraft/client/renderer/entity/state/ArrowRenderState;F)V",
        at = @At("TAIL")
    )
    private void vcraft$flatproj$extract(AbstractArrow var1, ArrowRenderState var2, float var3, CallbackInfo var4) {
        FlatSprites.extractArrow(var1, var2, var3);
    }

    @WrapOperation(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/ArrowRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/resources/Identifier;III)V"
        )
    )
    private void vcraft$flatproj$submit(
        SubmitNodeCollector var1,
        Model<?> var2,
        Object var3,
        PoseStack var4,
        Identifier var5,
        int var6,
        int var7,
        int var8,
        Operation<Void> var9,
        @Local(argsOnly = true) ArrowRenderState var10
    ) {
        if (((FlatStateAccess)var10).vcraft$flat()) {
            FlatSprites.submitArrow(var10, var4, var1, var6, var8);
        } else {
            var9.call(var1, var2, var3, var4, var5, var6, var7, var8);
        }
    }
}
