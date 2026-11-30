package com.vcraft.reborn.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.visuality.event.CirclesOnWaterEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientLevel.class)
public class WeatherRainParticleMixin {
    @WrapOperation(
        method = "tickWeatherEffects",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V")
    )
    private void vcraft$cancelVanillaRainSplashParticle(
        ClientLevel var1, ParticleOptions var2, double var3, double var5, double var7, double var9, double var11, double var13, Operation<Void> var15
    ) {
        if (var2.getType() != ParticleTypes.RAIN || !CirclesOnWaterEvent.trySpawnFromRainSplash(var1, var3, var5, var7)) {
            var15.call(var1, var2, var3, var5, var7, var9, var11, var13);
        }
    }
}
