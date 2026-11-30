package com.vcraft.reborn.mixin.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.vcraft.reborn.client.itemphysic.ItemPhysics;
import com.vcraft.reborn.client.itemphysic.ItemPhysicsState;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererPhysicsMixin {
    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V",
        at = @At("TAIL")
    )
    private void vcraft$extractPhysics(ItemEntity var1, ItemEntityRenderState var2, float var3, CallbackInfo var4) {
        ItemPhysics.extract(var1, var2);
    }

    @WrapOperation(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V")
    )
    private void vcraft$physicsPose(
        PoseStack var1, float var2, float var3, float var4, Operation<Void> var5, @Local(argsOnly = true) ItemEntityRenderState var6
    ) {
        ItemPhysicsState var7 = (ItemPhysicsState)var6.getData(ItemPhysics.POSE);
        if (var7 == null) {
            var5.call(var1, var2, var3, var4);
        } else {
            ItemPhysics.apply(var1, var7);
        }
    }

    @WrapWithCondition(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;rotate(Lcom/mojang/math/Axis;F)V")
    )
    private boolean vcraft$keepVanillaSpin(PoseStack var1, Axis var2, float var3, @Local(argsOnly = true) ItemEntityRenderState var4) {
        return var4.getData(ItemPhysics.POSE) == null;
    }
}
