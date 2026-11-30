package com.vcraft.reborn.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.render.compat.DeferredBuffers;
import com.vcraft.reborn.client.render.pipeline.VCraftRenderTypes;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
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
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class BloodKillRenderer {
    private static final BloodKillRenderer INSTANCE = new BloodKillRenderer();
    private static final Identifier TEX_DROP = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/blood_drop.png");
    private static final Identifier TEX_SPLAT = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/blood_splat.png");
    private static final Identifier TEX_MIST = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/explosion_smoke.png");
    private static final int MAX_DROPS = 600;
    private static final int MAX_SPLATS = 300;
    private static final int MAX_MIST = 120;
    private static final float GRAVITY = 22.0F;
    private static final float DROP_DRAG = 0.6F;
    private static final float DROP_MAX_LIFE = 2.5F;
    private static final float MIST_LIFE = 0.45F;
    private static final float SPLAT_LIFE = 10.0F;
    private static final double MAX_DIST2 = 9216.0;
    private static final List<BloodKillRenderer.Drop> drops = new ArrayList<>();
    private static final List<BloodKillRenderer.Mist> mists = new ArrayList<>();
    private static final List<BloodKillRenderer.Splat> splats = new ArrayList<>();
    private static final Random random = new Random();
    private static double clock;
    private static long lastFrameNanos;
    private static ClientLevel lastLevel;

    private BloodKillRenderer() {
    }

    public static BloodKillRenderer getInstance() {
        return INSTANCE;
    }

    public void registerEvents() {
        LevelRenderEvents.COLLECT_SUBMITS.register(this::onRenderWorldLast);
        ClientPlayConnectionEvents.DISCONNECT.register((var0, var1) -> {
            clearAll();
            lastLevel = null;
        });
    }

    public static void spawn(LivingEntity var0, Vec3 var1) {
        if (Config.particleEffectEnabled("kill_blood")) {
            Minecraft var2 = Minecraft.getInstance();
            ClientLevel var3 = var2.level;
            if (var3 != null) {
                BloodKillRenderer.BloodType var4 = BloodKillRenderer.BloodType.of(var0);
                AABB var5 = var0.getBoundingBox();
                Vec3 var6 = var5.getCenter();
                if (!(var2.gameRenderer.mainCamera().position().distanceToSqr(var6) > 9216.0)) {
                    float var7 = (float)(var5.getXsize() * var5.getYsize() * var5.getZsize());
                    float var8 = Mth.clamp((float)Math.cbrt(var7) / 0.85F, 0.5F, 3.0F);
                    float var9 = particleDensity(var2);
                    Vector3f var10 = new Vector3f((float)(var6.x - var1.x), 0.0F, (float)(var6.z - var1.z));
                    if (var10.lengthSquared() < 1.0E-4F) {
                        var10.set(random.nextFloat() - 0.5F, 0.0F, random.nextFloat() - 0.5F);
                    }

                    var10.normalize();
                    spawnMist(var6, var10, var8, var4);
                    if (!var0.isInWater()) {
                        spawnDrops(var5, var10, var8, var9, var4);
                        if (var4.decals) {
                            addGroundSplatUnder(var3, var6, var5, var8, var4);
                        }
                    }
                }
            }
        }
    }

    private static void spawnMist(Vec3 var0, Vector3f var1, float var2, BloodKillRenderer.BloodType var3) {
        int var4 = Math.min(120 - mists.size(), (int)(6.0F * var2));

        for (int var5 = 0; var5 < var4; var5++) {
            Vector3f var6 = randomUnit();
            float var7 = (2.0F + random.nextFloat() * 4.0F) * var2;
            float var8 = (var1.x * 0.7F + var6.x * 0.3F) * var7;
            float var9 = (0.3F + random.nextFloat() * 0.5F) * var7;
            float var10 = (var1.z * 0.7F + var6.z * 0.3F) * var7;
            float var11 = (0.4F + random.nextFloat() * 0.5F) * var2;
            mists.add(new BloodKillRenderer.Mist(var0.x, var0.y, var0.z, var8, var9, var10, var11, random.nextFloat() * (float) Math.PI * 2.0F, var3, clock));
        }
    }

    private static void spawnDrops(AABB var0, Vector3f var1, float var2, float var3, BloodKillRenderer.BloodType var4) {
        int var5 = Math.min(600 - drops.size(), (int)(40.0F * var2 * var3));
        Vec3 var6 = var0.getCenter();

        for (int var7 = 0; var7 < var5; var7++) {
            Vector3f var8 = randomUnit();
            float var9 = (3.0F + random.nextFloat() * 8.0F) * var2;
            float var10 = (var1.x * 0.6F + var8.x * 0.4F) * var9;
            float var11 = (0.2F + random.nextFloat() * 1.0F) * var9;
            float var12 = (var1.z * 0.6F + var8.z * 0.4F) * var9;
            float var13 = (0.04F + random.nextFloat() * 0.05F) * var2;
            double var14 = var6.x + (random.nextDouble() - 0.5) * var0.getXsize() * 0.5;
            double var16 = var6.y + (random.nextDouble() - 0.5) * var0.getYsize() * 0.5;
            double var18 = var6.z + (random.nextDouble() - 0.5) * var0.getZsize() * 0.5;
            drops.add(new BloodKillRenderer.Drop(var14, var16, var18, var10, var11, var12, var13, var4, clock));
        }
    }

    private static void addGroundSplatUnder(ClientLevel var0, Vec3 var1, AABB var2, float var3, BloodKillRenderer.BloodType var4) {
        BlockPos var5 = BlockPos.containing(var1.x, var2.minY - 0.1, var1.z);
        VoxelShape var6 = var0.getBlockState(var5).getCollisionShape(var0, var5);
        if (!var6.isEmpty()) {
            double var7 = var5.getY() + var6.max(Axis.Y);
            float var9 = (0.6F + random.nextFloat() * 0.5F) * var3;
            addSplat(var1.x, var7, var1.z, var9, var4);
        }
    }

    private static void addSplat(double var0, double var2, double var4, float var6, BloodKillRenderer.BloodType var7) {
        if (splats.size() >= 300) {
            splats.remove(0);
        }

        double var8 = var2 + 0.01 + splats.size() % 10 * 0.0015;
        float var10 = random.nextFloat() * (float) Math.PI * 2.0F;
        splats.add(new BloodKillRenderer.Splat(var0, var8, var4, var6, var10, random.nextInt(4), var7, clock));
    }

    private static float particleDensity(Minecraft var0) {
        ParticleStatus var1 = var0.options.particles().get();

        return switch (var1) {
            case ALL -> 1.0F;
            case DECREASED -> 0.5F;
            case MINIMAL -> 0.2F;
        };
    }

    private static Vector3f randomUnit() {
        Vector3f var0 = new Vector3f();

        do {
            var0.set(random.nextFloat() * 2.0F - 1.0F, random.nextFloat() * 2.0F - 1.0F, random.nextFloat() * 2.0F - 1.0F);
        } while (var0.lengthSquared() > 1.0F || var0.lengthSquared() < 1.0E-4F);

        return var0.normalize();
    }

    private void onRenderWorldLast(LevelRenderContext var1) {
        Minecraft var2 = Minecraft.getInstance();
        ClientLevel var3 = var2.level;
        if (var3 != null && var3 == lastLevel) {
            float var4 = advanceClock(var2);
            if (var4 > 0.0F) {
                simulateDrops(var3, var4);
                simulateMist(var4);
            }

            splats.removeIf(var0 -> clock - var0.born >= 10.0);
            if (!drops.isEmpty() || !mists.isEmpty() || !splats.isEmpty()) {
                PoseStack var5 = var1.poseStack();
                DeferredBuffers var6 = DeferredBuffers.afterTerrain(var1.submitNodeCollector());
                if (var5 != null && var6 != null) {
                    Camera var7 = var2.gameRenderer.mainCamera();
                    Vec3 var8 = var7.position();
                    Matrix4f var9 = var5.last().pose();
                    Quaternionf var10 = new Quaternionf(var7.rotation());
                    Vector3f var11 = new Vector3f(1.0F, 0.0F, 0.0F).rotate(var10);
                    Vector3f var12 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(var10);
                    if (!splats.isEmpty()) {
                        renderSplats(VCraftRenderTypes.smoothTranslucentParticleConsumer(var6, TEX_SPLAT), var9, var8, var3);
                    }

                    if (!mists.isEmpty()) {
                        renderMist(VCraftRenderTypes.smoothTranslucentParticleConsumer(var6, TEX_MIST), var9, var11, var12, var8, var3);
                    }

                    if (!drops.isEmpty()) {
                        renderDrops(VCraftRenderTypes.smoothTranslucentParticleConsumer(var6, TEX_DROP), var9, var11, var12, var8, var3);
                    }
                }
            }
        } else {
            clearAll();
            lastLevel = var3;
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
        drops.clear();
        mists.clear();
        splats.clear();
        lastFrameNanos = 0L;
    }

    private static void simulateDrops(ClientLevel var0, float var1) {
        float var2 = (float)Math.exp(-0.6F * var1);
        MutableBlockPos var3 = new MutableBlockPos();
        Iterator var4 = drops.iterator();

        while (var4.hasNext()) {
            BloodKillRenderer.Drop var5 = (BloodKillRenderer.Drop)var4.next();
            if (clock - var5.born >= 2.5) {
                var4.remove();
            } else {
                var5.vx *= var2;
                var5.vz *= var2;
                var5.vy = var5.vy * var2 - 22.0F * var1;
                double var6 = var5.x + var5.vx * var1;
                double var8 = var5.y + var5.vy * var1;
                double var10 = var5.z + var5.vz * var1;
                var3.set(var6, var8, var10);
                if (!var0.getFluidState(var3).isEmpty()) {
                    var4.remove();
                } else {
                    VoxelShape var12 = var0.getBlockState(var3).getCollisionShape(var0, var3);
                    if (!var12.isEmpty()) {
                        double var13 = var3.getY() + var12.max(Axis.Y);
                        if (var5.vy < 0.0F && var5.y >= var13 - 0.05 && var5.type.decals) {
                            float var15 = var5.size * (5.0F + random.nextFloat() * 5.0F);
                            addSplat(var6, var13, var10, var15, var5.type);
                        }

                        var4.remove();
                    } else {
                        var5.x = var6;
                        var5.y = var8;
                        var5.z = var10;
                    }
                }
            }
        }
    }

    private static void simulateMist(float var0) {
        float var1 = (float)Math.exp(-4.0F * var0);
        Iterator var2 = mists.iterator();

        while (var2.hasNext()) {
            BloodKillRenderer.Mist var3 = (BloodKillRenderer.Mist)var2.next();
            if (clock - var3.born >= 0.45F) {
                var2.remove();
            } else {
                var3.vx *= var1;
                var3.vy *= var1;
                var3.vz *= var1;
                var3.x = var3.x + var3.vx * var0;
                var3.y = var3.y + var3.vy * var0;
                var3.z = var3.z + var3.vz * var0;
            }
        }
    }

    private static void renderSplats(VertexConsumer var0, Matrix4f var1, Vec3 var2, ClientLevel var3) {
        float var4 = 0.25F;

        for (BloodKillRenderer.Splat var6 : splats) {
            float var7 = (float)(clock - var6.born);
            float var8 = 1.0F - FxDraw.smoothstep(7.0F, 10.0F, var7);
            float var9 = var6.type.splatAlpha * var8;
            if (!(var9 <= 0.0F)) {
                float var10 = 0.6F + 0.4F * FxDraw.smoothstep(0.0F, 0.1F, var7);
                int var11 = FxDraw.worldLight(var3, var6.x, var6.y + 0.1, var6.z);
                float var12 = var6.variant * var4;
                FxDraw.horizontalQuad(
                    var0,
                    var1,
                    var2,
                    var6.x,
                    var6.y,
                    var6.z,
                    var6.size * 0.5F * var10,
                    var6.rot,
                    var6.type.r,
                    var6.type.g,
                    var6.type.b,
                    var9,
                    var12,
                    var12 + var4,
                    var11
                );
            }
        }
    }

    private static void renderMist(VertexConsumer var0, Matrix4f var1, Vector3f var2, Vector3f var3, Vec3 var4, ClientLevel var5) {
        for (BloodKillRenderer.Mist var7 : mists) {
            float var8 = (float)(clock - var7.born);
            float var9 = var8 / 0.45F;
            float var10 = (1.0F - var9) * var7.type.mistAlpha * 0.6F;
            if (!(var10 <= 0.0F)) {
                float var11 = var7.size * (1.0F + var9 * 1.5F);
                int var12 = FxDraw.worldLight(var5, var7.x, var7.y, var7.z);
                FxDraw.billboard(
                    var0,
                    var1,
                    var2,
                    var3,
                    var4,
                    var7.x,
                    var7.y,
                    var7.z,
                    var11,
                    var7.roll,
                    var7.type.r,
                    var7.type.g,
                    var7.type.b,
                    var10,
                    0.0F,
                    1.0F,
                    0.0F,
                    1.0F,
                    var12
                );
            }
        }
    }

    private static void renderDrops(VertexConsumer var0, Matrix4f var1, Vector3f var2, Vector3f var3, Vec3 var4, ClientLevel var5) {
        for (BloodKillRenderer.Drop var7 : drops) {
            float var8 = (float)(clock - var7.born);
            float var9 = 1.0F - FxDraw.smoothstep(2.0F, 2.5F, var8);
            if (!(var9 <= 0.0F)) {
                int var10 = FxDraw.worldLight(var5, var7.x, var7.y, var7.z);
                FxDraw.billboard(
                    var0,
                    var1,
                    var2,
                    var3,
                    var4,
                    var7.x,
                    var7.y,
                    var7.z,
                    var7.size,
                    0.0F,
                    var7.type.r,
                    var7.type.g,
                    var7.type.b,
                    var9,
                    0.0F,
                    1.0F,
                    0.0F,
                    1.0F,
                    var10
                );
            }
        }
    }

    private record BloodType(float r, float g, float b, float splatAlpha, float mistAlpha, boolean decals) {
        static final BloodKillRenderer.BloodType RED = new BloodKillRenderer.BloodType(0.55F, 0.02F, 0.02F, 0.9F, 1.0F, true);
        static final BloodKillRenderer.BloodType ZOMBIE = new BloodKillRenderer.BloodType(0.32F, 0.06F, 0.03F, 0.9F, 1.0F, true);
        static final BloodKillRenderer.BloodType DROWNED = new BloodKillRenderer.BloodType(0.12F, 0.3F, 0.27F, 0.85F, 1.0F, true);
        static final BloodKillRenderer.BloodType BONE = new BloodKillRenderer.BloodType(0.86F, 0.84F, 0.78F, 0.55F, 1.2F, true);
        static final BloodKillRenderer.BloodType WITHER_BONE = new BloodKillRenderer.BloodType(0.16F, 0.16F, 0.16F, 0.7F, 1.2F, true);
        static final BloodKillRenderer.BloodType SLIME = new BloodKillRenderer.BloodType(0.35F, 0.78F, 0.25F, 0.85F, 0.8F, true);
        static final BloodKillRenderer.BloodType MAGMA = new BloodKillRenderer.BloodType(1.0F, 0.45F, 0.05F, 0.85F, 0.8F, true);
        static final BloodKillRenderer.BloodType ENDER = new BloodKillRenderer.BloodType(0.45F, 0.1F, 0.62F, 0.85F, 1.0F, true);
        static final BloodKillRenderer.BloodType CREEPER = new BloodKillRenderer.BloodType(0.22F, 0.55F, 0.18F, 0.85F, 1.0F, true);
        static final BloodKillRenderer.BloodType BLAZE = new BloodKillRenderer.BloodType(1.0F, 0.62F, 0.12F, 0.6F, 1.2F, false);
        static final BloodKillRenderer.BloodType IRON = new BloodKillRenderer.BloodType(0.55F, 0.55F, 0.57F, 0.0F, 1.2F, false);
        static final BloodKillRenderer.BloodType SNOW = new BloodKillRenderer.BloodType(0.92F, 0.96F, 1.0F, 0.8F, 1.2F, true);
        static final BloodKillRenderer.BloodType GHOST = new BloodKillRenderer.BloodType(0.9F, 0.9F, 0.92F, 0.6F, 1.0F, true);
        static final BloodKillRenderer.BloodType PHANTOM = new BloodKillRenderer.BloodType(0.33F, 0.43F, 0.65F, 0.85F, 1.0F, true);

        static BloodKillRenderer.BloodType of(LivingEntity var0) {
            if (var0 instanceof WitherSkeleton) {
                return WITHER_BONE;
            } else if (var0 instanceof AbstractSkeleton) {
                return BONE;
            } else if (var0 instanceof MagmaCube) {
                return MAGMA;
            } else if (var0 instanceof Slime) {
                return SLIME;
            } else if (var0 instanceof Enderman || var0 instanceof Endermite || var0 instanceof EnderDragon) {
                return ENDER;
            } else if (var0 instanceof Drowned) {
                return DROWNED;
            } else if (var0 instanceof Zombie) {
                return ZOMBIE;
            } else if (var0 instanceof Creeper) {
                return CREEPER;
            } else if (var0 instanceof Blaze) {
                return BLAZE;
            } else if (var0 instanceof IronGolem) {
                return IRON;
            } else if (var0 instanceof SnowGolem) {
                return SNOW;
            } else if (var0 instanceof Ghast) {
                return GHOST;
            } else {
                return var0 instanceof Phantom ? PHANTOM : RED;
            }
        }
    }

    private static final class Drop {
        double x;
        double y;
        double z;
        float vx;
        float vy;
        float vz;
        final float size;
        final BloodKillRenderer.BloodType type;
        final double born;

        Drop(double var1, double var3, double var5, float var7, float var8, float var9, float var10, BloodKillRenderer.BloodType var11, double var12) {
            this.x = var1;
            this.y = var3;
            this.z = var5;
            this.vx = var7;
            this.vy = var8;
            this.vz = var9;
            this.size = var10;
            this.type = var11;
            this.born = var12;
        }
    }

    private static final class Mist {
        double x;
        double y;
        double z;
        float vx;
        float vy;
        float vz;
        final float size;
        final float roll;
        final BloodKillRenderer.BloodType type;
        final double born;

        Mist(
            double var1,
            double var3,
            double var5,
            float var7,
            float var8,
            float var9,
            float var10,
            float var11,
            BloodKillRenderer.BloodType var12,
            double var13
        ) {
            this.x = var1;
            this.y = var3;
            this.z = var5;
            this.vx = var7;
            this.vy = var8;
            this.vz = var9;
            this.size = var10;
            this.roll = var11;
            this.type = var12;
            this.born = var13;
        }
    }

    private static final class Splat {
        final double x;
        final double y;
        final double z;
        final float size;
        final float rot;
        final int variant;
        final BloodKillRenderer.BloodType type;
        final double born;

        Splat(double var1, double var3, double var5, float var7, float var8, int var9, BloodKillRenderer.BloodType var10, double var11) {
            this.x = var1;
            this.y = var3;
            this.z = var5;
            this.size = var7;
            this.rot = var8;
            this.variant = var9;
            this.type = var10;
            this.born = var11;
        }
    }
}
