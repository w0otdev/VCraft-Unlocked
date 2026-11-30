package com.vcraft.reborn.mixin.client.motion;

import com.vcraft.reborn.client.motion.projectile.ProjectileTumble;
import com.vcraft.reborn.client.particles.projectile.EnderPearlBlink;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ThrowableProjectile.class)
public abstract class ThrowableTumbleTickMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void vcraft$tumbleTick(CallbackInfo var1) {
        ThrowableProjectile var2 = (ThrowableProjectile)this;
        if (var2.level().isClientSide()) {
            if (ProjectileTumble.enabled() && ProjectileTumble.spins(var2)) {
                ProjectileTumble.getInstance().tick(var2);
            }

            if (var2 instanceof ThrownEnderpearl var3) {
                EnderPearlBlink.getInstance().onEnderPearlTick(var3);
            }
        }
    }
}
