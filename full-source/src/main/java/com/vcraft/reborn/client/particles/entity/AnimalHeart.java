package com.vcraft.reborn.client.particles.entity;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.motion.Ease;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.Particles;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.performance.Config;
import java.util.ArrayDeque;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

@Environment(EnvType.CLIENT)
public final class AnimalHeart extends WorldEffect {
    private static final AnimalHeart INSTANCE = new AnimalHeart();
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/heart.png");
    private static final int FRAMES = 17;
    private static final float MAX_HALF = 0.22F;
    private final ArrayDeque<AnimalHeart.Heart> hearts = new ArrayDeque<>();

    private AnimalHeart() {
    }

    public static AnimalHeart getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "animal_heart";
    }

    @Override
    protected void clear() {
        this.hearts.clear();
    }

    public static boolean replaceVanilla(Level var0, ParticleOptions var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        if (var1.getType() == ParticleTypes.HEART && INSTANCE.enabled() && Particles.clientLevel(var0) != null) {
            INSTANCE.spawn(var2, var4, var6, var8, var10, var12);
            return true;
        } else {
            return false;
        }
    }

    private void spawn(double var1, double var3, double var5, double var7, double var9, double var11) {
        AnimalHeart.Heart var13 = new AnimalHeart.Heart();
        var13.x = var13.ox = var1;
        var13.y = var13.oy = var3;
        var13.z = var13.oz = var5;
        var13.vx = var7 * 0.01;
        var13.vy = var9 * 0.01 + 0.1;
        var13.vz = var11 * 0.01;
        var13.life = Fx.range(30.5F, 34.5F);
        var13.scaleIn = Fx.range(16.0F, 20.0F);
        Config.get();
        int var14 = Config.particleLimit(512, 128);

        while (this.hearts.size() >= var14) {
            this.hearts.pollFirst();
        }

        this.hearts.addLast(var13);
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        this.hearts.removeIf(var0 -> {
            var0.ox = var0.x;
            var0.oy = var0.y;
            var0.oz = var0.z;
            var0.x = var0.x + var0.vx;
            var0.y = var0.y + var0.vy;
            var0.z = var0.z + var0.vz;
            var0.vx *= 0.86;
            var0.vy *= 0.86;
            var0.vz *= 0.86;
            var0.age++;
            return var0.age >= var0.life;
        });
    }

    @Override
    protected void render(Frame var1) {
        if (!this.hearts.isEmpty()) {
            VertexConsumer var2 = var1.translucent(TEXTURE);
            float var3 = var1.partialTick;

            for (AnimalHeart.Heart var5 : this.hearts) {
                double var10 = Mth.lerp(var3, var5.ox, var5.x);
                double var6;
                double var8;
                if (var1.within(var10, var8 = Mth.lerp(var3, var5.oy, var5.y), var6 = Mth.lerp(var3, var5.oz, var5.z), 64.0)) {
                    float var12 = var5.age + var3;
                    float var13 = Math.min(1.0F, var12 / var5.life);
                    float var14 = Ease.outCubic(var12 / var5.scaleIn) * 0.22F;
                    float var15 = var13 < 0.82F ? 1.0F : 1.0F - (var13 - 0.82F) / 0.18F;
                    int var16 = Math.min(16, (int)(var13 * 17.0F));
                    Quads.billboard(var1, var2, var10, var8, var6, var14, 0.0F, 16777215, var15, var16 / 17.0F, 0.0F, (var16 + 1) / 17.0F, 1.0F, 15728880);
                }
            }
        }
    }

    private static final class Heart {
        double x;
        double y;
        double z;
        double ox;
        double oy;
        double oz;
        double vx;
        double vy;
        double vz;
        float life;
        float scaleIn;
        int age;
    }
}
