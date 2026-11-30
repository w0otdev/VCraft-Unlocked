package com.vcraft.reborn.mixin.client.visuality;

import com.vcraft.reborn.client.visuality.VisualityClient;
import com.vcraft.reborn.client.visuality.util.BiomeWaterParticleColor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class ParticleEngineBubbleColorMixin {
    @Shadow
    protected ClientLevel level;

    @Inject(method = "createParticle", at = @At("RETURN"))
    private void vcraft$visuality$applyBiomeWaterColor(
        ParticleOptions var1, double var2, double var4, double var6, double var8, double var10, double var12, CallbackInfoReturnable<Particle> var14
    ) {
        Particle var15 = (Particle)var14.getReturnValue();
        if (VisualityClient.biomeColoredBubbles() && var15 instanceof SingleQuadParticle var16) {
            ParticleType var17 = var1.getType();
            if (var17 == ParticleTypes.SPLASH || isBubbleParticle(var17)) {
                BiomeWaterParticleColor.applyExact(var16, this.level, var2, var4, var6);
            }
        }
    }

    private static boolean isBubbleParticle(ParticleType<?> var0) {
        return var0 == ParticleTypes.BUBBLE || var0 == ParticleTypes.BUBBLE_POP || var0 == ParticleTypes.BUBBLE_COLUMN_UP || var0 == ParticleTypes.CURRENT_DOWN;
    }
}
