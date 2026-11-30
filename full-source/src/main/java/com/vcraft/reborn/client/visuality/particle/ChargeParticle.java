package com.vcraft.reborn.client.visuality.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.SingleQuadParticle.Layer;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class ChargeParticle extends SingleQuadParticle {
    private final SpriteSet sprites;

    protected ChargeParticle(ClientLevel var1, double var2, double var4, double var6, SpriteSet var8) {
        super(var1, var2, var4, var6, var8.first());
        this.sprites = var8;
        this.lifetime = 8 + this.random.nextInt(4);
        this.setParticleSpeed(0.0, 0.0, 0.0);
        this.scale(1.25F);
        this.setSpriteFromAge(var8);
    }

    @Override
    public void tick() {
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.setSpriteFromAge(this.sprites);
        }
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    public record Factory(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        public Particle createParticle(
            SimpleParticleType var1, ClientLevel var2, double var3, double var5, double var7, double var9, double var11, double var13, RandomSource var15
        ) {
            return new ChargeParticle(var2, var3, var5, var7, this.sprites);
        }
    }
}
