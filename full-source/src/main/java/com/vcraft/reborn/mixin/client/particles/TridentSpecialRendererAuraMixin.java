package com.vcraft.reborn.mixin.client.particles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vcraft.reborn.client.particles.projectile.ChannelingTrident;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.TridentSpecialRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(TridentSpecialRenderer.class)
public abstract class TridentSpecialRendererAuraMixin {
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IIZI)V", at = @At("HEAD"))
    private void vcraft$aura(PoseStack var1, SubmitNodeCollector var2, int var3, int var4, boolean var5, int var6, CallbackInfo var7) {
        ChannelingTrident.getInstance().submitHeldItemModelAura(var1, var2);
    }
}
