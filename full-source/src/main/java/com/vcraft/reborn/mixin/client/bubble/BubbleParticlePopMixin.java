package com.vcraft.reborn.mixin.client.bubble;

import com.vcraft.reborn.client.bubble.BubbleMotion;
import com.vcraft.reborn.client.bubble.BubblePops;
import com.vcraft.reborn.client.bubble.BubbleSettings;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BubbleParticle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BubbleParticle.class)
public abstract class BubbleParticlePopMixin extends SingleQuadParticle {
    @Unique
    private boolean vcraft$popped;
    @Unique
    private int vcraft$seed;

    protected BubbleParticlePopMixin(ClientLevel var1, double var2, double var4, double var6, TextureAtlasSprite var8) {
        super(var1, var2, var4, var6, var8);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void vcraft$bubble$init(
        ClientLevel var1, double var2, double var4, double var6, double var8, double var10, double var12, TextureAtlasSprite var14, CallbackInfo var15
    ) {
        this.vcraft$seed = this.random.nextInt();
        if (BubbleSettings.enabled()) {
            this.lifetime = Math.max(1, Math.round(this.lifetime * BubbleSettings.lifetimeMultiplier));
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void vcraft$bubble$steer(CallbackInfo var1) {
        if (BubbleSettings.enabled()) {
            this.age++;
            double[] var2 = BubbleMotion.VELOCITY;
            var2[0] = this.xd;
            var2[1] = this.yd;
            var2[2] = this.zd;
            BubbleMotion.steer(this.level, this.x, this.y, this.z, this.y - this.yo, this.age, this.vcraft$seed);
            this.xd = var2[0];
            this.yd = var2[1];
            this.zd = var2[2];
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void vcraft$bubble$pop(CallbackInfo var1) {
        if (this.removed && !this.vcraft$popped) {
            this.vcraft$popped = true;
            BubblePops.pop(this.level, this.x, this.y, this.z, BubblePops.Kind.BUBBLE, this.lifetime > 0);
        }
    }
}
