package com.vcraft.reborn.client.visuality.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.SingleQuadParticle.Layer;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class SoulParticle extends SingleQuadParticle {
    private final SpriteSet sprites;

    SoulParticle(ClientLevel var1, double var2, double var4, double var6, double var8, double var10, double var12, SpriteSet var14) {
        super(var1, var2, var4, var6, var8, var10, var12, var14.first());
        this.xd = (this.random.nextDouble() * 2.0 - 1.0) / 10.0;
        this.yd = 0.1 + this.random.nextDouble() / 10.0;
        this.zd = (this.random.nextDouble() * 2.0 - 1.0) / 10.0;
        this.lifetime = 16 + this.random.nextInt(5);
        this.sprites = var14;
        this.scale(3.0F + this.random.nextFloat());
        this.setSpriteFromAge(var14);
    }

    @Override
    public void tick() {
        super.tick();
        this.setSpriteFromAge(this.sprites);
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    public record Factory(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        public Particle createParticle(
            SimpleParticleType var1, ClientLevel var2, double var3, double var5, double var7, double var9, double var11, double var13, RandomSource var15
        ) {
            return new SoulParticle(var2, var3, var5, var7, var9, var11, var13, this.sprites);
        }
    }
}
