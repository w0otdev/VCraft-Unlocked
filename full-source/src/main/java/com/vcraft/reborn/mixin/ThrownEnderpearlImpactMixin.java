package com.vcraft.reborn.mixin;

import com.vcraft.reborn.hook.DamageVignetteHookBridge;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownEnderpearl.class)
public abstract class ThrownEnderpearlImpactMixin {
    @Inject(method = "onHit", at = @At("TAIL"))
    private void vcraft$reportImpact(HitResult var1, CallbackInfo var2) {
        DamageVignetteHookBridge.triggerEnderPearlImpact(((ThrownEnderpearl)this).getOwner());
    }
}
