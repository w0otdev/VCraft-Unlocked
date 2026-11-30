package com.vcraft.reborn.mixin.client.bubble;

import com.vcraft.reborn.client.bubble.BubbleSettings;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BubblePopParticle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BubblePopParticle.class)
public abstract class BubblePopParticleLookMixin extends SingleQuadParticle {
    protected BubblePopParticleLookMixin(ClientLevel var1, double var2, double var4, double var6, TextureAtlasSprite var8) {
        super(var1, var2, var4, var6, var8);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void vcraft$bubble$look(
        ClientLevel var1, double var2, double var4, double var6, double var8, double var10, double var12, SpriteSet var14, CallbackInfo var15
    ) {
        if (BubbleSettings.enabled()) {
            this.lifetime = 6 + this.random.nextInt(5);
            this.gravity = 0.0F;
            this.xd = 0.0;
            this.yd = 0.0;
            this.zd = 0.0;
        }
    }
}
