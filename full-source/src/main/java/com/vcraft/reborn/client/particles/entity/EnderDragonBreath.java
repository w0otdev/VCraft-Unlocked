package com.vcraft.reborn.client.particles.entity;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.performance.Config;
import java.util.ArrayDeque;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public final class EnderDragonBreath extends WorldEffect {
    private static final EnderDragonBreath INSTANCE = new EnderDragonBreath();
    private static final Identifier PUFF_TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/ender_dragon_breath.png");
    private static final Identifier GLOW_TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/glowing.png");
    private static final int PUFF_FRAMES = 8;
    private static final int PUFF_LIFE = 16;
    private static final float PUFF_HALF = 0.21F;
    private static final int GLOW_COLOR = 12074495;
    private static final double MAX_DISTANCE = 96.0;
    private final ArrayDeque<EnderDragonBreath.Puff> puffs = new ArrayDeque<>();
    private final ArrayDeque<EnderDragonBreath.Glow> glows = new ArrayDeque<>();
    private final MutableBlockPos cell = new MutableBlockPos();

    private EnderDragonBreath() {
    }

    public static EnderDragonBreath getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "dragon_breath";
    }

    @Override
    protected void clear() {
        this.puffs.clear();
        this.glows.clear();
    }

    public void spawn(double var1, double var3, double var5, double var7, double var9, double var11) {
        Config.get();
        int var13 = Config.particleLimit(1024, 256);
        EnderDragonBreath.Puff var14 = new EnderDragonBreath.Puff();
        var14.x = var14.ox = var1;
        var14.y = var14.oy = var3;
        var14.z = var14.oz = var5;
        var14.vx = var7;
        var14.vy = var9;
        var14.vz = var11;

        while (this.puffs.size() >= var13) {
            this.puffs.pollFirst();
        }

        this.puffs.addLast(var14);
        EnderDragonBreath.Glow var15 = new EnderDragonBreath.Glow();
        var15.x = var15.ox = var1 + Fx.signed(0.08F);
        var15.y = var15.oy = var3 - Fx.range(0.1F, 0.3F);
        var15.z = var15.oz = var5 + Fx.signed(0.08F);
        var15.vx = var7 * 0.2 + Fx.signed(0.02F);
        var15.vy = Math.max(0.0, var9 * 0.1) + Fx.range(0.045F, 0.085F);
        var15.vz = var11 * 0.2 + Fx.signed(0.02F);
        var15.life = 30 + Fx.RANDOM.nextInt(17);
        var15.half = Fx.range(0.055F, 0.105F);
        var15.spin = Fx.range(0.035F, 0.11F) * (Fx.RANDOM.nextBoolean() ? 1.0F : -1.0F);
        var15.rotation = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
        var15.alpha = Fx.range(0.55F, 0.9F);

        while (this.glows.size() >= var13) {
            this.glows.pollFirst();
        }

        this.glows.addLast(var15);
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        this.puffs.removeIf(var2x -> {
            var2x.ox = var2x.x;
            var2x.oy = var2x.y;
            var2x.oz = var2x.z;
            if (var2x.vy < 0.0 && !var2.getBlockState(this.cell.set(var2x.x, var2x.y + var2x.vy, var2x.z)).getCollisionShape(var2, this.cell).isEmpty()) {
                var2x.vy = 0.0;
            }

            var2x.x = var2x.x + var2x.vx;
            var2x.y = var2x.y + var2x.vy;
            var2x.z = var2x.z + var2x.vz;
            var2x.vx *= 0.96;
            var2x.vy *= 0.96;
            var2x.vz *= 0.96;
            return ++var2x.age >= 16;
        });
        this.glows.removeIf(var0 -> {
            var0.ox = var0.x;
            var0.oy = var0.y;
            var0.oz = var0.z;
            var0.x = var0.x + var0.vx;
            var0.y = var0.y + var0.vy;
            var0.z = var0.z + var0.vz;
            var0.vx *= 0.92;
            var0.vz *= 0.92;
            var0.vy *= 0.992;
            var0.rotation = var0.rotation + var0.spin;
            return ++var0.age >= var0.life;
        });
    }

    @Override
    protected void render(Frame var1) {
        float var11 = var1.partialTick;
        if (!this.puffs.isEmpty()) {
            VertexConsumer var10 = var1.translucent(PUFF_TEXTURE);

            for (EnderDragonBreath.Puff var13 : this.puffs) {
                double var8 = Mth.lerp(var11, var13.ox, var13.x);
                double var4;
                double var6;
                if (var1.within(var8, var6 = Mth.lerp(var11, var13.oy, var13.y), var4 = Mth.lerp(var11, var13.oz, var13.z), 96.0)) {
                    float var3 = Math.min(1.0F, (var13.age + var11) / 16.0F);
                    float var2 = var3 < 0.75F ? 1.0F : 1.0F - (var3 - 0.75F) / 0.25F;
                    int var14 = Math.min(7, var13.age / 2);
                    Quads.billboard(var1, var10, var8, var6, var4, 0.21F, 0.0F, 16777215, var2, 0.0F, var14 / 8.0F, 1.0F, (var14 + 1) / 8.0F, 15728880);
                }
            }
        }

        if (!this.glows.isEmpty()) {
            VertexConsumer var19 = var1.additive(GLOW_TEXTURE);

            for (EnderDragonBreath.Glow var21 : this.glows) {
                double var18 = Mth.lerp(var11, var21.ox, var21.x);
                double var16;
                double var17;
                if (var1.within(var18, var17 = Mth.lerp(var11, var21.oy, var21.y), var16 = Mth.lerp(var11, var21.oz, var21.z), 96.0)) {
                    float var15 = Math.min(1.0F, (var21.age + var11) / var21.life);
                    float var22 = var21.alpha * (1.0F - var15) * (1.0F - var15);
                    if (!(var22 < 0.01F)) {
                        Quads.billboard(
                            var1,
                            var19,
                            var18,
                            var17,
                            var16,
                            var21.half * Mth.lerp(var15, 0.85F, 1.3F),
                            var21.rotation + var21.spin * var11,
                            12074495,
                            var22,
                            15728880
                        );
                    }
                }
            }
        }
    }

    private static final class Glow {
        double x;
        double y;
        double z;
        double ox;
        double oy;
        double oz;
        double vx;
        double vy;
        double vz;
        float half;
        float spin;
        float rotation;
        float alpha;
        int age;
        int life;
    }

    private static final class Puff {
        double x;
        double y;
        double z;
        double ox;
        double oy;
        double oz;
        double vx;
        double vy;
        double vz;
        int age;
    }
}
