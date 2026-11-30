package com.vcraft.reborn.client.visuality.particle;

import com.vcraft.reborn.client.particles.world.WaterCircleVector;
import com.vcraft.reborn.client.visuality.VisualityClient;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.SingleQuadParticle.Layer;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Quaternionf;

public class WaterCircleParticle extends SingleQuadParticle {
    private static final int DURATION_TICKS = 12;
    private static final int FRAME_COUNT = 10;
    private static final int FADE_DELAY_TICKS = 2;
    private static final int FADE_TICKS = 10;
    private static final float START_QUAD_SCALE = 0.8F;
    private static final float END_QUAD_SCALE = 1.0F;
    private final Quaternionf rotation = new Quaternionf();
    private final float baseAlpha;
    private int renderFrame;

    private WaterCircleParticle(ClientLevel var1, double var2, double var4, double var6, SpriteSet var8) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0, var8.first());
        this.lifetime = 12;
        this.setParticleSpeed(0.0, 0.0, 0.0);
        int var9 = this.waterColor();
        if (VisualityClient.CONFIG.waterCircles.colored) {
            this.setColor(var9);
        }

        this.scale(2.0F + this.random.nextInt(11) / 10.0F);
        this.rotation.rotateY(this.random.nextFloat() * (float) (Math.PI * 2)).rotateX((float) (-Math.PI / 2));
        this.baseAlpha = 0.7F + this.random.nextFloat() * 0.1F;
        this.setAlpha(this.baseAlpha);
        this.setSprite(var8.get(0, 1));
        WaterCircleVector.getInstance().spawnBurst(var1, var2, var4, var6, var9);
    }

    private int waterColor() {
        return BiomeColors.getAverageWaterColor(this.level, BlockPos.containing(this.x, this.y, this.z));
    }

    private void setColor(int var1) {
        float var2 = ARGB.red(var1) / 255.0F;
        float var3 = ARGB.green(var1) / 255.0F;
        float var4 = ARGB.blue(var1) / 255.0F;
        this.setColor(var2, var3, var4);
    }

    @Override
    public void tick() {
        int var1;
        if ((var1 = this.age++) >= this.lifetime) {
            this.remove();
        } else {
            float var2 = (var1 - 2 + 1) / 10.0F;
            this.setAlpha(Mth.clamp(Mth.lerp(var2, this.baseAlpha, 0.0F), 0.0F, this.baseAlpha));
        }
    }

    @Override
    public float getQuadSize(float var1) {
        float var2 = Mth.clamp((this.age + var1) / this.lifetime, 0.0F, 1.0F);
        return this.quadSize * Mth.lerp(var2, 0.8F, 1.0F);
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    @Override
    public void extract(QuadParticleRenderState var1, Camera var2, float var3) {
        this.renderFrame = this.frame(var3);
        this.extractRotatedQuad(var1, var2, this.rotation, var3);
    }

    @Override
    protected float getU0() {
        return this.sprite.getU(0.0F);
    }

    @Override
    protected float getU1() {
        return this.sprite.getU(1.0F);
    }

    @Override
    protected float getV0() {
        return this.sprite.getV(this.renderFrame / 10.0F);
    }

    @Override
    protected float getV1() {
        return this.sprite.getV((this.renderFrame + 1) / 10.0F);
    }

    private int frame(float var1) {
        float var2 = Mth.clamp((this.age + var1) / this.lifetime, 0.0F, 0.999F);
        return Math.min(9, (int)(var2 * 10.0F));
    }

    public record Factory(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        public Particle createParticle(
            SimpleParticleType var1, ClientLevel var2, double var3, double var5, double var7, double var9, double var11, double var13, RandomSource var15
        ) {
            return new WaterCircleParticle(var2, var3, var5, var7, this.sprites);
        }
    }
}
