package com.vcraft.reborn.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.cosmetic.Cosmetics;
import com.vcraft.reborn.client.cosmetic.ExplosionStyle;
import com.vcraft.reborn.client.render.compat.DeferredBuffers;
import com.vcraft.reborn.client.render.pipeline.VCraftRenderTypes;
import com.vcraft.reborn.client.util.LightmapUtil;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class TntExplosionBlastRenderer {
    private static final TntExplosionBlastRenderer INSTANCE = new TntExplosionBlastRenderer();
    private static final Identifier TEX_FIREBALL = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/explosion_fireball.png");
    private static final Identifier TEX_FIREBALL_NEON = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/explosion_fireball_neon.png");
    private static final Identifier TEX_FIREBALL_ANIME = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/explosion_fireball_anime.png");
    private static final Identifier TEX_SMOKE_ANIME = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/explosion_smoke_anime.png");
    private static final Identifier TEX_FIREBALL_PIXEL = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/explosion_fireball_pixel.png");
    private static final Identifier TEX_SMOKE_PIXEL = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/explosion_smoke_pixel.png");
    private static final Identifier TEX_RING_PIXEL = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/explosion_ring_pixel.png");
    private static final Identifier TEX_PIXEL_SQUARE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/pixel_square.png");
    private static final Identifier TEX_RING = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/explosion_ring.png");
    private static final Identifier TEX_GLOW = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/explosion_glow.png");
    private static final Identifier TEX_SMOKE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/explosion_smoke.png");
    private static final Identifier TEX_SCORCH = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/explosion_scorch.png");
    private static final int FIREBALL_COLS = 8;
    private static final int FIREBALL_ROWS = 4;
    private static final int FIREBALL_FRAMES = 32;
    private static final int MAX_FIRE_PUFFS = 200;
    private static final float FIRE_DRAG = 3.0F;
    private static final float FIRE_BUOYANCY = 1.5F;
    private static final float FLASH_LIFE_SEC = 0.18F;
    private static final float FIREBALL_LIFE_SEC = 0.7F;
    private static final float FAST_RING_LIFE_SEC = 0.55F;
    private static final float FAST_RING_SIZE_PER_RADIUS = 3.2F;
    private static final float SLOW_RING_LIFE_SEC = 2.0F;
    private static final float SLOW_RING_FADE_SEC = 1.9F;
    private static final float SLOW_RING_SIZE_PER_RADIUS = 4.5F;
    private static final float NEON_MID_RING_LIFE_SEC = 1.1F;
    private static final float NEON_MID_RING_SIZE_PER_RADIUS = 3.8F;
    private static final float NEON_IMPRINT_LIFE_SEC = 1.6F;
    private static final float NEON_PILLAR_LIFE_SEC = 0.45F;
    private static final float ANIME_SPEED_LINE_LIFE_SEC = 0.3F;
    private static final int ANIME_SPEED_LINES = 14;
    private static final float SCORCH_LIFE_SEC = 3.0F;
    private static final float SCORCH_FADE_SEC = 1.5F;
    private static final int MAX_SCORCHES = 32;
    private static final int MAX_SPARKS = 800;
    private static final int MAX_SMOKE = 400;
    private static final float SPARK_GRAVITY = 16.0F;
    private static final float SPARK_DRAG = 1.2F;
    private static final float SMOKE_DRAG = 1.8F;
    private static final float SMOKE_BUOYANCY = 0.6F;
    private static final float SHAKE_DECAY_PER_SEC = 1.4F;
    private static final float SHAKE_MAX_PITCH_DEG = 1.8F;
    private static final float SHAKE_MAX_YAW_DEG = 1.4F;
    private static final double MAX_DIST = 160.0;
    private static final double MAX_DIST2 = 25600.0;
    private static final double REDUCED_DETAIL_DIST = 48.0;
    private static final float MAX_FRAME_DT = 0.1F;
    private static final Queue<TntExplosionBlastRenderer.PendingBlast> pending = new ConcurrentLinkedQueue<>();
    private static final List<TntExplosionBlastRenderer.Explosion> explosions = new ArrayList<>();
    private static final List<TntExplosionBlastRenderer.Scorch> scorches = new ArrayList<>();
    private static final List<TntExplosionBlastRenderer.Spark> sparks = new ArrayList<>();
    private static final List<TntExplosionBlastRenderer.Smoke> smokes = new ArrayList<>();
    private static final List<TntExplosionBlastRenderer.FirePuff> firePuffs = new ArrayList<>();
    private static final Random random = new Random();
    private static final Vector3f planeRight = new Vector3f(1.0F, 0.0F, 0.0F);
    private static final Vector3f planeUp = new Vector3f(0.0F, 1.0F, 0.0F);
    private static double clock;
    private static long lastFrameNanos;
    private static volatile float shakeTrauma;
    private static volatile float shakePitch;
    private static volatile float shakeYaw;
    private static ClientLevel lastLevel;

    private TntExplosionBlastRenderer() {
    }

    public static TntExplosionBlastRenderer getInstance() {
        return INSTANCE;
    }

    public void registerEvents() {
        LevelRenderEvents.COLLECT_SUBMITS.register(this::onRenderWorldLast);
        ClientPlayConnectionEvents.DISCONNECT.register((var0, var1) -> {
            clearAll();
            lastLevel = null;
        });
    }

    public static void spawnBlast(double var0, double var2, double var4, float var6) {
        pending.add(new TntExplosionBlastRenderer.PendingBlast(var0, var2, var4, var6));
    }

    public static float shakePitch() {
        return shakePitch;
    }

    public static float shakeYaw() {
        return shakeYaw;
    }

    private void onRenderWorldLast(LevelRenderContext var1) {
        Minecraft var3 = Minecraft.getInstance();
        ClientLevel var4 = var3.level;
        if (var4 != null && var4 == lastLevel) {
            float var5 = advanceClock(var3);
            Camera var6 = var3.gameRenderer.mainCamera();
            Vec3 var7 = var6.position();

            TntExplosionBlastRenderer.PendingBlast var2;
            while ((var2 = pending.poll()) != null) {
                createExplosion(var3, var4, var7, var2);
            }

            if (var5 > 0.0F) {
                simulateSparks(var4, var5);
                simulateSmoke(var5);
                simulateFire(var5);
            }

            updateShake(var3, var5);
            if (!explosions.isEmpty() || !scorches.isEmpty() || !sparks.isEmpty() || !smokes.isEmpty() || !firePuffs.isEmpty()) {
                PoseStack var8 = var1.poseStack();
                DeferredBuffers var9 = DeferredBuffers.afterTerrain(var1.submitNodeCollector());
                if (var8 != null && var9 != null) {
                    Matrix4f var10 = var8.last().pose();
                    Quaternionf var11 = new Quaternionf(var6.rotation());
                    Vector3f var12 = new Vector3f(1.0F, 0.0F, 0.0F).rotate(var11);
                    Vector3f var13 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(var11);
                    expireExplosions();
                    if (!scorches.isEmpty()) {
                        renderScorches(VCraftRenderTypes.smoothTranslucentParticleConsumer(var9, TEX_SCORCH), var10, var7, var4);
                    }

                    if (smokes.stream().anyMatch(var0 -> var0.style == ExplosionStyle.CLASSIC || var0.style == ExplosionStyle.NEON)) {
                        renderSmoke(VCraftRenderTypes.smoothTranslucentParticleConsumer(var9, TEX_SMOKE), var10, var12, var13, var7, var4, null);
                    }

                    if (smokes.stream().anyMatch(var0 -> var0.style == ExplosionStyle.ANIME)) {
                        renderSmoke(
                            VCraftRenderTypes.smoothTranslucentParticleConsumer(var9, TEX_SMOKE_ANIME), var10, var12, var13, var7, var4, ExplosionStyle.ANIME
                        );
                    }

                    if (smokes.stream().anyMatch(var0 -> var0.style == ExplosionStyle.PIXEL)) {
                        renderSmoke(VCraftRenderTypes.translucentParticleConsumer(var9, TEX_SMOKE_PIXEL), var10, var12, var13, var7, var4, ExplosionStyle.PIXEL);
                    }

                    if (firePuffs.stream().anyMatch(var0 -> var0.style == ExplosionStyle.ANIME)) {
                        renderFire(
                            VCraftRenderTypes.smoothTranslucentParticleConsumer(var9, TEX_FIREBALL_ANIME), var10, var12, var13, var7, ExplosionStyle.ANIME
                        );
                    }

                    if (firePuffs.stream().anyMatch(var0 -> var0.style == ExplosionStyle.PIXEL)) {
                        renderFire(VCraftRenderTypes.translucentParticleConsumer(var9, TEX_FIREBALL_PIXEL), var10, var12, var13, var7, ExplosionStyle.PIXEL);
                    }

                    if (explosions.stream().anyMatch(var0 -> var0.style != ExplosionStyle.PIXEL)) {
                        renderShockwaves(VCraftRenderTypes.smoothAdditiveParticleConsumer(var9, TEX_RING), var10, var12, var13, var7, false);
                    }

                    if (explosions.stream().anyMatch(var0 -> var0.style == ExplosionStyle.PIXEL)) {
                        renderShockwaves(VCraftRenderTypes.additiveParticleConsumer(var9, TEX_RING_PIXEL), var10, var12, var13, var7, true);
                    }

                    if (!explosions.isEmpty() || !sparks.isEmpty()) {
                        VertexConsumer var14 = VCraftRenderTypes.smoothAdditiveParticleConsumer(var9, TEX_GLOW);
                        renderGlows(var14, var10, var12, var13, var7);
                        renderSparks(var14, var10, var7);
                    }

                    if (sparks.stream().anyMatch(var0 -> var0.style == ExplosionStyle.PIXEL)) {
                        renderPixelSparks(VCraftRenderTypes.additiveParticleConsumer(var9, TEX_PIXEL_SQUARE), var10, var12, var13, var7);
                    }

                    if (firePuffs.stream().anyMatch(var0 -> var0.style == ExplosionStyle.CLASSIC)) {
                        renderFire(VCraftRenderTypes.smoothAdditiveParticleConsumer(var9, TEX_FIREBALL), var10, var12, var13, var7, ExplosionStyle.CLASSIC);
                    }

                    if (firePuffs.stream().anyMatch(var0 -> var0.style == ExplosionStyle.NEON)) {
                        renderFire(VCraftRenderTypes.smoothAdditiveParticleConsumer(var9, TEX_FIREBALL_NEON), var10, var12, var13, var7, ExplosionStyle.NEON);
                    }
                }
            }
        } else {
            clearAll();
            lastLevel = var4;
        }
    }

    private static float advanceClock(Minecraft var0) {
        long var1 = System.nanoTime();
        float var3 = lastFrameNanos == 0L ? 0.0F : Math.min(0.1F, (float)(var1 - lastFrameNanos) / 1.0E9F);
        lastFrameNanos = var1;
        if (var0.isPaused()) {
            return 0.0F;
        }

        clock += var3;
        return var3;
    }

    private static void clearAll() {
        pending.clear();
        explosions.clear();
        scorches.clear();
        sparks.clear();
        smokes.clear();
        firePuffs.clear();
        lastFrameNanos = 0L;
        shakeTrauma = 0.0F;
        shakePitch = 0.0F;
        shakeYaw = 0.0F;
    }

    private static void createExplosion(Minecraft var0, ClientLevel var1, Vec3 var2, TntExplosionBlastRenderer.PendingBlast var3) {
        double var4 = var3.x - var2.x;
        double var6 = var3.y - var2.y;
        double var8 = var3.z - var2.z;
        double var10 = var4 * var4 + var6 * var6 + var8 * var8;
        if (!(var10 > 25600.0)) {
            double var12 = Math.sqrt(var10);
            float var14 = Mth.clamp(var3.radius, 1.0F, 12.0F);
            float var15 = var14 / 4.0F;
            Vec3 var16 = new Vec3(var3.x, var3.y, var3.z);
            boolean var17 = !var1.getFluidState(BlockPos.containing(var16)).isEmpty();
            BlockHitResult var18 = var1.clip(
                new ClipContext(var16, var16.subtract(0.0, var14 + 1.5, 0.0), Block.COLLIDER, Fluid.NONE, CollisionContext.empty())
            );
            boolean var19 = var18.getType() == Type.BLOCK;
            double var20 = var19 ? var18.getLocation().y : Double.NEGATIVE_INFINITY;
            ExplosionStyle var22 = Cosmetics.explosionStyle();
            if (var22 != ExplosionStyle.VANILLA) {
                Quaternionf var23 = new Quaternionf(var0.gameRenderer.mainCamera().rotation());
                planeRight.set(1.0F, 0.0F, 0.0F).rotate(var23);
                planeUp.set(0.0F, 1.0F, 0.0F).rotate(var23);
                explosions.add(
                    new TntExplosionBlastRenderer.Explosion(
                        var3.x, var3.y, var3.z, var14, clock, var19, var20, random.nextFloat() * (float) (Math.PI * 2), var22
                    )
                );
                addShake(var14, var12);
                float var24 = particleDensity(var0) * (var12 > 48.0 ? 0.5F : 1.0F);
                spawnFire(var16, var14, var15, var24, var22);
                if (!var17) {
                    if (var19 && var14 >= 2.0F && var22 != ExplosionStyle.PIXEL) {
                        addScorch(var3.x, var20, var3.z, var14);
                    }

                    spawnSparks(var16, var15, var19, var24, var22);
                    spawnSmoke(var16, var14, var15, var24, var22);
                }
            }
        }
    }

    private static float particleDensity(Minecraft var0) {
        ParticleStatus var1 = var0.options.particles().get();

        return switch (var1) {
            case ALL -> 1.0F;
            case DECREASED -> 0.5F;
            case MINIMAL -> 0.2F;
        };
    }

    private static void expireExplosions() {
        explosions.removeIf(var0 -> clock - var0.born >= 2.0);
        scorches.removeIf(var0 -> clock - var0.born >= 3.0);
    }

    private static void addShake(float var0, double var1) {
        float var3 = Math.min(1.0F, var0 / 4.0F);
        float var4 = 1.0F - FxDraw.smoothstep(var0 * 1.5F, var0 * 10.0F, (float)var1);
        shakeTrauma = Math.min(1.0F, shakeTrauma + var3 * var4 * 0.8F);
    }

    private static void updateShake(Minecraft var0, float var1) {
        float var2;
        shakeTrauma = var2 = Math.max(0.0F, shakeTrauma - var1 * 1.4F);
        float var3 = var2 * var2 * var0.options.screenEffectScale().get().floatValue();
        if (var3 <= 1.0E-4F) {
            shakePitch = 0.0F;
            shakeYaw = 0.0F;
        } else {
            float var4 = (float)clock;
            shakePitch = 1.8F * var3 * (Mth.sin(var4 * 23.1F) * 0.6F + Mth.sin(var4 * 37.7F + 1.3F) * 0.4F);
            shakeYaw = 1.4F * var3 * (Mth.sin(var4 * 19.3F + 2.1F) * 0.6F + Mth.sin(var4 * 31.9F + 0.4F) * 0.4F);
        }
    }

    private static void addScorch(double var0, double var2, double var4, float var6) {
        if (scorches.size() >= 32) {
            scorches.remove(0);
        }

        double var7 = var2 + 0.02 + scorches.size() % 8 * 0.002;
        scorches.add(new TntExplosionBlastRenderer.Scorch(var0, var7, var4, var6 * 1.6F, random.nextFloat() * (float) (Math.PI * 2), clock));
    }

    private static void spawnFire(Vec3 var0, float var1, float var2, float var3, ExplosionStyle var4) {
        if (var4 == ExplosionStyle.PIXEL) {
            if (firePuffs.size() < 200) {
                firePuffs.add(
                    new TntExplosionBlastRenderer.FirePuff(
                        var0.x, var0.y, var0.z, 0.0F, 0.0F, 0.0F, var1 * 2.2F, 1.1F, clock, 0.0F, 0.0F, random.nextBoolean(), var4
                    )
                );
            }
        } else {
            int var5 = Math.max(3, Math.round((5.0F + 4.0F * var2) * Mth.sqrt(var3)));

            for (int var6 = 0; var6 < var5 && firePuffs.size() < 200; var6++) {
                boolean var7 = var6 == 0;
                Vector3f var8 = randomUnit();
                var8.y = var8.y * 0.7F + 0.3F;
                var8.normalize();
                float var9 = var7 ? 0.0F : var1 * (0.1F + random.nextFloat() * 0.25F);
                float var10 = var7 ? 0.0F : var1 * (1.2F + random.nextFloat() * 1.0F);
                firePuffs.add(
                    new TntExplosionBlastRenderer.FirePuff(
                        var0.x + var8.x * var9,
                        var0.y + var8.y * var9,
                        var0.z + var8.z * var9,
                        var8.x * var10,
                        var8.y * var10,
                        var8.z * var10,
                        var1 * (var7 ? 1.5F : 0.8F + random.nextFloat() * 0.4F),
                        var7 ? 1.25F : 0.85F + random.nextFloat() * 0.45F,
                        clock + (var7 ? 0.0F : random.nextFloat() * 0.12F),
                        random.nextFloat() * (float) (Math.PI * 2),
                        (random.nextFloat() - 0.5F) * 1.2F,
                        random.nextBoolean(),
                        var4
                    )
                );
            }
        }
    }

    private static void spawnSparks(Vec3 var0, float var1, boolean var2, float var3, ExplosionStyle var4) {
        int var5 = Math.round(28.0F * var1 * var3);
        float var6 = Mth.sqrt(var1);

        for (int var7 = 0; var7 < var5 && sparks.size() < 800; var7++) {
            Vector3f var8;
            if (var4 == ExplosionStyle.PIXEL) {
                var8 = planeDir(var2);
            } else {
                var8 = randomUnit();
                if (var2) {
                    var8.y = Math.abs(var8.y) * 0.8F + 0.2F;
                }

                var8.normalize();
            }

            float var9 = (6.0F + random.nextFloat() * 16.0F) * var6;
            sparks.add(
                new TntExplosionBlastRenderer.Spark(
                    var0.x,
                    var0.y,
                    var0.z,
                    var8.x * var9,
                    var8.y * var9,
                    var8.z * var9,
                    0.5F + random.nextFloat() * 0.8F,
                    (0.05F + random.nextFloat() * 0.06F) * var6,
                    clock,
                    var4,
                    random.nextFloat()
                )
            );
        }
    }

    private static void spawnSmoke(Vec3 var0, float var1, float var2, float var3, ExplosionStyle var4) {
        boolean var5 = var4 == ExplosionStyle.PIXEL;
        int var6 = Math.round((var5 ? 8.0F : 16.0F) * var2 * var3);
        float var7 = Mth.sqrt(var2);

        for (int var8 = 0; var8 < var6 && smokes.size() < 400; var8++) {
            Vector3f var9 = var5 ? planeDir(true) : randomUnit();
            float var10 = random.nextFloat() * var1 * 0.5F;
            float var11 = (1.5F + random.nextFloat() * 3.0F) * var7;
            float var12 = 0.22F + random.nextFloat() * 0.12F;
            smokes.add(
                new TntExplosionBlastRenderer.Smoke(
                    var0.x + var9.x * var10,
                    var0.y + Math.abs(var9.y) * var10,
                    var0.z + var9.z * var10,
                    var9.x * var11,
                    Math.abs(var9.y) * var11 + 1.0F,
                    var9.z * var11,
                    var1 * 0.25F,
                    var1 * (0.6F + random.nextFloat() * 0.3F),
                    1.3F + random.nextFloat() * 0.8F,
                    clock + 0.05F + random.nextFloat() * 0.2F,
                    random.nextFloat() * (float) (Math.PI * 2),
                    (random.nextFloat() - 0.5F) * 0.8F,
                    var12,
                    random.nextInt(4),
                    var4
                )
            );
        }
    }

    private static Vector3f planeDir(boolean var0) {
        float var1 = random.nextFloat() * (float) (Math.PI * 2);
        float var2 = Mth.sin(var1);
        if (var0) {
            var2 = Math.abs(var2) * 0.8F + 0.2F;
        }

        return new Vector3f(planeRight).mul(Mth.cos(var1)).add(new Vector3f(planeUp).mul(var2)).normalize();
    }

    private static Vector3f randomUnit() {
        Vector3f var0 = new Vector3f();

        do {
            var0.set(random.nextFloat() * 2.0F - 1.0F, random.nextFloat() * 2.0F - 1.0F, random.nextFloat() * 2.0F - 1.0F);
        } while (var0.lengthSquared() > 1.0F || var0.lengthSquared() < 1.0E-4F);

        return var0.normalize();
    }

    private static void simulateSparks(ClientLevel var0, float var1) {
        float var2 = (float)Math.exp(-1.2F * var1);
        MutableBlockPos var3 = new MutableBlockPos();
        Iterator var4 = sparks.iterator();

        while (var4.hasNext()) {
            TntExplosionBlastRenderer.Spark var5 = (TntExplosionBlastRenderer.Spark)var4.next();
            if (clock - var5.born >= var5.life) {
                var4.remove();
            } else {
                var5.vx *= var2;
                var5.vz *= var2;
                var5.vy = var5.vy * var2 - 16.0F * var1;
                double var6 = var5.x + var5.vx * var1;
                double var8 = var5.y + var5.vy * var1;
                double var10 = var5.z + var5.vz * var1;
                var3.set(var6, var8, var10);
                if (!var0.getBlockState(var3).getCollisionShape(var0, var3).isEmpty()) {
                    if (var5.vy < 0.0F && Mth.floor(var5.y) > var3.getY()) {
                        var5.vy *= -0.35F;
                        var5.vx *= 0.6F;
                        var5.vz *= 0.6F;
                    } else {
                        var5.vx *= -0.3F;
                        var5.vz *= -0.3F;
                        var5.vy *= 0.5F;
                    }
                } else {
                    var5.x = var6;
                    var5.y = var8;
                    var5.z = var10;
                }
            }
        }
    }

    private static void simulateSmoke(float var0) {
        float var1 = (float)Math.exp(-1.8F * var0);
        Iterator var2 = smokes.iterator();

        while (var2.hasNext()) {
            TntExplosionBlastRenderer.Smoke var3 = (TntExplosionBlastRenderer.Smoke)var2.next();
            double var4 = clock - var3.born;
            if (var4 >= var3.life) {
                var2.remove();
            } else if (!(var4 < 0.0)) {
                var3.vx *= var1;
                var3.vz *= var1;
                var3.vy = var3.vy * var1 + 0.6F * var0;
                var3.x = var3.x + var3.vx * var0;
                var3.y = var3.y + var3.vy * var0;
                var3.z = var3.z + var3.vz * var0;
            }
        }
    }

    private static void simulateFire(float var0) {
        float var1 = (float)Math.exp(-3.0F * var0);
        Iterator var2 = firePuffs.iterator();

        while (var2.hasNext()) {
            TntExplosionBlastRenderer.FirePuff var3 = (TntExplosionBlastRenderer.FirePuff)var2.next();
            double var4 = clock - var3.born;
            if (var4 >= var3.life) {
                var2.remove();
            } else if (!(var4 < 0.0)) {
                var3.vx *= var1;
                var3.vz *= var1;
                var3.vy = var3.vy * var1 + 1.5F * var0;
                var3.x = var3.x + var3.vx * var0;
                var3.y = var3.y + var3.vy * var0;
                var3.z = var3.z + var3.vz * var0;
            }
        }
    }

    private static void renderScorches(VertexConsumer var0, Matrix4f var1, Vec3 var2, ClientLevel var3) {
        for (TntExplosionBlastRenderer.Scorch var5 : scorches) {
            float var6 = (float)(clock - var5.born);
            float var7 = 0.75F * FxDraw.smoothstep(0.0F, 0.3F, var6) * (1.0F - FxDraw.smoothstep(1.5F, 3.0F, var6));
            if (!(var7 <= 0.0F)) {
                int var8 = FxDraw.worldLight(var3, var5.x, var5.y + 0.5, var5.z);
                FxDraw.horizontalQuad(var0, var1, var2, var5.x, var5.y, var5.z, var5.size * 0.5F, var5.rotation, 1.0F, 1.0F, 1.0F, var7, 0.0F, 1.0F, var8);
            }
        }
    }

    private static void renderSmoke(VertexConsumer var0, Matrix4f var1, Vector3f var2, Vector3f var3, Vec3 var4, ClientLevel var5, ExplosionStyle var6) {
        for (TntExplosionBlastRenderer.Smoke var8 : smokes) {
            boolean var13 = var6 == null ? var8.style == ExplosionStyle.CLASSIC || var8.style == ExplosionStyle.NEON : var8.style == var6;
            boolean var14 = var13;
            boolean var15 = var14;
            if (var15) {
                boolean var16 = var8.style == ExplosionStyle.ANIME;
                boolean var17 = var8.style == ExplosionStyle.PIXEL;
                float var18 = (float)(clock - var8.born);
                if (!(var18 < 0.0F)) {
                    float var19 = var18 / var8.life;
                    float var20 = Mth.lerp(easeOutCubic(var19), var8.startSize, var8.endSize);
                    float var21 = 0.75F * FxDraw.smoothstep(0.0F, 0.12F, var18) * (1.0F - FxDraw.smoothstep(0.25F, 1.0F, var19));
                    float var22 = FxDraw.smoothstep(0.0F, 0.45F, var18);
                    float var9;
                    float var10;
                    float var11;
                    if (var17) {
                        var21 = 1.0F - FxDraw.smoothstep(0.85F, 1.0F, var19);
                        var20 *= 1.0F - 0.8F * FxDraw.smoothstep(0.65F, 1.0F, var19);
                        boolean var12 = var18 < 0.25F;
                        var11 = 1.0F;
                        var10 = var12 ? 0.8F : 1.0F;
                        var9 = var12 ? 0.55F : 1.0F;
                    } else if (var16) {
                        var21 = FxDraw.smoothstep(0.0F, 0.08F, var18) * (1.0F - FxDraw.smoothstep(0.85F, 1.0F, var19));
                        var20 *= 1.0F - 0.8F * FxDraw.smoothstep(0.65F, 1.0F, var19);
                        var11 = Mth.lerp(var22, 1.0F, 0.95F);
                        var10 = Mth.lerp(var22, 0.88F, 0.95F);
                        var9 = Mth.lerp(var22, 0.65F, 0.97F);
                    } else if (var8.style == ExplosionStyle.NEON) {
                        var21 *= 0.6F;
                        var11 = Mth.lerp(var22, 0.9F, var8.grey * 0.6F);
                        var10 = Mth.lerp(var22, 0.35F, var8.grey * 0.25F);
                        var9 = Mth.lerp(var22, 1.0F, var8.grey * 1.2F);
                    } else {
                        var11 = Mth.lerp(var22, 1.0F, var8.grey);
                        var10 = Mth.lerp(var22, 0.55F, var8.grey);
                        var9 = Mth.lerp(var22, 0.2F, var8.grey);
                    }

                    int var26 = FxDraw.worldLight(var5, var8.x, var8.y, var8.z);
                    int var23 = Math.round(15.0F * (1.0F - FxDraw.smoothstep(0.0F, 0.6F, var18)));
                    int var24 = LightmapUtil.pack(Math.max(LightmapUtil.block(var26), var23), LightmapUtil.sky(var26));
                    float var25 = var8.variant * 0.25F;
                    if (var17) {
                        FxDraw.billboard(
                            var0,
                            var1,
                            var2,
                            var3,
                            var4,
                            PixelFx.snap(var8.x),
                            PixelFx.snap(var8.y),
                            PixelFx.snap(var8.z),
                            PixelFx.snapHalf(var20 * 0.5F),
                            0.0F,
                            var11,
                            var10,
                            var9,
                            var21,
                            var25,
                            var25 + 0.25F,
                            var24
                        );
                    } else {
                        FxDraw.billboard(
                            var0,
                            var1,
                            var2,
                            var3,
                            var4,
                            var8.x,
                            var8.y,
                            var8.z,
                            var20 * 0.5F,
                            var8.rotation + var8.spin * var18,
                            var11,
                            var10,
                            var9,
                            var21,
                            var25,
                            var25 + 0.25F,
                            var24
                        );
                    }
                }
            }
        }
    }

    private static void renderShockwaves(VertexConsumer var0, Matrix4f var1, Vector3f var2, Vector3f var3, Vec3 var4, boolean var5) {
        for (TntExplosionBlastRenderer.Explosion var7 : explosions) {
            if (var7.style == ExplosionStyle.PIXEL == var5) {
                float var11 = (float)(clock - var7.born);
                boolean var12 = var7.style == ExplosionStyle.NEON;
                if (var5) {
                    float var10 = PixelFx.steppedAge(var11);
                    if (var10 < 0.55F) {
                        float var9 = var10 / 0.55F;
                        float var8 = PixelFx.snapHalf(var7.radius * 3.2F * easeOutExpo(var9) * 0.5F);
                        ring(var0, var1, var2, var3, var4, var7, 0.08, var8, 1.0F, 0.93F, 0.15F, var9 < 0.66F ? 1.0F : 0.5F);
                    }

                    if (var10 < 2.0F) {
                        float var17 = var10 / 2.0F;
                        float var14 = PixelFx.snapHalf(var7.radius * 4.5F * easeOutCirc(var17) * 0.5F);
                        ring(var0, var1, var2, var3, var4, var7, 0.06, var14, 1.0F, 1.0F, 1.0F, var17 < 0.5F ? 0.8F : 0.4F);
                    }
                } else {
                    if (var11 < 0.55F) {
                        float var21 = var11 / 0.55F;
                        float var18 = var7.radius * 3.2F * easeOutExpo(var21) * 0.5F;
                        float var15 = (float)Math.pow(1.0F - var21, 1.5);
                        if (var12) {
                            ring(var0, var1, var2, var3, var4, var7, 0.08, var18, 0.3F, 0.95F, 1.0F, var15);
                        } else if (var7.style == ExplosionStyle.ANIME) {
                            ring(var0, var1, var2, var3, var4, var7, 0.08, var18, 1.0F, 1.0F, 1.0F, 1.0F - var21);
                        } else {
                            ring(var0, var1, var2, var3, var4, var7, 0.08, var18, 1.0F, 0.8F, 0.55F, var15);
                        }
                    }

                    if (var12 && var11 < 1.1F) {
                        float var22 = var11 / 1.1F;
                        float var19 = var7.radius * 3.8F * easeOutCubic(var22) * 0.5F;
                        ring(var0, var1, var2, var3, var4, var7, 0.07, var19, 0.45F, 0.4F, 1.0F, (1.0F - var22) * 0.9F);
                    }

                    if (var11 < 2.0F) {
                        float var23 = var11 / 2.0F;
                        float var20 = var7.radius * 4.5F * easeOutCirc(var23) * 0.5F;
                        float var16 = 0.85F * Math.max(0.0F, 1.0F - Math.min(1.0F, var11 / 1.9F));
                        if (var12) {
                            ring(var0, var1, var2, var3, var4, var7, 0.06, var20, 1.0F, 0.3F, 0.95F, Math.min(1.0F, var16 * 1.15F));
                        } else if (var7.style == ExplosionStyle.ANIME) {
                            ring(var0, var1, var2, var3, var4, var7, 0.06, var20, 1.0F, 0.95F, 0.6F, var16);
                        } else {
                            ring(var0, var1, var2, var3, var4, var7, 0.06, var20, 1.0F, 1.0F, 1.0F, var16);
                        }
                    }

                    if (var12 && var7.grounded && var11 < 1.6F) {
                        float var24 = var11 / 1.6F;
                        FxDraw.horizontalQuad(
                            var0,
                            var1,
                            var4,
                            var7.x,
                            var7.groundY + 0.03,
                            var7.z,
                            var7.radius * 0.8F,
                            var7.rotation,
                            0.3F,
                            0.95F,
                            1.0F,
                            (1.0F - var24) * (1.0F - var24),
                            0.0F,
                            1.0F,
                            15728880
                        );
                    }
                }
            }
        }
    }

    private static void ring(
        VertexConsumer var0,
        Matrix4f var1,
        Vector3f var2,
        Vector3f var3,
        Vec3 var4,
        TntExplosionBlastRenderer.Explosion var5,
        double var6,
        float var8,
        float var9,
        float var10,
        float var11,
        float var12
    ) {
        if (!(var12 <= 0.0F) && !(var8 <= 0.0F)) {
            float var13 = var5.style == ExplosionStyle.PIXEL ? 0.0F : var5.rotation;
            if (var5.grounded && var5.style != ExplosionStyle.PIXEL) {
                FxDraw.horizontalQuad(var0, var1, var4, var5.x, var5.groundY + var6, var5.z, var8, var13, var9, var10, var11, var12, 0.0F, 1.0F, 15728880);
            } else {
                FxDraw.billboard(var0, var1, var2, var3, var4, var5.x, var5.y, var5.z, var8, var13, var9, var10, var11, var12, 0.0F, 1.0F, 15728880);
            }
        }
    }

    private static void renderGlows(VertexConsumer var0, Matrix4f var1, Vector3f var2, Vector3f var3, Vec3 var4) {
        Vector3f var5 = new Vector3f();
        Vector3f var6 = new Vector3f();
        Vector3f var7 = new Vector3f();

        for (TntExplosionBlastRenderer.Explosion var9 : explosions) {
            float var13 = (float)(clock - var9.born);
            boolean var14 = var9.style == ExplosionStyle.NEON;
            boolean var15 = var9.style == ExplosionStyle.ANIME;
            if (var9.style != ExplosionStyle.PIXEL) {
                if (!var15 && var13 < 0.7F) {
                    float var12 = var13 / 0.7F;
                    float var11 = var9.radius * 1.4F * (0.6F + 0.4F * easeOutCubic(var12)) * 0.5F;
                    float var10 = 0.9F * (float)Math.pow(1.0F - var12, 1.5);
                    if (var14) {
                        FxDraw.billboard(var0, var1, var2, var3, var4, var9.x, var9.y, var9.z, var11, 0.0F, 0.75F, 0.25F, 1.0F, var10, 0.0F, 1.0F, 15728880);
                    } else {
                        FxDraw.billboard(var0, var1, var2, var3, var4, var9.x, var9.y, var9.z, var11, 0.0F, 1.0F, 0.55F, 0.18F, var10, 0.0F, 1.0F, 15728880);
                    }
                }

                if (var13 < 0.18F) {
                    float var30 = var13 / 0.18F;
                    float var27 = var9.radius * 2.6F * 0.5F;
                    float var25 = (1.0F - var30) * (1.0F - var30);
                    if (var14) {
                        FxDraw.billboard(var0, var1, var2, var3, var4, var9.x, var9.y, var9.z, var27, 0.0F, 0.75F, 1.0F, 1.0F, var25, 0.0F, 1.0F, 15728880);
                    } else {
                        FxDraw.billboard(var0, var1, var2, var3, var4, var9.x, var9.y, var9.z, var27, 0.0F, 1.0F, 0.95F, 0.85F, var25, 0.0F, 1.0F, 15728880);
                    }
                }

                if (var15 && var13 < 0.3F) {
                    float var31 = var13 / 0.3F;
                    float var28 = easeOutCubic(var31);
                    float var26 = var9.radius * (0.4F + 1.6F * var28);
                    float var17 = var9.radius * (0.8F + 3.2F * var28);
                    Random var18 = new Random(Double.doubleToLongBits(var9.born));

                    for (int var19 = 0; var19 < 14; var19++) {
                        float var20 = var18.nextFloat() * (float) (Math.PI * 2);
                        float var21 = (var18.nextFloat() - 0.35F) * (float) Math.PI * 0.6F;
                        float var22 = Mth.cos(var20) * Mth.cos(var21);
                        float var23 = Mth.sin(var21);
                        float var24 = Mth.sin(var20) * Mth.cos(var21);
                        var5.set(var22, var23, var24).mul(var17 - var26);
                        FxDraw.streak(
                            var0,
                            var1,
                            var4,
                            var9.x + var22 * var17,
                            var9.y + var23 * var17,
                            var9.z + var24 * var17,
                            var5,
                            var9.radius * 0.035F * (1.0F - var31),
                            1.0F,
                            1.0F,
                            1.0F,
                            1.0F - var31,
                            15728880,
                            var6,
                            var7
                        );
                    }
                }

                float var29;
                float var32;
                if (var14 && var13 < 0.45F && (var29 = var9.radius * 1.8F * easeOutCubic(Math.min(1.0F, (var32 = var13 / 0.45F) * 2.0F))) > 0.01F) {
                    var5.set(0.0F, var29, 0.0F);
                    double var33 = var9.grounded ? var9.groundY : var9.y;
                    FxDraw.streak(
                        var0,
                        var1,
                        var4,
                        var9.x,
                        var33 + var29,
                        var9.z,
                        var5,
                        var9.radius * 0.09F * (1.0F - var32),
                        0.6F,
                        1.0F,
                        1.0F,
                        (1.0F - var32) * (1.0F - var32),
                        15728880,
                        var6,
                        var7
                    );
                }
            }
        }
    }

    private static void renderSparks(VertexConsumer var0, Matrix4f var1, Vec3 var2) {
        Vector3f var3 = new Vector3f();
        Vector3f var4 = new Vector3f();
        Vector3f var5 = new Vector3f();

        for (TntExplosionBlastRenderer.Spark var7 : sparks) {
            float var12;
            if (var7.style != ExplosionStyle.PIXEL && !((var12 = (float)((clock - var7.born) / var7.life)) < 0.0F) && !(var12 >= 1.0F)) {
                var3.set(var7.vx, var7.vy, var7.vz).mul(0.035F);
                if (var3.lengthSquared() < 0.0064F) {
                    if (var3.lengthSquared() < 1.0E-6F) {
                        var3.set(0.0F, 0.08F, 0.0F);
                    } else {
                        var3.normalize(0.08F);
                    }
                }

                float var8;
                float var9;
                float var10;
                if (var7.style == ExplosionStyle.NEON) {
                    float var11 = 1.0F - Math.min(1.0F, var12 * 3.0F);
                    var10 = Mth.lerp(var11, Mth.lerp(var7.tint, 0.2F, 1.0F), 1.0F);
                    var9 = Mth.lerp(var11, Mth.lerp(var7.tint, 0.95F, 0.25F), 1.0F);
                    var8 = Mth.lerp(var11, Mth.lerp(var7.tint, 1.0F, 0.95F), 1.0F);
                } else if (var7.style == ExplosionStyle.ANIME) {
                    var10 = 1.0F;
                    var9 = Mth.lerp(var12, 1.0F, 0.6F);
                    var8 = Mth.lerp(Math.min(1.0F, var12 * 2.0F), 0.85F, 0.15F);
                } else {
                    var10 = var12 < 0.5F ? 1.0F : Mth.lerp((var12 - 0.5F) * 2.0F, 1.0F, 0.8F);
                    var9 = var12 < 0.5F ? Mth.lerp(var12 * 2.0F, 0.9F, 0.5F) : Mth.lerp((var12 - 0.5F) * 2.0F, 0.5F, 0.15F);
                    var8 = var12 < 0.5F ? Mth.lerp(var12 * 2.0F, 0.6F, 0.1F) : 0.05F;
                }

                float var13 = 1.0F - var12 * var12;
                FxDraw.streak(var0, var1, var2, var7.x, var7.y, var7.z, var3, var7.width, var10, var9, var8, var13, 15728880, var4, var5);
            }
        }
    }

    private static void renderPixelSparks(VertexConsumer var0, Matrix4f var1, Vector3f var2, Vector3f var3, Vec3 var4) {
        for (TntExplosionBlastRenderer.Spark var6 : sparks) {
            float var10;
            if (var6.style == ExplosionStyle.PIXEL && !((var10 = (float)((clock - var6.born) / var6.life)) < 0.0F) && !(var10 >= 1.0F)) {
                float var7;
                float var8;
                float var9;
                if (var10 < 0.3F) {
                    var9 = 1.0F;
                    var8 = 0.95F;
                    var7 = 0.91F;
                } else if (var10 < 0.6F) {
                    var9 = 1.0F;
                    var8 = 0.93F;
                    var7 = 0.15F;
                } else if (var10 < 0.85F) {
                    var9 = 1.0F;
                    var8 = 0.64F;
                    var7 = 0.0F;
                } else {
                    var9 = 1.0F;
                    var8 = 0.0F;
                    var7 = 0.3F;
                }

                float var11 = PixelFx.texels(1 + (int)(var6.tint * 3.0F));
                FxDraw.billboard(
                    var0,
                    var1,
                    var2,
                    var3,
                    var4,
                    PixelFx.snap(var6.x),
                    PixelFx.snap(var6.y),
                    PixelFx.snap(var6.z),
                    var11,
                    0.0F,
                    var9,
                    var8,
                    var7,
                    1.0F,
                    0.0F,
                    1.0F,
                    15728880
                );
            }
        }
    }

    private static void renderFire(VertexConsumer var0, Matrix4f var1, Vector3f var2, Vector3f var3, Vec3 var4, ExplosionStyle var5) {
        for (TntExplosionBlastRenderer.FirePuff var7 : firePuffs) {
            if (var7.style == var5) {
                float var9 = (float)(clock - var7.born);
                if (!(var9 < 0.0F)) {
                    float var10 = Math.min(var9 / var7.life, 0.9999F);
                    float var11 = var10 * 31.0F;
                    int var12 = (int)var11;
                    int var13 = Math.min(var12 + 1, 31);
                    float var14 = var11 - var12;
                    float var15 = var7.size * 0.5F * (1.0F + 0.15F * var10);
                    float var16 = var7.rotation + var7.spin * var9;
                    if (var5 == ExplosionStyle.PIXEL) {
                        float var17 = Math.min(PixelFx.steppedAge(var9) / var7.life, 0.9999F);
                        fireFrame(var0, var1, var2, var3, var4, var7, PixelFx.snapHalf(var15), 0.0F, (int)(var17 * 31.0F), 1.0F);
                    } else if (var5 == ExplosionStyle.ANIME) {
                        fireFrame(var0, var1, var2, var3, var4, var7, var15, var16, var12, 1.0F);
                    } else {
                        fireFrame(var0, var1, var2, var3, var4, var7, var15, var16, var12, 1.0F - var14);
                        fireFrame(var0, var1, var2, var3, var4, var7, var15, var16, var13, var14);
                    }
                }
            }
        }
    }

    private static void fireFrame(
        VertexConsumer var0,
        Matrix4f var1,
        Vector3f var2,
        Vector3f var3,
        Vec3 var4,
        TntExplosionBlastRenderer.FirePuff var5,
        float var6,
        float var7,
        int var8,
        float var9
    ) {
        if (!(var9 <= 0.001F)) {
            float var10 = 0.125F;
            float var11 = 0.25F;
            float var12 = var8 % 8 * var10;
            float var13 = var8 / 8 * var11;
            float var14 = var5.mirrored ? var12 + var10 : var12;
            float var15 = var5.mirrored ? var12 : var12 + var10;
            boolean var16 = var5.style == ExplosionStyle.PIXEL;
            FxDraw.billboard(
                var0,
                var1,
                var2,
                var3,
                var4,
                var16 ? PixelFx.snap(var5.x) : var5.x,
                var16 ? PixelFx.snap(var5.y) : var5.y,
                var16 ? PixelFx.snap(var5.z) : var5.z,
                var6,
                var7,
                1.0F,
                1.0F,
                1.0F,
                var9,
                var14,
                var13,
                var15,
                var13 + var11,
                15728880
            );
        }
    }

    private static float easeOutCubic(float var0) {
        float var1 = 1.0F - var0;
        return 1.0F - var1 * var1 * var1;
    }

    private static float easeOutExpo(float var0) {
        return var0 >= 1.0F ? 1.0F : 1.0F - (float)Math.pow(2.0, -10.0 * var0);
    }

    private static float easeOutCirc(float var0) {
        return (float)Math.sqrt(1.0 - Math.pow(var0 - 1.0, 2.0));
    }

    private record Explosion(double x, double y, double z, float radius, double born, boolean grounded, double groundY, float rotation, ExplosionStyle style) {
    }

    private static final class FirePuff {
        double x;
        double y;
        double z;
        float vx;
        float vy;
        float vz;
        final float size;
        final float life;
        final double born;
        final float rotation;
        final float spin;
        final boolean mirrored;
        final ExplosionStyle style;

        FirePuff(
            double var1,
            double var3,
            double var5,
            float var7,
            float var8,
            float var9,
            float var10,
            float var11,
            double var12,
            float var14,
            float var15,
            boolean var16,
            ExplosionStyle var17
        ) {
            this.x = var1;
            this.y = var3;
            this.z = var5;
            this.vx = var7;
            this.vy = var8;
            this.vz = var9;
            this.size = var10;
            this.life = var11;
            this.born = var12;
            this.rotation = var14;
            this.spin = var15;
            this.mirrored = var16;
            this.style = var17;
        }
    }

    private record PendingBlast(double x, double y, double z, float radius) {
    }

    private record Scorch(double x, double y, double z, float size, float rotation, double born) {
    }

    private static final class Smoke {
        double x;
        double y;
        double z;
        float vx;
        float vy;
        float vz;
        final float startSize;
        final float endSize;
        final float life;
        final double born;
        final float rotation;
        final float spin;
        final float grey;
        final int variant;
        final ExplosionStyle style;

        Smoke(
            double var1,
            double var3,
            double var5,
            float var7,
            float var8,
            float var9,
            float var10,
            float var11,
            float var12,
            double var13,
            float var15,
            float var16,
            float var17,
            int var18,
            ExplosionStyle var19
        ) {
            this.x = var1;
            this.y = var3;
            this.z = var5;
            this.vx = var7;
            this.vy = var8;
            this.vz = var9;
            this.startSize = var10;
            this.endSize = var11;
            this.life = var12;
            this.born = var13;
            this.rotation = var15;
            this.spin = var16;
            this.grey = var17;
            this.variant = var18;
            this.style = var19;
        }
    }

    private static final class Spark {
        double x;
        double y;
        double z;
        float vx;
        float vy;
        float vz;
        final float life;
        final float width;
        final double born;
        final ExplosionStyle style;
        final float tint;

        Spark(
            double var1,
            double var3,
            double var5,
            float var7,
            float var8,
            float var9,
            float var10,
            float var11,
            double var12,
            ExplosionStyle var14,
            float var15
        ) {
            this.x = var1;
            this.y = var3;
            this.z = var5;
            this.vx = var7;
            this.vy = var8;
            this.vz = var9;
            this.life = var10;
            this.width = var11;
            this.born = var12;
            this.style = var14;
            this.tint = var15;
        }
    }
}
