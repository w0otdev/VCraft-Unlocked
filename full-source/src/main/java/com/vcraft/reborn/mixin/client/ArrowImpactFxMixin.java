package com.vcraft.reborn.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.particles.combat.HitSparks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(AbstractArrow.class)
public abstract class ArrowImpactFxMixin {
    @Inject(method = "onHitBlock", at = @At("HEAD"))
    private void vcraft$blockSparks(BlockHitResult var1, CallbackInfo var2) {
        AbstractArrow var3 = (AbstractArrow)this;
        if (var3.level().isClientSide()) {
            Vec3 var4 = Vec3.atLowerCornerOf(var1.getDirection().getUnitVec3i());
            HitSparks.arrowImpact(var3, var1.getLocation(), var4);
        }
    }

    @WrapOperation(
        method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V")
    )
    private void vcraft$quietCritTrail(
        Level var1, ParticleOptions var2, double var3, double var5, double var7, double var9, double var11, double var13, Operation<Void> var15
    ) {
        if (var2 != ParticleTypes.CRIT || !HitSparks.enabled()) {
            var15.call(var1, var2, var3, var5, var7, var9, var11, var13);
        }
    }
}
