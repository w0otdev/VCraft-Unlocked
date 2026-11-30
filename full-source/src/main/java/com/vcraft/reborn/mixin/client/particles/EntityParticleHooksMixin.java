package com.vcraft.reborn.mixin.client.particles;

import com.vcraft.reborn.client.particles.player.PlayerDust;
import com.vcraft.reborn.client.particles.world.LavaSplash;
import com.vcraft.reborn.client.particles.world.WaterSplash;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(Entity.class)
public abstract class EntityParticleHooksMixin {
    @Inject(method = "doWaterSplashEffect", at = @At("HEAD"))
    private void vcraft$waterSplash(CallbackInfo var1) {
        WaterSplash.getInstance().onEntityWaterImpact((Entity)this);
    }

    @Inject(method = "lavaHurt", at = @At("HEAD"))
    private void vcraft$lavaSplash(CallbackInfo var1) {
        LavaSplash.getInstance().onEntityLavaContact((Entity)this);
    }

    @Inject(method = "spawnSprintParticle", at = @At("HEAD"), cancellable = true)
    private void vcraft$sprintParticle(CallbackInfo var1) {
        if (this instanceof AbstractClientPlayer && PlayerDust.replacesSprintParticles()) {
            var1.cancel();
        }
    }
}
