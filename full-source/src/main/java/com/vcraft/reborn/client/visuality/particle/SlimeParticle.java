package com.vcraft.reborn.client.visuality.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.SingleQuadParticle.Layer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class SlimeParticle extends SingleQuadParticle {
    private static final float MAX_ALPHA = 0.8F;
    private static final float MAX_SCALE = 0.7F;
    private static final float SCALE_RANDOM_VARIATION = 0.05F;
    private static final int SCALE_IN_TICKS = 20;
    private static final int FADE_OUT_TICKS = 40;
    private final float targetQuadSize;

    private SlimeParticle(ClientLevel var1, double var2, double var4, double var6, double var8, double var10, TextureAtlasSprite var12) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0, var12);
        this.setColor((int)var8);
        this.setAlpha(0.8F);
        this.xd *= 0.1;
        this.yd *= 0.1;
        this.zd *= 0.1;
        this.gravity = 1.0F;
        this.scale((float)var10 * this.randomScaleMultiplier());
        this.targetQuadSize = this.quadSize;
        this.lifetime = 60;
    }

    public void setColor(int var1) {
        float var2 = ARGB.red(var1) / 255.0F;
        float var3 = ARGB.green(var1) / 255.0F;
        float var4 = ARGB.blue(var1) / 255.0F;
        this.setColor(var2, var3, var4);
    }

    @Override
    public void tick() {
        super.tick();
        int var1 = this.age - 20;
        if (var1 > 0) {
            float var2 = Mth.clamp(var1 / 40.0F, 0.0F, 1.0F);
            this.setAlpha(0.8F * (1.0F - var2));
        }

        if (this.onGround) {
            this.gravity = 0.0F;
            this.setParticleSpeed(0.0, 0.0, 0.0);
        }
    }

    @Override
    public float getQuadSize(float var1) {
        float var2 = Mth.clamp((this.age + var1) / 20.0F, 0.0F, 1.0F);
        return this.targetQuadSize * easeOutQuint(var2);
    }

    private static float easeOutQuint(float var0) {
        float var1 = 1.0F - var0;
        return 1.0F - var1 * var1 * var1 * var1 * var1;
    }

    private float randomScaleMultiplier() {
        return 0.7F + (this.random.nextFloat() * 2.0F - 1.0F) * 0.05F;
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    public record Factory(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        public Particle createParticle(
            SimpleParticleType var1, ClientLevel var2, double var3, double var5, double var7, double var9, double var11, double var13, RandomSource var15
        ) {
            return new SlimeParticle(var2, var3, var5, var7, var9, var11, this.sprites.get(var15));
        }
    }
}
