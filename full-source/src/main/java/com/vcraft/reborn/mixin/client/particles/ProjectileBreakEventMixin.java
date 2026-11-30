package com.vcraft.reborn.mixin.client.particles;

import com.vcraft.reborn.client.particles.projectile.ProjectileSplats;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({Snowball.class, ThrownEgg.class})
public abstract class ProjectileBreakEventMixin {
    @Inject(method = "handleEntityEvent", at = @At("HEAD"))
    private void vcraft$splat(byte var1, CallbackInfo var2) {
        if (var1 == 3) {
            ProjectileSplats.getInstance().onBreakEvent((Projectile)this);
        }
    }
}
