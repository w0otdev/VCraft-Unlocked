package com.vcraft.reborn.client.particles.world;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.Particles;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.util.LightmapUtil;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public final class WaterCircleVector extends WorldEffect {
    private static final WaterCircleVector INSTANCE = new WaterCircleVector();
    private static final double GRAVITY = 0.018;
    private static final double FRICTION = 0.92;
    private static final double RADIUS = 0.025;
    private static final double SNAP = 0.027;
    private static final int LIFE = 40;
    private static final int FADE_TICKS = 8;
    private static final int CAP = 384;
    private final List<Droplet> droplets = new ArrayList<>();

    private WaterCircleVector() {
    }

    public static WaterCircleVector getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "water_circle_vector";
    }

    @Override
    protected void clear() {
        this.droplets.clear();
    }

    public void spawnBurst(ClientLevel var1, double var2, double var4, double var6, int var8) {
        if (this.enabled() && Particles.clientLevel(var1) != null && Minecraft.getInstance().player != null && !Minecraft.getInstance().isPaused()) {
            int var9 = Math.min(3 + Fx.RANDOM.nextInt(3), 384 - this.droplets.size());

            for (int var10 = 0; var10 < var9; var10++) {
                Droplet var11 = new Droplet();
                var11.x = var11.ox = var2;
                var11.y = var11.oy = var4 + 0.025;
                var11.z = var11.oz = var6;
                float var12 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
                float var13 = Fx.range(0.018F, 0.048F);
                var11.vx = Mth.cos(var12) * var13 + Fx.signed(0.018F);
                var11.vz = Mth.sin(var12) * var13 + Fx.signed(0.018F);
                var11.vy = Fx.range(0.1F, 0.125F);
                var11.size = Fx.range(0.055F, 0.08F);
                var11.widthScale = (Fx.range(0.4F, 1.1F) + Fx.range(0.4F, 1.1F)) * 0.5F;
                var11.alpha = Fx.range(0.5F, 0.7F);
                var11.color = var8 & 16777215;
                var11.life = 40;
                var11.light = LightmapUtil.getLightColorIfLoaded(var1, BlockPos.containing(var2, var4, var6));
                this.droplets.add(var11);
            }
        }
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        this.droplets.removeIf(var1x -> {
            var1x.step(var2, 0.018, 0.92, 0.025, FluidTags.WATER, 0.027, 8);
            return var1x.age >= var1x.life;
        });
    }

    @Override
    protected void render(Frame var1) {
        if (!this.droplets.isEmpty()) {
            VertexConsumer var2 = var1.translucent(WaterSplash.TEXTURE);

            for (Droplet var4 : this.droplets) {
                if (var1.within(var4.x, var4.y, var4.z, 72.0)) {
                    float var6 = var4.age + var1.partialTick;
                    float var7 = Mth.clamp((var4.life - var6) / 8.0F, 0.0F, 1.0F);
                    float var8 = var4.alpha * var7;
                    if (!(var8 <= 0.01F)) {
                        var4.drawStreak(var1, var2, var4.landed() ? var4.size * var7 : var4.size, var8);
                    }
                }
            }
        }
    }
}
