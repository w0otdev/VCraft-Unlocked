package com.vcraft.reborn.mixin.client.flatproj;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.vcraft.reborn.client.flatproj.FlatSprites;
import com.vcraft.reborn.client.flatproj.access.FlatStateAccess;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.FireworkEntityRenderer;
import net.minecraft.client.renderer.entity.state.FireworkRocketRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FireworkEntityRenderer.class)
public abstract class FireworkRendererFlatMixin {
    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/projectile/FireworkRocketEntity;Lnet/minecraft/client/renderer/entity/state/FireworkRocketRenderState;F)V",
        at = @At("TAIL")
    )
    private void vcraft$flatproj$extract(FireworkRocketEntity var1, FireworkRocketRenderState var2, float var3, CallbackInfo var4) {
        FlatSprites.extractFirework(var1, var2, var3);
    }

    @WrapOperation(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/FireworkRocketRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;rotate(Lorg/joml/Quaternionfc;)V")
    )
    private void vcraft$flatproj$skipRotation(PoseStack var1, Quaternionfc var2, Operation<Void> var3, @Local(argsOnly = true) FireworkRocketRenderState var4) {
        if (!((FlatStateAccess)var4).vcraft$flat()) {
            var3.call(var1, var2);
        }
    }

    @WrapOperation(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/FireworkRocketRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"
        )
    )
    private void vcraft$flatproj$submitItem(
        ItemStackRenderState var1,
        PoseStack var2,
        SubmitNodeCollector var3,
        int var4,
        int var5,
        int var6,
        Operation<Void> var7,
        @Local(argsOnly = true) FireworkRocketRenderState var8
    ) {
        if (!((FlatStateAccess)var8).vcraft$flat()) {
            var7.call(var1, var2, var3, var4, var5, var6);
        } else {
            var2.pushPose();
            FlatSprites.applyFireworkTransform(var8, var2);
            var7.call(var1, var2, var3, var4, var5, var6);
            var2.popPose();
        }
    }
}
