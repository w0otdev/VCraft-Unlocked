package com.vcraft.reborn.mixin.client.flatproj;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.vcraft.reborn.client.flatproj.FlatProjectileSettings;
import com.vcraft.reborn.client.flatproj.FlatSprites;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.entity.layers.StuckInBodyLayer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(StuckInBodyLayer.class)
public abstract class StuckArrowLayerFlatMixin {
    @WrapOperation(
        method = "submitStuckItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/resources/Identifier;III)V"
        )
    )
    private void vcraft$flatproj$stuckArrow(
        SubmitNodeCollector var1, Model<?> var2, Object var3, PoseStack var4, Identifier var5, int var6, int var7, int var8, Operation<Void> var9
    ) {
        if (this instanceof ArrowLayer && var8 == 0 && FlatProjectileSettings.arrows.getAsBoolean()) {
            FlatSprites.submitStuckArrow(var4, var1, var6, var8);
        } else {
            var9.call(var1, var2, var3, var4, var5, var6, var7, var8);
        }
    }
}
