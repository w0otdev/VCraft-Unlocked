package com.vcraft.reborn.client.visuality.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.SingleQuadParticle.Layer;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class SolidFallingParticle extends SingleQuadParticle {
    private final float baseQuadSize;
    private final float rollSpeed;
    private int collisionAge;
    private boolean touchingBlock;

    public SolidFallingParticle(
        ClientLevel var1, double var2, double var4, double var6, double var8, double var10, double var12, SpriteSet var14, RandomSource var15
    ) {
        super(var1, var2, var4, var6, var8 * 0.95, Math.abs(var10) * 0.35 + 0.24, var12 * 0.95, var14.first());
        this.setSprite(var14.get(var15));
        this.quadSize = 0.12F;
        this.baseQuadSize = 0.12F;
        this.oRoll = this.roll = var15.nextFloat() * (float) (Math.PI * 2);
        this.rollSpeed = (float)randomMotion(var15, 0.22);
        this.gravity = 1.35F;
        this.lifetime = Integer.MAX_VALUE;
        this.friction = 0.98F;
        this.setSize(0.1F, 0.1F);
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    @Override
    public void tick() {
        super.tick();
        this.oRoll = this.roll;
        if (!this.touchingBlock && !this.onGround) {
            this.roll = this.oRoll + this.rollSpeed;
        } else {
            this.touchingBlock = true;
            this.collisionAge++;
            this.quadSize = this.baseQuadSize * Mth.clamp(1.0F - this.collisionAge / 10.0F, 0.0F, 1.0F);
            if (this.quadSize <= 0.0F) {
                this.remove();
            }
        }
    }

    @Override
    public void move(double var1, double var3, double var5) {
        double var7 = this.x;
        double var9 = this.y;
        double var11 = this.z;
        super.move(var1, var3, var5);
        if (!this.touchingBlock && (isAxisBlocked(var1, this.x - var7) || isAxisBlocked(var3, this.y - var9) || isAxisBlocked(var5, this.z - var11))) {
            this.touchingBlock = true;
        }
    }

    private static double randomMotion(RandomSource var0, double var1) {
        return (var0.nextDouble() - 0.5) * var1 * 2.0;
    }

    private static boolean isAxisBlocked(double var0, double var2) {
        return Math.abs(var0) > 1.0E-7 && Math.abs(var0 - var2) > 1.0E-7;
    }

    public record Factory(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        public Particle createParticle(
            SimpleParticleType var1, ClientLevel var2, double var3, double var5, double var7, double var9, double var11, double var13, RandomSource var15
        ) {
            return new SolidFallingParticle(var2, var3, var5, var7, var9, var11, var13, this.sprites, var15);
        }
    }
}
