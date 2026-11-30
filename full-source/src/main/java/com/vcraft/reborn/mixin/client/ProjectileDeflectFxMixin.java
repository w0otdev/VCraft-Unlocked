package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.particles.combat.HitSparks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(Projectile.class)
public abstract class ProjectileDeflectFxMixin {
    @Inject(method = "deflect", at = @At("RETURN"))
    private void vcraft$deflectSparks(
        ProjectileDeflection var1, Entity var2, EntityReference<Entity> var3, boolean var4, Vec3 var5, CallbackInfoReturnable<Boolean> var6
    ) {
        Projectile var7 = (Projectile)this;
        if (var6.getReturnValueZ() && var7.level().isClientSide() && var7 instanceof AbstractArrow) {
            HitSparks.impact(var7.position(), var7.getDeltaMovement());
        }
    }
}
