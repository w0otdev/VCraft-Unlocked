package com.vcraft.reborn.mixin.client.visuality;

import com.vcraft.reborn.client.visuality.VisualityClient;
import com.vcraft.reborn.client.visuality.util.BiomeWaterParticleColor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BubbleColumnUpParticle;
import net.minecraft.client.particle.BubbleParticle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.WaterCurrentDownParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({BubbleParticle.class, BubbleColumnUpParticle.class, WaterCurrentDownParticle.class})
public abstract class BubbleParticleBiomeColorMixin extends SingleQuadParticle {
    protected BubbleParticleBiomeColorMixin(ClientLevel var1, double var2, double var4, double var6, TextureAtlasSprite var8) {
        super(var1, var2, var4, var6, var8);
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void vcraft$visuality$applyBiomeWaterColor(CallbackInfo var1) {
        if (VisualityClient.biomeColoredBubbles()) {
            BiomeWaterParticleColor.applyExact(this, this.level, this.x, this.y, this.z);
        }
    }
}
