package com.vcraft.reborn.client.particles.projectile;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.interact.FxField;
import com.vcraft.reborn.client.interact.Shape;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.FxClock;
import com.vcraft.reborn.client.particles.Particles;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.util.LightmapUtil;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;

@Environment(EnvType.CLIENT)
public final class ProjectileSplats extends WorldEffect {
    private static final ProjectileSplats INSTANCE = new ProjectileSplats();
    private static final Identifier SNOWBALL_TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/snowball_splat.png");
    private static final Identifier EGG_TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/egg_splat.png");
    private static final int POP_TICKS = 3;
    private static final int HOLD_TICKS = 50;
    private static final int FADE_TICKS = 20;
    private static final int MAX_SPLATS = 48;
    private static final int DEDUPE_TICKS = 40;
    private static final double MAX_DIST = 64.0;
    private static final double OFFSET = 0.003;
    private static final double OFFSET_STEP = 4.0E-4;
    private static final int[] SNOW = new int[]{-1, -854017, -1839366};
    private static final int[] SHELL = new int[]{-1040, -594472, -1055800};
    private static final int[] YOLK = new int[]{-867792, -536502, -1529314};
    private final List<ProjectileSplats.Splat> splats = new ArrayList<>();
    private final Int2IntOpenHashMap burst = new Int2IntOpenHashMap();
    private int sequence;

    private ProjectileSplats() {
    }

