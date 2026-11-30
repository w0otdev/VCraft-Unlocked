package com.vcraft.reborn.mixin.client.bubble;

import com.vcraft.reborn.client.bubble.BubblePops;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BubbleColumnUpParticle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BubbleColumnUpParticle.class)
public abstract class BubbleColumnUpPopMixin extends SingleQuadParticle {
    @Unique
    private boolean vcraft$popped;

    protected BubbleColumnUpPopMixin(ClientLevel var1, double var2, double var4, double var6, TextureAtlasSprite var8) {
        super(var1, var2, var4, var6, var8);
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void vcraft$bubble$pop(CallbackInfo var1) {
        if (this.removed && !this.vcraft$popped) {
            this.vcraft$popped = true;
            BubblePops.pop(this.level, this.x, this.y, this.z, BubblePops.Kind.COLUMN, true);
        }
    }
}
