package com.vcraft.reborn.mixin.client.tint;

import com.vcraft.reborn.client.particles.entity.BurningFireDust;
import com.vcraft.reborn.client.rendering.BurningEntityTint;
import com.vcraft.reborn.client.rendering.HitFlash;
import com.vcraft.reborn.client.rendering.TintOverlay;
import com.vcraft.reborn.client.rendering.access.EntityTintState;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererTintMixin {
    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
        at = @At("TAIL")
    )
    private void vcraft$sampleTint(LivingEntity var1, LivingEntityRenderState var2, float var3, CallbackInfo var4) {
        EntityTintState var5 = (EntityTintState)var2;
        var5.vcraft$setHitProgress(HitFlash.progress(var1));
        var5.vcraft$setBurn(BurningEntityTint.pulse(var1, var3), BurningEntityTint.variant(var1.getUUID()));
        BurningFireDust.getInstance().onFireLayerRendered(var1, var2.displayFireAnimation);
    }

    @Inject(method = "getOverlayCoords", at = @At("HEAD"), cancellable = true)
    private static void vcraft$tintCell(LivingEntityRenderState var0, float var1, CallbackInfoReturnable<Integer> var2) {
        EntityTintState var3 = (EntityTintState)var0;
        var2.setReturnValue(TintOverlay.livingCoords(var0, var1, var3.vcraft$hitProgress(), var3.vcraft$burnPulse(), var3.vcraft$burnVariant()));
    }
}
