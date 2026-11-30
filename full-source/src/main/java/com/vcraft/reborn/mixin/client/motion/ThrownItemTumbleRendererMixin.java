package com.vcraft.reborn.mixin.client.motion;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vcraft.reborn.client.motion.projectile.ProjectileTumble;
import com.vcraft.reborn.client.motion.projectile.ThrownTumbleState;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ThrownItemRenderer.class)
public abstract class ThrownItemTumbleRendererMixin {
    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/ThrownItemRenderState;F)V",
        at = @At("TAIL")
    )
    private void vcraft$tumbleExtract(Entity var1, ThrownItemRenderState var2, float var3, CallbackInfo var4) {
        boolean var5 = ProjectileTumble.enabled() && ProjectileTumble.spins(var1);
        ((ThrownTumbleState)var2).vcraft$setTumble(var1.getId(), var5, var3);
    }

    @Inject(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/ThrownItemRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At("HEAD")
    )
    private void vcraft$tumbleSubmitStart(ThrownItemRenderState var1, PoseStack var2, SubmitNodeCollector var3, CameraRenderState var4, CallbackInfo var5) {
        ThrownTumbleState var6 = (ThrownTumbleState)var1;
        ProjectileTumble.getInstance().beginRender(var6.vcraft$tumbleEntityId(), var6.vcraft$tumbleAnimated(), var6.vcraft$tumblePartialTick());
    }

    @Inject(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/ThrownItemRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At("RETURN")
    )
    private void vcraft$tumbleSubmitEnd(ThrownItemRenderState var1, PoseStack var2, SubmitNodeCollector var3, CameraRenderState var4, CallbackInfo var5) {
        ProjectileTumble.getInstance().endRender();
    }
}
