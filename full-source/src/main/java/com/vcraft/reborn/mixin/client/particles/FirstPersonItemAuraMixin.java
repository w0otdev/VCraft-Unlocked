package com.vcraft.reborn.mixin.client.particles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vcraft.reborn.client.particles.projectile.ChannelingTrident;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonItemAuraMixin {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void vcraft$beginAura(
        PlayerRenderState var1,
        FirstPersonHandsAndItemsRenderState var2,
        float var3,
        float var4,
        InteractionHand var5,
        float var6,
        ItemStack var7,
        float var8,
        PoseStack var9,
        SubmitNodeCollector var10,
        int var11,
        CallbackInfo var12
    ) {
        LocalPlayer var13 = Minecraft.getInstance().player;
        if (var13 != null) {
            ChannelingTrident.getInstance().beginHeldItemModelAura(var13.getId(), var5, var7, true);
        }
    }

    @Inject(method = "submitArmWithItem", at = @At("RETURN"))
    private void vcraft$endAura(
        PlayerRenderState var1,
        FirstPersonHandsAndItemsRenderState var2,
        float var3,
        float var4,
        InteractionHand var5,
        float var6,
        ItemStack var7,
        float var8,
        PoseStack var9,
        SubmitNodeCollector var10,
        int var11,
        CallbackInfo var12
    ) {
        ChannelingTrident.getInstance().endHeldItemModelAura();
    }
}
