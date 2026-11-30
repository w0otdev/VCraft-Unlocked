package com.vcraft.reborn.mixin.client.particles;

import com.vcraft.reborn.client.particles.entity.EnderDragonBreath;
import com.vcraft.reborn.client.particles.world.WindChargeGust;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(ParticleEngine.class)
public abstract class ParticleEngineReplaceMixin {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void vcraft$replace(
        ParticleOptions var1, double var2, double var4, double var6, double var8, double var10, double var12, CallbackInfoReturnable<Particle> var14
    ) {
        ParticleType var15 = var1.getType();
        if (var15 == ParticleTypes.DRAGON_BREATH || var15 == ParticleTypes.GUST || var15 == ParticleTypes.SMALL_GUST) {
            if (Minecraft.getInstance().isSameThread()) {
                if (var15 == ParticleTypes.DRAGON_BREATH) {
                    EnderDragonBreath var16 = EnderDragonBreath.getInstance();
                    if (!var16.enabled()) {
                        return;
                    }

                    var16.spawn(var2, var4, var6, var8, var10, var12);
                } else {
                    WindChargeGust var17 = WindChargeGust.getInstance();
                    if (!var17.enabled()) {
                        return;
                    }

                    var17.spawn(var2, var4, var6, var15 == ParticleTypes.SMALL_GUST);
                }

                var14.setReturnValue(null);
            }
        }
    }
}
