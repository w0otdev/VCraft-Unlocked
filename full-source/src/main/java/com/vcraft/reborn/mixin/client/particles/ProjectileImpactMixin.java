package com.vcraft.reborn.mixin.client.particles;

import com.vcraft.reborn.client.particles.projectile.EnderPearlBlink;
import com.vcraft.reborn.client.particles.projectile.ProjectileSplats;
import com.vcraft.reborn.client.particles.projectile.SplashPotionSplat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(Projectile.class)
public abstract class ProjectileImpactMixin {
    @Inject(method = "onHit", at = @At("HEAD"))
    private void vcraft$impact(HitResult var1, CallbackInfo var2) {
        Projectile var3 = (Projectile)this;
        if (var3.level().isClientSide()) {
            if (var3 instanceof ThrownEnderpearl var4) {
                EnderPearlBlink.getInstance().onEnderPearlImpact(var4, var1.getLocation());
            } else if (var3 instanceof AbstractThrownPotion var5) {
                SplashPotionSplat.getInstance().onPotionImpact(var5, var1);
            } else if (var3 instanceof Snowball || var3 instanceof ThrownEgg) {
                ProjectileSplats.getInstance().onImpact(var3, var1);
            }
        }
    }
}
