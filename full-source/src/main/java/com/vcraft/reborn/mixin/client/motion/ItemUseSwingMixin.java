package com.vcraft.reborn.mixin.client.motion;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class ItemUseSwingMixin {
    @Shadow
    private void applyItemArmAttackTransform(PoseStack var1, HumanoidArm var2, float var3) {
        throw new AssertionError();
    }

    @WrapOperation(
        method = "submitArmWithItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;applyItemArmTransform(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/entity/HumanoidArm;F)V"
        )
    )
    private void vcraft$swingWhileUsing(
        FirstPersonHandsAndItemsRenderer var1,
        PoseStack var2,
        HumanoidArm var3,
        float var4,
        Operation<Void> var5,
        @Local(argsOnly = true) InteractionHand var6,
        @Local(argsOnly = true, ordinal = 2) float var7,
        @Local(argsOnly = true) ItemStack var8
    ) {
        var5.call(var1, var2, var3, var4);
        LocalPlayer var9 = Minecraft.getInstance().player;
        if (var9 != null
            && var9.isUsingItem()
            && var9.getUseItemRemainingTicks() > 0
            && var9.getUsedItemHand() == var6
            && !var8.is(Items.CROSSBOW)
            && !var8.is(Items.TRIDENT)) {
            this.applyItemArmAttackTransform(var2, var3, var7);
        }
    }
}