    public static ProjectileSplats getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "projectile_splats";
    }

    @Override
    protected void clear() {
        this.splats.clear();
        this.burst.clear();
    }

    public void onBreakEvent(Projectile var1) {
        ClientLevel var3 = Particles.clientLevel(var1.level());
        if (this.enabled() && var3 != null) {
            Vec3 var4 = var1.position();
            Vec3 var5 = var1.getDeltaMovement();
            if (var5.lengthSqr() < 1.0E-6) {
                var5 = new Vec3(0.0, -0.5, 0.0);
            }

            BlockHitResult var2;
            if ((var2 = var3.clip(
                        new ClipContext(var4.subtract(var5.scale(0.5)), var4.add(var5.scale(1.5)), Block.COLLIDER, Fluid.NONE, CollisionContext.empty())
                    ))
                    .getType()
                == Type.BLOCK) {
                this.onImpact(var1, var2);
            } else {
                this.onImpact(var1, new EntityHitResult(var1, var4));
            }
        }
    }

    public void onImpact(Projectile var1, HitResult var2) {
        ClientLevel var5 = Particles.clientLevel(var1.level());
        if (this.enabled() && var5 != null && var2.getType() != Type.MISS) {
            int var6 = FxClock.ticks();
            int var7 = var1.getId();
            if (!this.burst.containsKey(var7) || var6 - this.burst.get(var7) > 40) {
                this.burst.put(var7, var6);
                boolean var8 = var1 instanceof ThrownEgg;
                Vec3 var9 = var2.getLocation();
                Direction var3;
                if (var2 instanceof BlockHitResult var4) {
                    var3 = var4.getDirection();
                } else {
                    var3 = null;
                }

                Direction var10 = var3;
                Vec3 var11 = var10 != null ? new Vec3(var10.getStepX(), var10.getStepY(), var10.getStepZ()) : var1.getDeltaMovement().reverse();
                if (var11.lengthSqr() < 1.0E-6) {
                    var11 = new Vec3(0.0, 1.0, 0.0);
                }

                var11 = var11.normalize();
                Vec3 var13 = var9.add(var11.scale(0.06));
                if (var8) {
                    eggBurst(var13, var11);
                } else {
                    snowBurst(var13, var11);
                }

                if (var2 instanceof BlockHitResult var14) {
                    this.addSplat(var5, var9, var14.getBlockPos(), var10, var8);
                }
            }
        }
    }

    private static void snowBurst(Vec3 var0, Vec3 var1) {
        float var2 = Fx.amount("projectile_splats", var0.x, var0.y, var0.z);
        int var3 = Fx.count(Fx.range(8.0F, 14.0F), var2);

        for (int var4 = 0; var4 < var3; var4++) {
            spawn(
                Shape.FLAKE,
                var0,
                var1,
                Fx.range(0.07F, 0.19F),
                Fx.range(0.05F, 0.085F),
                SNOW[Fx.RANDOM.nextInt(SNOW.length)],
                0.035F,
                0.06F,
                0.3F,
                0.6F,
                12 + Fx.RANDOM.nextInt(9)
            );
        }
    }

    private static void eggBurst(Vec3 var0, Vec3 var1) {
        float var3 = Fx.amount("projectile_splats", var0.x, var0.y, var0.z);
        int var4 = Fx.count(Fx.range(4.0F, 6.0F), var3);
        int var5 = Fx.count(Fx.range(3.0F, 5.0F), var3);

        for (int var2 = 0; var2 < var4; var2++) {
            spawn(
                Shape.FLAKE,
                var0,
                var1,
                Fx.range(0.08F, 0.2F),
                Fx.range(0.06F, 0.09F),
                SHELL[Fx.RANDOM.nextInt(SHELL.length)],
                0.045F,
                0.04F,
                0.35F,
                0.8F,
                14 + Fx.RANDOM.nextInt(8)
            );
        }

        for (int var6 = 0; var6 < var5; var6++) {
            spawn(
                Shape.CUBE,
                var0,
                var1,
                Fx.range(0.05F, 0.13F),
                Fx.range(0.04F, 0.065F),
                YOLK[Fx.RANDOM.nextInt(YOLK.length)],
                0.05F,
                0.03F,
                0.1F,
                0.0F,
                14 + Fx.RANDOM.nextInt(8)
            );
        }
    }

    private static void spawn(Shape var0, Vec3 var1, Vec3 var2, float var3, float var4, int var5, float var6, float var7, float var8, float var9, int var10) {
        double var17 = var2.x + Fx.signed(0.9F);
        double var13;
        double var15;
        double var19 = var17 * var2.x + (var15 = var2.y + Fx.signed(0.9F)) * var2.y + (var13 = var2.z + Fx.signed(0.9F)) * var2.z;
        if (var19 < 0.15) {
            var17 += var2.x * (0.15 - var19);
            var15 += var2.y * (0.15 - var19);
            var13 += var2.z * (0.15 - var19);
        }

        double var21 = Math.sqrt(var17 * var17 + var15 * var15 + var13 * var13);
        if (!(var21 < 1.0E-6)) {
            float var23 = (float)(var3 / var21);
            FxField.spawn(
                var0,
                var1.x,
                var1.y,
                var1.z,
                (float)var17 * var23,
                (float)var15 * var23 + 0.04F,
                (float)var13 * var23,
                var4,
                var5,
                var6,
                var7,
                var8,
                var9,
                var10,
                false,
                true
            );
        }
    }

    private void addSplat(ClientLevel var1, Vec3 var2, BlockPos var3, Direction var4, boolean var5) {
        Vec3 var6 = Minecraft.getInstance().gameRenderer.mainCamera().position();
        if (!(var6.distanceToSqr(var2) > 4096.0)) {
            ProjectileSplats.Splat var7 = new ProjectileSplats.Splat();
            double var8 = 0.003 + (this.sequence++ & 7) * 4.0E-4;
            var7.x = var2.x + var4.getStepX() * var8;
            var7.y = var2.y + var4.getStepY() * var8;
            var7.z = var2.z + var4.getStepZ() * var8;
            var7.block = var3.immutable();
            var7.face = var4;
            var7.half = Fx.range(0.35F, 0.6F) * 0.5F;
            var7.rotation = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
            var7.light = FaceDecals.light(var1, var7.x, var7.y, var7.z, var4);
            var7.egg = var5;
            if (this.splats.size() >= 48) {
                this.splats.remove(0);
            }

            this.splats.add(var7);
        }
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        int var3 = FxClock.ticks();
        if (!this.burst.isEmpty()) {
            this.burst.int2IntEntrySet().removeIf(var1x -> var3 - var1x.getIntValue() > 40);
        }

        this.splats.removeIf(var1x -> ++var1x.age >= 73 || var1x.age % 5 == 0 && !supported(var2, var1x.block));

        for (ProjectileSplats.Splat var5 : this.splats) {
            if (var5.age % 10 == 0) {
                var5.light = FaceDecals.light(var2, var5.x, var5.y, var5.z, var5.face);
            }
        }
    }

    private static boolean supported(ClientLevel var0, BlockPos var1) {
        if (!LightmapUtil.hasLoadedChunk(var0, var1)) {
            return false;
        }

        BlockState var2 = var0.getBlockState(var1);
        return !var2.isAir() && !var2.getCollisionShape(var0, var1).isEmpty();
    }

    @Override
    protected void render(Frame var1) {
        if (!this.splats.isEmpty()) {
            this.draw(var1, false);
            this.draw(var1, true);
        }
    }

    private void draw(Frame var1, boolean var2) {
        VertexConsumer var3 = null;

        for (ProjectileSplats.Splat var5 : this.splats) {
            if (var5.egg == var2 && var1.within(var5.x, var5.y, var5.z, 64.0)) {
                float var6 = var5.age + var1.partialTick;
                float var7 = var6 - 3.0F - 50.0F;
                float var8 = var7 <= 0.0F ? 1.0F : Math.max(0.0F, 1.0F - var7 / 20.0F);
                if (!(var8 <= 0.0F)) {
                    float var10 = Math.min(1.0F, var6 / 3.0F);
                    float var11 = 0.4F + 0.6F * (1.0F - (1.0F - var10) * (1.0F - var10));
                    if (var3 == null) {
                        var3 = var1.translucent(var2 ? EGG_TEXTURE : SNOWBALL_TEXTURE);
                    }

                    float var12 = var2 ? var8 : var8 * 0.85F;
                    FaceDecals.quad(var3, var1, var5.x, var5.y, var5.z, var5.face, var5.rotation, var5.half * var11, 1.0F, 1.0F, 1.0F, var12, var5.light);
                }
            }
        }
    }

    private static final class Splat {
        double x;
        double y;
        double z;
        BlockPos block;
        Direction face;
        float half;
        float rotation;
        int light;
        int age;
        boolean egg;
    }
}
