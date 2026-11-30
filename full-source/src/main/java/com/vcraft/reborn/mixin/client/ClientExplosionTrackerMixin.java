package com.vcraft.reborn.mixin.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.vcraft.reborn.client.render.ExplosionVisuals;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientExplosionTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(ClientExplosionTracker.class)
public abstract class ClientExplosionTrackerMixin {
    @WrapWithCondition(
        method = "addParticle",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V")
    )
    private boolean vcraft$filterDebrisPuffs(
        ClientLevel var1, ParticleOptions var2, double var3, double var5, double var7, double var9, double var11, double var13
    ) {
        return ExplosionVisuals.keepDebrisPuff(var2);
    }
}
