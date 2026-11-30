package com.vcraft.reborn.client.particles.projectile;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.FxClock;
import com.vcraft.reborn.client.particles.Particles;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.util.LightmapUtil;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;

@Environment(EnvType.CLIENT)
public final class SplashPotionSplat extends WorldEffect {
    private static final SplashPotionSplat INSTANCE = new SplashPotionSplat();
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/splash.png");
    private static final int HOLD_TICKS = 40;
    private static final int FADE_TICKS = 10;
    private static final int IMPACT_MEMORY_TICKS = 40;
    private static final double IMPACT_MATCH_DISTANCE = 2.5;
    private static final double OFFSET = 0.003;
    private final List<SplashPotionSplat.Impact> impacts = new ArrayList<>();
    private final List<SplashPotionSplat.Stain> stains = new ArrayList<>();

    private SplashPotionSplat() {
    }

    public static SplashPotionSplat getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "splash_potion_splat";
    }

    @Override
    protected void clear() {
        this.impacts.clear();
        this.stains.clear();
    }

    public void onPotionImpact(AbstractThrownPotion var1, HitResult var2) {
        if (this.enabled() && Particles.clientLevel(var1.level()) != null && var2.getType() != Type.MISS) {
            Direction var3;
            if (var2 instanceof BlockHitResult var4) {
                var3 = var4.getDirection();
            } else {
                var3 = null;
            }

            Direction var5 = var3;
            this.impacts.add(new SplashPotionSplat.Impact(var2.getLocation(), var5, FxClock.ticks()));
        }
    }

    public void onPotionSplash(ClientLevel var1, BlockPos var2, int var3) {
        if (this.enabled()) {
            SplashPotionSplat.Impact var4 = this.takeImpact(var2);
            SplashPotionSplat.Stain var5 = new SplashPotionSplat.Stain();
            if (var4 != null && var4.face() != null) {
                Direction var11 = var4.face();
                var5.x = var4.location().x + var11.getStepX() * 0.003;
                var5.y = var4.location().y + var11.getStepY() * 0.003;
                var5.z = var4.location().z + var11.getStepZ() * 0.003;
                var5.face = var4.face();
            } else {
                double var6 = var4 != null ? var4.location().x : var2.getX() + 0.5;
                double var8 = var4 != null ? var4.location().z : var2.getZ() + 0.5;
                Double var10 = surfaceTop(var1, var2);
                if (var10 == null) {
                    return;
                }

                var5.x = var6;
                var5.y = var10 + 0.003;
                var5.z = var8;
                var5.face = Direction.UP;
            }

            var5.half = 0.7F * Fx.range(1.2F, 1.7F);
            var5.rotation = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
            var5.color = var3 & 16777215;
            var5.light = FaceDecals.light(var1, var5.x, var5.y, var5.z, var5.face);
            this.stains.add(var5);
        }
    }

    private SplashPotionSplat.Impact takeImpact(BlockPos var1) {
        Vec3 var2 = Vec3.atCenterOf(var1);
        SplashPotionSplat.Impact var3 = null;

        for (SplashPotionSplat.Impact var5 : this.impacts) {
            if (!(var5.location().distanceToSqr(var2) > 6.25) && (var3 == null || var5.tick() > var3.tick())) {
                var3 = var5;
            }
        }

        if (var3 != null) {
            this.impacts.remove(var3);
        }

        return var3;
    }

    private static Double surfaceTop(ClientLevel var0, BlockPos var1) {
        for (int var2 = 0; var2 >= -1; var2--) {
            BlockPos var4 = var1.offset(0, var2, 0);
            if (!LightmapUtil.hasLoadedChunk(var0, var4)) {
                return null;
            }

            BlockState var5 = var0.getBlockState(var4);
            VoxelShape var3;
            if (!var5.isAir() && !(var3 = var5.getCollisionShape(var0, var4)).isEmpty()) {
                return var4.getY() + var3.max(Axis.Y);
            }
        }

        return null;
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        int var3 = FxClock.ticks();
        Iterator var4 = this.impacts.iterator();

        while (var4.hasNext()) {
            if (var3 - ((SplashPotionSplat.Impact)var4.next()).tick() > 40) {
                var4.remove();
            }
        }

        this.stains.removeIf(var0 -> ++var0.age >= 50);
    }

    @Override
    protected void render(Frame var1) {
        if (!this.stains.isEmpty()) {
            VertexConsumer var2 = var1.translucent(TEXTURE);

            for (SplashPotionSplat.Stain var4 : this.stains) {
                if (var1.within(var4.x, var4.y, var4.z, 256.0)) {
                    float var5 = var4.age + var1.partialTick;
                    float var6 = var5 < 40.0F ? 1.0F : Math.max(0.0F, 1.0F - (var5 - 40.0F) / 10.0F);
                    FaceDecals.quad(
                        var2,
                        var1,
                        var4.x,
                        var4.y,
                        var4.z,
                        var4.face,
                        var4.rotation,
                        var4.half,
                        Quads.red(var4.color),
                        Quads.green(var4.color),
                        Quads.blue(var4.color),
                        var6,
                        var4.light
                    );
                }
            }
        }
    }

    private record Impact(Vec3 location, Direction face, int tick) {
    }

    private static final class Stain {
        double x;
        double y;
        double z;
        Direction face;
        float half;
        float rotation;
        int color;
        int light;
        int age;
    }
}
