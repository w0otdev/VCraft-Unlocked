package com.vcraft.reborn.mixin.client.flatproj;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.vcraft.reborn.client.flatproj.access.FlatStateAccess;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.ThrownTridentRenderState;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityFlameSheetFlatMixin {
    @WrapOperation(
        method = "submit",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitFlame(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lorg/joml/Quaternionf;)V"
        )
    )
    private void vcraft$flatproj$flameSheet(SubmitNodeCollector var1, PoseStack var2, EntityRenderState var3, Quaternionf var4, Operation<Void> var5) {
        boolean var6 = (var3 instanceof ArrowRenderState || var3 instanceof ThrownTridentRenderState) && ((FlatStateAccess)var3).vcraft$flat();
        if (!var6) {
            var5.call(var1, var2, var3, var4);
        }
    }
}
