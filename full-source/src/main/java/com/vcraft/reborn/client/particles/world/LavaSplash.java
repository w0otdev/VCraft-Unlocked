package com.vcraft.reborn.client.particles.world;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.FxClock;
import com.vcraft.reborn.client.particles.Particles;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.performance.Config;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class LavaSplash extends WorldEffect {
    private static final LavaSplash INSTANCE = new LavaSplash();
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/glowing.png");
    private static final double GRAVITY = 0.025;
    private static final double DAMPING = 0.95;
    private static final double RADIUS = 0.035;
    private static final int IMPACT_LIFE = 12;
    private static final int MAX_LIFE = 200;
    private static final int COOLDOWN_TICKS = 3;
    private final ArrayDeque<Droplet> droplets = new ArrayDeque<>();
    private final List<Droplet> spawned = new ArrayList<>();
    private final Int2IntOpenHashMap lastSplash = new Int2IntOpenHashMap();
    private final boolean[] shallow = new boolean[1];

    private LavaSplash() {
    }

    public static LavaSplash getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "lava_splash";
    }

    @Override
    protected void clear() {
        this.droplets.clear();
        this.lastSplash.clear();
    }

    public void onEntityLavaContact(Entity var1) {
        Minecraft var2 = Minecraft.getInstance();
        ClientLevel var3 = Particles.clientLevel(var1.level());
        if (var3 != null && this.enabled() && !var2.isPaused()) {
            if (var1 instanceof LivingEntity || var1 instanceof ItemEntity || var1 instanceof FishingHook) {
                Entity var4 = var2.getCameraEntity();
                if (var4 != null && !(var1.distanceToSqr(var4) > 1024.0)) {
                    Vec3 var5 = var1.getDeltaMovement();
                    double var6 = var5.horizontalDistance();
                    double var8 = Math.max(0.0, -var5.y);
                    if (!(var6 < 0.004) || !(Math.abs(var5.y) < 0.01)) {
                        int var10 = FxClock.ticks();
                        int var11 = this.lastSplash.getOrDefault(var1.getId(), Integer.MIN_VALUE);
                        if (var11 == Integer.MIN_VALUE || var10 - var11 >= 3) {
                            this.shallow[0] = false;
                            double var12 = Droplet.findSurface(var3, var1.getBoundingBox(), FluidTags.LAVA, this.shallow);
                            if (!Double.isNaN(var12)) {
                                float var14 = Mth.clamp((float)(0.5 + 2.2 * var6 + 4.0 * var8), 0.8F, 3.0F);
                                float var15 = Math.max(0.18F, Mth.clamp((float)(2.5 * var8), 0.35F, 5.0F));
                                float var16 = Math.max(0.18F, 0.36F * var1.getBbWidth());
                                int var17 = Math.min(
                                    Fx.count(6 + Fx.RANDOM.nextInt(5) + (int)(1.5F * var14), Fx.particleSetting()),
                                    Config.particleLimit(900, 220) - this.droplets.size()
                                );
                                if (var17 > 0) {
                                    this.lastSplash.put(var1.getId(), var10);

                                    for (int var18 = 0; var18 < var17; var18++) {
                                        Droplet var19 = new Droplet();
                                        float var20 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
                                        float var21 = (float)Math.sqrt(Fx.RANDOM.nextFloat()) * var16;
                                        var19.x = var19.ox = var1.getX() + Mth.cos(var20) * var21;
                                        var19.y = var19.oy = var12 + Fx.range(0.03F, 0.11F);
                                        var19.z = var19.oz = var1.getZ() + Mth.sin(var20) * var21;
                                        float var22 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
                                        float var23 = Fx.range(0.012F, 0.047F) * var14;
                                        var19.vx = Mth.cos(var22) * var23;
                                        var19.vz = Mth.sin(var22) * var23;
                                        var19.vy = Math.sqrt(0.05 * var15) * Fx.range(0.9F, 1.1F);
                                        var19.color = lavaColor();
                                        var19.rotation = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
                                        var19.life = 200;
                                        var19.ignoreFluidUntil = this.shallow[0] ? 4 : 0;
                                        var19.primary = true;
                                        this.droplets.addLast(var19);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static int lavaColor() {
        float var0 = Mth.clamp(Fx.range(0.9F, 1.0F), 0.78F, 1.0F);
        float var1 = Mth.clamp(Fx.range(0.22F, 0.46F), 0.12F, 0.58F);
        float var2 = Mth.clamp(Fx.range(0.04F, 0.14F), 0.02F, 0.18F);
        return (int)(var0 * 255.0F) << 16 | (int)(var1 * 255.0F) << 8 | (int)(var2 * 255.0F);
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        this.spawned.clear();
        this.droplets.removeIf(var2x -> {
            if (var2x.step(var2, 0.025, 0.95, 0.035, FluidTags.LAVA, Double.NaN, 12) && var2x.primary) {
                this.spawned.add(secondary(var2x));
            }

            return var2x.age >= var2x.life;
        });
        int var3 = Config.particleLimit(900, 220);

        for (Droplet var5 : this.spawned) {
            if (this.droplets.size() < var3) {
                this.droplets.addLast(var5);
            }
        }
    }

    private static Droplet secondary(Droplet var0) {
        Droplet var1 = new Droplet();
        var1.x = var1.ox = var0.x;
        var1.y = var1.oy = var0.y;
        var1.z = var1.oz = var0.z;
        float var2 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
        float var3 = Fx.range(0.004F, 0.014F);
        var1.vx = Mth.cos(var2) * var3;
        var1.vz = Mth.sin(var2) * var3;
        var1.vy = Fx.range(0.002F, 0.008F);
        var1.color = var0.color;
        var1.rotation = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
        var1.life = 12;
        return var1;
    }

    @Override
    protected void render(Frame var1) {
        if (!this.droplets.isEmpty()) {
            VertexConsumer var2 = var1.additive(TEXTURE);
            float var3 = var1.partialTick;

            for (Droplet var5 : this.droplets) {
                double var10 = Mth.lerp(var3, var5.ox, var5.x);
                double var6;
                double var8;
                if (var1.within(var10, var8 = Mth.lerp(var3, var5.oy, var5.y), var6 = Mth.lerp(var3, var5.oz, var5.z), 72.0)) {
                    float var12 = var5.age + var3;
                    float var13 = Mth.clamp((var5.life - var12) / 30.0F, 0.0F, 1.0F);
                    float var14 = Math.min(1.0F, var12 / 5.0F) * var13 * 0.95F;
                    if (!(var14 <= 0.01F)) {
                        Quads.billboard(var1, var2, var10, var8, var6, 0.13F + 0.05F * (1.0F - var13), var5.rotation, var5.color, var14, 15728880);
                    }
                }
            }
        }
    }
}
