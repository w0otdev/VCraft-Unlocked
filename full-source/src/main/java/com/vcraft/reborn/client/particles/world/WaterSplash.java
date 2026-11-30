package com.vcraft.reborn.client.particles.world;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.FxClock;
import com.vcraft.reborn.client.particles.Particles;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.util.LightmapUtil;
import com.vcraft.reborn.client.visuality.registry.VisualityParticles;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class WaterSplash extends WorldEffect {
    private static final WaterSplash INSTANCE = new WaterSplash();
    static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/non_glowing.png");
    private static final double GRAVITY = 0.025;
    private static final double DAMPING = 0.95;
    private static final double RADIUS = 0.035;
    private static final double SNAP = 0.037;
    private static final int IMPACT_LIFE = 12;
    private static final int MAX_LIFE = 200;
    private static final int COOLDOWN_TICKS = 2;
    private static final double RIPPLE_LIFT = 0.005;
    private final ArrayDeque<Droplet> droplets = new ArrayDeque<>();
    private final List<Droplet> spawned = new ArrayList<>();
    private final Int2IntOpenHashMap lastSplash = new Int2IntOpenHashMap();
    private final boolean[] shallow = new boolean[1];

    private WaterSplash() {
    }

    public static WaterSplash getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "water_splash";
    }

    @Override
    protected void clear() {
        this.droplets.clear();
        this.lastSplash.clear();
    }

    public void onEntityWaterImpact(Entity var1) {
        Minecraft var2 = Minecraft.getInstance();
        ClientLevel var3 = Particles.clientLevel(var1.level());
        if (var3 != null && this.enabled() && !var2.isPaused()) {
            if (var1 instanceof LivingEntity || var1 instanceof ItemEntity || var1 instanceof FishingHook) {
                if (!(var1 instanceof Squid)) {
                    Entity var4 = var2.getCameraEntity();
                    if (var4 != null && !(var1.distanceToSqr(var4) > 1024.0)) {
                        Vec3 var5 = var1.getDeltaMovement();
                        double var6 = var5.horizontalDistance();
                        double var8 = Math.max(0.0, -var5.y);
                        if (!(var6 < 0.004) || !(Math.abs(var5.y) < 0.01)) {
                            int var10 = FxClock.ticks();
                            int var11 = this.lastSplash.getOrDefault(var1.getId(), Integer.MIN_VALUE);
                            if (var11 == Integer.MIN_VALUE || var10 - var11 >= 2) {
                                this.shallow[0] = false;
                                double var12 = Droplet.findSurface(var3, var1.getBoundingBox(), FluidTags.WATER, this.shallow);
                                if (!Double.isNaN(var12)) {
                                    this.lastSplash.put(var1.getId(), var10);
                                    float var14 = Mth.clamp((float)(0.5 + 2.0 * var6 + 5.0 * var8), 0.8F, 3.5F);
                                    float var15 = Math.max(0.18F, Mth.clamp((float)(3.0 * var8), 0.35F, 6.0F));
                                    float var16 = Math.max(0.14F, 0.32F * var1.getBbWidth());
                                    int var17 = Config.particleLimit(1200, 300);
                                    int var18 = Math.min(8 + Fx.RANDOM.nextInt(6) + (int)(2.0F * var14), var17 - this.droplets.size());
                                    int var19 = BiomeColors.getAverageWaterColor(var3, BlockPos.containing(var1.getX(), var12 - 0.1, var1.getZ())) & 16777215;

                                    for (int var20 = 0; var20 < var18; var20++) {
                                        Droplet var21 = new Droplet();
                                        float var22 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
                                        float var23 = (float)Math.sqrt(Fx.RANDOM.nextFloat()) * var16;
                                        var21.x = var21.ox = var1.getX() + Mth.cos(var22) * var23;
                                        var21.y = var21.oy = var12 + Fx.range(0.03F, 0.11F);
                                        var21.z = var21.oz = var1.getZ() + Mth.sin(var22) * var23;
                                        float var24 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
                                        float var25 = Fx.RANDOM.nextFloat();
                                        float var26 = Fx.RANDOM.nextFloat();
                                        boolean var27 = Fx.RANDOM.nextFloat() < 0.22F;
                                        float var28 = Fx.RANDOM.nextFloat();
                                        float var29 = var27 ? Fx.range(1.25F, 2.2F) : 0.35F + 0.95F * var28 * var28;
                                        float var30 = (0.01F + var25 * var26 * 0.045F) * var14 * var29;
                                        var21.vx = Mth.cos(var24) * var30;
                                        var21.vz = Mth.sin(var24) * var30;
                                        var21.vy = Math.sqrt(0.05 * var15) * (var27 ? Fx.range(1.05F, 1.4F) : 0.55F + 0.65F * var25 * var26);
                                        var21.color = ARGB.scaleRGB(var19, Fx.range(0.9F, 1.08F)) & 16777215;
                                        var21.widthScale = (Fx.range(0.4F, 1.1F) + Fx.range(0.4F, 1.1F)) * 0.5F;
                                        var21.life = 200;
                                        var21.ignoreFluidUntil = this.shallow[0] ? 4 : 0;
                                        var21.primary = true;
                                        var21.light = LightmapUtil.getLightColorIfLoaded(var3, BlockPos.containing(var21.x, var21.y, var21.z));
                                        this.droplets.addLast(var21);
                                    }

                                    spawnRipple(var3, var1.getX(), var12, var1.getZ(), var16);
                                    if (var1.getBbWidth() > 1.2F) {
                                        float var31 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
                                        float var32 = Math.max(0.25F, var16);
                                        spawnRipple(var3, var1.getX() + Mth.cos(var31) * var32, var12, var1.getZ() + Mth.sin(var31) * var32, 0.0F);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static void spawnRipple(ClientLevel var0, double var1, double var3, double var5, float var7) {
        float var8 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
        float var9 = Fx.RANDOM.nextFloat() * var7;
        var0.addParticle(VisualityParticles.WATER_CIRCLE, var1 + Mth.cos(var8) * var9, var3 + 0.005, var5 + Mth.sin(var8) * var9, 0.0, 0.0, 0.0);
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        int var3 = Config.particleLimit(1200, 300);

        while (this.droplets.size() > var3) {
            this.droplets.pollFirst();
        }

        this.spawned.clear();
        this.droplets.removeIf(var2x -> {
            if (var2x.step(var2, 0.025, 0.95, 0.035, FluidTags.WATER, 0.037, 12) && var2x.primary) {
                this.spawned.add(secondary(var2x));
            }

            return var2x.age >= var2x.life;
        });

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
        float var3 = Fx.range(0.002F, 0.016F);
        var1.vx = Mth.cos(var2) * var3;
        var1.vz = Mth.sin(var2) * var3;
        var1.vy = Fx.range(0.001F, 0.01F);
        var1.color = var0.color;
        var1.widthScale = var0.widthScale;
        var1.light = var0.light;
        var1.life = 12;
        return var1;
    }

    @Override
    protected void render(Frame var1) {
        if (!this.droplets.isEmpty()) {
            VertexConsumer var2 = var1.translucent(TEXTURE);

            for (Droplet var4 : this.droplets) {
                if (var1.within(var4.x, var4.y, var4.z, 72.0)) {
                    float var5 = var4.age + var1.partialTick;
                    float var6 = Mth.clamp((var4.life - var5) / 30.0F, 0.0F, 1.0F);
                    float var7 = Math.min(1.0F, var5 / 5.0F) * var6 * 0.9F;
                    if (!(var7 <= 0.01F)) {
                        float var8 = 0.15F + 0.05F * (1.0F - var6);
                        if (var4.landed()) {
                            var8 *= Mth.clamp((var4.life - var5) / Math.max(1.0F, var4.life - var4.impactAge), 0.0F, 1.0F);
                        }

                        var4.drawStreak(var1, var2, var8, var7);
                    }
                }
            }
        }
    }
}
