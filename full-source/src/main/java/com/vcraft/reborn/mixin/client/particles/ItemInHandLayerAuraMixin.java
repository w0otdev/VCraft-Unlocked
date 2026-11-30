package com.vcraft.reborn.mixin.client.particles;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.vcraft.reborn.client.particles.projectile.ChannelingTrident;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerAuraMixin {
    @WrapOperation(
        method = "submitArmWithItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"
        )
    )
    private void vcraft$auraAroundItem(
        ItemStackRenderState var1,
        PoseStack var2,
        SubmitNodeCollector var3,
        int var4,
        int var5,
        int var6,
        Operation<Void> var7,
        ArmedEntityRenderState var8,
        ItemStackRenderState var9,
        ItemStack var10,
        HumanoidArm var11
    ) {
        if (!(var8 instanceof AvatarRenderState var12)) {
            var7.call(var1, var2, var3, var4, var5, var6);
        } else {
            InteractionHand var13 = var11 == var12.mainArm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            ChannelingTrident var14 = ChannelingTrident.getInstance();
            var14.beginHeldItemModelAura(var12.id, var13, var10, false);

            try {
                var7.call(var1, var2, var3, var4, var5, var6);
            } finally {
                var14.endHeldItemModelAura();
            }
        }
    }
}
