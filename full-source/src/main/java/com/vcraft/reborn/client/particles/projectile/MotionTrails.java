package com.vcraft.reborn.client.particles.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.interact.FxField;
import com.vcraft.reborn.client.interact.Shape;
import com.vcraft.reborn.client.particles.FxClock;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.render.compat.DeferredBuffers;
import com.vcraft.reborn.client.render.pipeline.VCraftRenderTypes;
import com.vcraft.reborn.client.util.LightmapUtil;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public final class MotionTrails {
    private static final Identifier SOFT = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/explosion_glow.png");
    private static final double RANGE2 = 4096.0;
    private static final int MAX_TRAILS = 160;
    private static final double MAX_SPARKLE_STEP = 8.0;
    private static final int MAX_SPARKLES_PER_SAMPLE = 32;
    private static final MotionTrails.Style ARROW = new MotionTrails.Style(-6629121, 10148095, 0.035F, 6.0F, 0.0F);
    private static final MotionTrails.Style ARROW_CRIT = new MotionTrails.Style(-7829, 16761402, 0.04F, 7.0F, 0.0F);
    private static final MotionTrails.Style ARROW_FIRE = new MotionTrails.Style(-23494, 15028250, 0.045F, 7.0F, 0.0F);
    private static final MotionTrails.Style PEARL = new MotionTrails.Style(-4027393, 8010969, 0.035F, 6.0F, 0.1F);
    private static final MotionTrails.Style FIREBALL = new MotionTrails.Style(-34262, 1090507338, 0.17F, 7.0F, 0.3F);
    private static final MotionTrails.Style DRAGON = new MotionTrails.Style(-1487873, -2130732314, 0.22F, 8.0F, 0.4F);
    private static final MotionTrails.Style SKULL = new MotionTrails.Style(-12961218, 2105378, 0.07F, 6.0F, 0.15F);
    private static final MotionTrails.Style WIND = new MotionTrails.Style(-1641729, -2144255918, 0.04F, 10.0F, 0.15F);
    private static final MotionTrails.Style EYE = new MotionTrails.Style(-3670048, 2383919, 0.035F, 10.0F, 0.1F);
    private static final MotionTrails.Style FIREWORK = new MotionTrails.Style(-2130706433, 16726586, 0.035F, 15.0F, 0.0F);
    private static final MotionTrails.Style ORB = new MotionTrails.Style(-7602342, 16773226, 0.03F, 6.0F, 0.1F);
    private static final MotionTrails.Style VEX = new MotionTrails.Style(-8747114, 1076177458, 0.07F, 22.0F, 0.4F);
    private static final MotionTrails.Style ALLAY = new MotionTrails.Style(-11668737, 1075202667, 0.07F, 22.0F, 0.3F);
    private static final MotionTrails.Style PHANTOM = new MotionTrails.Style(-11919732, 1075055142, 0.09F, 28.0F, 0.2F);
    private static final Int2ObjectMap<MotionTrails.Trail> trails = new Int2ObjectOpenHashMap<>();
    private static ClientLevel lastLevel;
    private static final double[] PX = new double[96];
    private static final double[] PY = new double[96];
    private static final double[] PZ = new double[96];
    private static final float[] PA = new float[96];

    private MotionTrails() {
    }

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(MotionTrails::tick);
        LevelRenderEvents.COLLECT_SUBMITS.register(MotionTrails::render);
    }

    private static boolean enabled() {
        Config.get();
        return Config.particleEffectEnabled("arrow_trail");
    }

    private static MotionTrails.Style styleFor(Entity var0, MotionTrails.Trail var1) {
        if (!(var0 instanceof AbstractArrow var2)) {
            if (var0 instanceof ThrownEnderpearl) {
                return PEARL;
            }

            if (var0 instanceof AbstractThrownPotion var6) {
                PotionContents var3 = var6.getItem().get(DataComponents.POTION_CONTENTS);
                if (var3 != null && var3.hasEffects()) {
                    int var4 = var3.getColor() & 16777215;
                    int var5 = (var4 >> 16 & 0xFF) * 2 / 3 << 16 | (var4 >> 8 & 0xFF) * 2 / 3 << 8 | (var4 & 0xFF) * 2 / 3;
                    return new MotionTrails.Style(0xFF000000 | brighten(var4), var5, 0.035F, 6.0F, 0.0F);
                } else {
                    return null;
                }
            } else if (var0 instanceof DragonFireball) {
                return DRAGON;
            } else if (var0 instanceof WitherSkull) {
                return SKULL;
            } else if (var0 instanceof Fireball) {
                return FIREBALL;
            } else if (var0 instanceof AbstractWindCharge) {
                return WIND;
            } else if (var0 instanceof EyeOfEnder) {
                return EYE;
            } else if (var0 instanceof FireworkRocketEntity) {
                return FIREWORK;
            } else if (var0 instanceof ExperienceOrb) {
                return ORB;
            } else if (var0 instanceof Vex) {
                return VEX;
            } else if (var0 instanceof Allay) {
                return ALLAY;
            } else {
                return var0 instanceof Phantom ? PHANTOM : null;
            }
        } else if (!var2.isOnFire() && (var1 == null || !var1.burned)) {
            return var2.isCritArrow() ? ARROW_CRIT : ARROW;
        } else {
            return ARROW_FIRE;
        }
    }

    private static int brighten(int var0) {
        int var1 = Math.min(255, (var0 >> 16 & 0xFF) + 40);
        int var2 = Math.min(255, (var0 >> 8 & 0xFF) + 40);
        int var3 = Math.min(255, (var0 & 0xFF) + 40);
        return var1 << 16 | var2 << 8 | var3;
    }

    private static void tick(Minecraft var0) {
        ClientLevel var2 = var0.level;
        if (var2 != null && var2 == lastLevel && enabled()) {
            if (!var0.isPaused()) {
                Vec3 var3 = var0.gameRenderer.mainCamera().position();

                for (MotionTrails.Trail var5 : trails.values()) {
                    var5.touched = false;
                }

                for (Entity var10 : var2.entitiesForRendering()) {
                    MotionTrails.Trail var1;
                    MotionTrails.Style var6;
                    if (!(var10.distanceToSqr(var3) > 1024.0)
                        && (!(var10 instanceof LivingEntity) || var10 instanceof Vex || var10 instanceof Allay || var10 instanceof Phantom)
                        && (var6 = styleFor(var10, var1 = trails.get(var10.getId()))) != null) {
                        if (var1 == null) {
                            if (trails.size() >= 160) {
                                continue;
                            }

                            var1 = new MotionTrails.Trail(var6);
                            var1.lastX = var10.getX();
                            var1.lastY = var10.getY();
                            var1.lastZ = var10.getZ();
                            trails.put(var10.getId(), var1);
                        }

                        var1.style = var6;
                        if (var10.isOnFire() && var10 instanceof AbstractArrow) {
                            var1.burned = true;
                        }

                        var1.touched = true;
                    }
                }

                float var9 = FxClock.ticks();
                ObjectIterator var11 = trails.values().iterator();

                while (var11.hasNext()) {
                    MotionTrails.Trail var7 = (MotionTrails.Trail)var11.next();
                    if (!var7.touched) {
                        var7.alive = false;
                    }

                    if (!var7.alive && (var7.size == 0 || var9 - var7.times[var7.index(0)] > var7.style.lifeTicks)) {
                        var11.remove();
                    }
                }
            }
        } else {
            trails.clear();
            lastLevel = var2;
        }
    }

    private static void render(LevelRenderContext var0) {
        if (!trails.isEmpty()) {
            Minecraft var1 = Minecraft.getInstance();
            ClientLevel var2 = var1.level;
            PoseStack var3 = var0.poseStack();
            DeferredBuffers var4 = DeferredBuffers.afterTerrain(var0.submitNodeCollector());
            if (var2 != null && var3 != null && var4 != null) {
                float var5 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(false);
                float var6 = FxClock.ticks() + var5;
                Vec3 var7 = var1.gameRenderer.mainCamera().position();
                Matrix4f var8 = var3.last().pose();
                VertexConsumer var9 = VCraftRenderTypes.smoothAdditiveParticleConsumer(var4, SOFT);

                for (Entry var11 : trails.int2ObjectEntrySet()) {
                    MotionTrails.Trail var18 = (MotionTrails.Trail)var11.getValue();
                    Entity var19 = var18.alive ? var2.getEntity(var11.getIntKey()) : null;
                    boolean var20 = false;
                    double var12;
                    double var14;
                    double var16;
                    if (var19 != null) {
                        var16 = Mth.lerp(var5, var19.xo, var19.getX());
                        var14 = Mth.lerp(var5, var19.yo, var19.getY()) + var18.style.anchor;
                        var12 = Mth.lerp(var5, var19.zo, var19.getZ());
                        if (var19 instanceof FireworkRocketEntity) {
                            Vec3 var22 = var19.getDeltaMovement();
                            if (var22.lengthSqr() > 1.0E-6) {
                                Vec3 var23 = var22.normalize();
                                var16 -= var23.x;
                                var14 -= var23.y;
                                var12 -= var23.z;
                            }
                        }

                        double var29 = (var16 - var18.lastX) * (var16 - var18.lastX)
                            + (var14 - var18.lastY) * (var14 - var18.lastY)
                            + (var12 - var18.lastZ) * (var12 - var18.lastZ);
                        double var24 = var19.getDeltaMovement().lengthSqr();
                        AbstractArrow var21;
                        var20 = var24 > 1.0E-6 && (!(var19 instanceof AbstractArrow) || !(var21 = (AbstractArrow)var19).onGround());
                        if (var19 instanceof ExperienceOrb && var24 < 4.0E-4) {
                            var18.size = 0;
                            var20 = false;
                        }

                        float var27 = var18.style.halfWidth * 0.3F;
                        if (var20 && var29 > var27 * var27 && var6 - var18.lastSampleTime >= 0.33333334F) {
                            sparkles(var18, var16, var14, var12, Math.sqrt(var29));
                            var18.add(var16, var14, var12, var6);
                            var18.lastSampleTime = var6;
                            var18.lastX = var16;
                            var18.lastY = var14;
                            var18.lastZ = var12;
                        }
                    } else {
                        if (var18.size <= 0) {
                            continue;
                        }

                        int var28 = var18.index(0);
                        var16 = var18.xs[var28];
                        var14 = var18.ys[var28];
                        var12 = var18.zs[var28];
                    }

                    if (!(var7.distanceToSqr(var16, var14, var12) > 4096.0)) {
                        ribbon(var9, var8, var7, var18, var16, var14, var12, var20, var6);
                    }
                }
            }
        }
    }

    private static void ribbon(
        VertexConsumer var0, Matrix4f var1, Vec3 var2, MotionTrails.Trail var3, double var4, double var6, double var8, boolean var10, float var11
    ) {
        int var14 = 0;
        PX[var14] = var4;
        PY[var14] = var6;
        PZ[var14] = var8;
        PA[var14] = 0.0F;
        var14++;

        int var12;
        float var13;
        for (int var15 = 0;
            var15 < var3.size && var14 < PX.length && !((var13 = (var11 - var3.times[var12 = var3.index(var15)]) / var3.style.lifeTicks) >= 1.0F);
            var15++
        ) {
            if (var15 != 0
                || !var10
                || !(
                    (var3.xs[var12] - var4) * (var3.xs[var12] - var4)
                            + (var3.ys[var12] - var6) * (var3.ys[var12] - var6)
                            + (var3.zs[var12] - var8) * (var3.zs[var12] - var8)
                        < 1.0E-6
                )) {
                PX[var14] = var3.xs[var12];
                PY[var14] = var3.ys[var12];
                PZ[var14] = var3.zs[var12];
                PA[var14] = var13;
                var14++;
            }
        }

        if (var14 >= 2) {
            MotionTrails.Style var65 = var3.style;
            float var16 = 0.0F;
            var13 = 0.0F;
            float var17 = 0.0F;
            float var18 = 0.0F;
            float var19 = 0.0F;
            float var20 = 0.0F;
            float var21 = 0.0F;
            float var22 = 0.0F;
            float var23 = 0.0F;
            float var24 = 0.0F;
            boolean var25 = false;
            int var26 = LightmapUtil.FULL_BRIGHT;

            for (int var27 = 0; var27 < var14; var27++) {
                int var42 = Math.max(0, var27 - 1);
                int var43 = Math.min(var14 - 1, var27 + 1);
                double var44 = PY[var43] - PY[var42];
                double var36;
                double var38;
                double var40;
                double var46 = var44 * (var40 = PZ[var27] - var2.z) - (var38 = PZ[var43] - PZ[var42]) * (var36 = PY[var27] - var2.y);
                double var28;
                double var30;
                double var32;
                double var34;
                double var48 = Math.sqrt(
                    var46 * var46
                        + (var34 = var38 * (var32 = PX[var27] - var2.x) - (var30 = PX[var43] - PX[var42]) * var40) * var34
                        + (var28 = var30 * var36 - var44 * var32) * var28
                );
                if (!(var48 < 1.0E-9)) {
                    float var50 = (float)var27 / (var14 - 1);
                    float var51 = var65.halfWidth * (1.0F - var50);
                    var46 = var46 / var48 * var51;
                    var34 = var34 / var48 * var51;
                    var28 = var28 / var48 * var51;
                    float var52 = (1.0F - PA[var27]) * Mth.clamp((float)((Math.sqrt(var32 * var32 + var36 * var36 + var40 * var40) - 0.6) / 1.6), 0.0F, 1.0F);
                    float var53 = lerpChannel(var65.head, var65.tail, 16, var50);
                    float var54 = lerpChannel(var65.head, var65.tail, 8, var50);
                    float var55 = lerpChannel(var65.head, var65.tail, 0, var50);
                    float var56 = lerpChannel(var65.head, var65.tail, 24, var50) * var52;
                    float var57 = (float)(var32 - var46);
                    float var58 = (float)(var36 - var34);
                    float var59 = (float)(var40 - var28);
                    float var60 = (float)(var32 + var46);
                    float var61 = (float)(var36 + var34);
                    float var62 = (float)(var40 + var28);
                    if (var25) {
                        quad(
                            var0,
                            var1,
                            var16,
                            var13,
                            var17,
                            var18,
                            var19,
                            var20,
                            var60,
                            var61,
                            var62,
                            var57,
                            var58,
                            var59,
                            var21,
                            var22,
                            var23,
                            var24,
                            var53,
                            var54,
                            var55,
                            var56,
                            var26
                        );
                    }

                    var25 = true;
                    var16 = var57;
                    var13 = var58;
                    var17 = var59;
                    var18 = var60;
                    var19 = var61;
                    var20 = var62;
                    var21 = var53;
                    var22 = var54;
                    var23 = var55;
                    var24 = var56;
                }
            }
        }
    }

    private static float lerpChannel(int var0, int var1, int var2, float var3) {
        float var4 = (var0 >>> var2 & 0xFF) / 255.0F;
        float var5 = (var1 >>> var2 & 0xFF) / 255.0F;
        return var4 + (var5 - var4) * var3;
    }

    private static void quad(
        VertexConsumer var0,
        Matrix4f var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        float var12,
        float var13,
        float var14,
        float var15,
        float var16,
        float var17,
        float var18,
        float var19,
        float var20,
        float var21,
        int var22
    ) {
        vertex(var0, var1, var2, var3, var4, 0.5F, 0.0F, var14, var15, var16, var17, var22);
        vertex(var0, var1, var5, var6, var7, 0.5F, 1.0F, var14, var15, var16, var17, var22);
        vertex(var0, var1, var8, var9, var10, 0.5F, 1.0F, var18, var19, var20, var21, var22);
        vertex(var0, var1, var11, var12, var13, 0.5F, 0.0F, var18, var19, var20, var21, var22);
    }

    private static void vertex(
        VertexConsumer var0,
        Matrix4f var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        int var11
    ) {
        var0.addVertex(var1, var2, var3, var4).setColor(var7, var8, var9, var10).setUv(var5, var6).setOverlay(0).setLight(var11).setNormal(0.0F, 1.0F, 0.0F);
    }

    private static void sparkles(MotionTrails.Trail var0, double var1, double var3, double var5, double var7) {
        float var9 = var0.style.halfWidth > 0.1F ? 0.6F : 0.28F;
        if (!(var7 < 8.0)) {
            var0.sparkleCarry = 0.0F;
        } else {
            var0.sparkleCarry += (float)var7;
            int var11 = 32;

            while (var0.sparkleCarry >= var9 && var11-- > 0) {
                var0.sparkleCarry -= var9;
                float var12 = Fx.amount("arrow_trail", var1, var3, var5);
                if (!(Fx.RANDOM.nextFloat() > var12)) {
                    float var13 = var0.style.halfWidth * Fx.range(1.6F, 2.8F);
                    float var14 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
                    FxField.spawn(
                        Shape.GLOW,
                        var1 + Mth.cos(var14) * var13,
                        var3 + Mth.sin(var14) * var13,
                        var5 + Fx.signed(var13),
                        0.0F,
                        0.0F,
                        0.0F,
                        var0.style.halfWidth * Fx.range(1.2F, 2.2F),
                        var0.style.head | 0xFF000000,
                        0.0F,
                        0.0F,
                        0.0F,
                        0.0F,
                        Fx.RANDOM.nextInt(5) + 10,
                        true,
                        false
                    );
                }
            }
        }
    }

    private record Style(int head, int tail, float halfWidth, float lifeTicks, float anchor) {
    }

    private static final class Trail {
        final double[] xs;
        final double[] ys;
        final double[] zs;
        final float[] times;
        int head = -1;
        int size;
        MotionTrails.Style style;
        boolean touched = true;
        boolean alive = true;
        boolean burned;
        double lastX;
        double lastY;
        double lastZ;
        float sparkleCarry;
        float lastSampleTime = Float.NEGATIVE_INFINITY;

        Trail(MotionTrails.Style var1) {
            this.style = var1;
            int var2 = Math.max(8, (int)(var1.lifeTicks * 3.0F) + 2);
            this.xs = new double[var2];
            this.ys = new double[var2];
            this.zs = new double[var2];
            this.times = new float[var2];
        }

        void add(double var1, double var3, double var5, float var7) {
            this.head = (this.head + 1) % this.xs.length;
            this.xs[this.head] = var1;
            this.ys[this.head] = var3;
            this.zs[this.head] = var5;
            this.times[this.head] = var7;
            if (this.size < this.xs.length) {
                this.size++;
            }
        }

        int index(int var1) {
            int var2 = this.head - var1;
            return var2 < 0 ? var2 + this.xs.length : var2;
        }
    }
}
