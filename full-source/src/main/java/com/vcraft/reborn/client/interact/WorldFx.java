package com.vcraft.reborn.client.interact;

import com.vcraft.reborn.client.util.LightmapUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class WorldFx {
    private static final int HONEY = -1070806;
    private static final int LAVA_HOT = -19910;
    private static final int LAVA_DEEP = -1748966;
    private static final int FRAME_DUST = -856346;
    private static final int GLOW_FRAME_DUST = -7486;

    private WorldFx() {
    }

    private static ClientLevel clientLevel(Level var0) {
        return var0 instanceof ClientLevel ? (ClientLevel)var0 : null;
    }

    public static void bucketEmptied(Level var0, BlockPos var1, Fluid var2) {
        ClientLevel var7 = clientLevel(var0);
        if (var7 != null) {
            double var8 = var1.getX() + 0.5;
            double var3;
            double var5;
            float var10 = Fx.amount("bucket_splash", var8, var5 = var1.getY() + 0.6, var3 = var1.getZ() + 0.5);
            if (!(var10 <= 0.0F)) {
                FluidState var11 = var2.defaultFluidState();
                if (var11.is(FluidTags.WATER)) {
                    if (!Boolean.TRUE.equals(var7.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, var1))) {
                        int var15 = 0xFF000000 | BiomeColors.getAverageWaterColor(var7, var1);
                        int var16 = Fx.count(14.0F, var10);

                        for (int var14 = 0; var14 < var16; var14++) {
                            FxField.spawn(
                                Shape.CUBE,
                                var8 + Fx.signed(0.45F),
                                var5 + Fx.range(0.0F, 0.6F),
                                var3 + Fx.signed(0.45F),
                                Fx.signed(0.08F),
                                Fx.range(0.12F, 0.3F),
                                Fx.signed(0.08F),
                                Fx.range(0.03F, 0.06F),
                                Fx.shade(var15, Fx.range(0.95F, 1.25F)),
                                0.07F,
                                0.02F,
                                0.0F,
                                0.0F,
                                Fx.RANDOM.nextInt(15) + 15,
                                false,
                                true
                            );
                        }
                    }
                } else {
                    if (var11.is(FluidTags.LAVA)) {
                        int var12 = Fx.count(8.0F, var10);

                        for (int var13 = 0; var13 < var12; var13++) {
                            FxField.spawn(
                                Shape.GLOW,
                                var8 + Fx.signed(0.45F),
                                var5 + Fx.range(0.0F, 0.5F),
                                var3 + Fx.signed(0.45F),
                                Fx.signed(0.06F),
                                Fx.range(0.1F, 0.24F),
                                Fx.signed(0.06F),
                                Fx.range(0.07F, 0.12F),
                                Fx.RANDOM.nextBoolean() ? -19910 : -1748966,
                                0.06F,
                                0.02F,
                                0.0F,
                                0.0F,
                                Fx.RANDOM.nextInt(15) + 20,
                                true,
                                true
                            );
                            if (Fx.RANDOM.nextInt(2) == 0) {
                                var7.addParticle(ParticleTypes.SMOKE, var8 + Fx.signed(0.4F), var5 + 0.3, var3 + Fx.signed(0.4F), 0.0, 0.04, 0.0);
                            }
                        }
                    }
                }
            }
        }
    }

    public static void lavaTick(Level var0, BlockPos var1, FluidState var2) {
        if (var2.isSource() && Fx.RANDOM.nextInt(160) == 0) {
            ClientLevel var3 = clientLevel(var0);
            if (var3 != null && var3.getBlockState(var1.above()).isAir()) {
                double var4 = var1.getX() + Fx.range(0.2F, 0.8F);
                double var6 = var1.getY() + var2.getHeight(var3, var1) + 0.02;
                double var8 = var1.getZ() + Fx.range(0.2F, 0.8F);
                float var10 = Fx.amount("ambient_fluid", var4, var6, var8);
                if (!(Fx.RANDOM.nextFloat() > var10)) {
                    FxField.spawn(Shape.GLOW, var4, var6, var8, 0.0F, 0.0F, 0.0F, 0.22F, -1748966, 0.0F, 0.0F, 0.0F, 0.0F, 14, true, false);

                    for (int var11 = 0; var11 < 4; var11++) {
                        float var12 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
                        FxField.spawn(
                            Shape.GLOW,
                            var4,
                            var6 + 0.05,
                            var8,
                            Mth.cos(var12) * 0.05F,
                            Fx.range(0.12F, 0.2F),
                            Mth.sin(var12) * 0.05F,
                            0.06F,
                            -19910,
                            0.05F,
                            0.02F,
                            0.0F,
                            0.0F,
                            Fx.RANDOM.nextInt(10) + 12,
                            true,
                            true
                        );
                    }
                }
            }
        }
    }

    public static void ambientSample(ClientLevel var0, BlockPos var1) {
        ambientSample(var0, var1, var0.getBlockState(var1));
    }

    public static void ambientSample(ClientLevel var0, BlockPos var1, BlockState var2) {
        if (var2.is(Blocks.SEAGRASS) || var2.is(Blocks.TALL_SEAGRASS)) {
            if (Fx.RANDOM.nextInt(40) == 0) {
                float var3 = Fx.amount("ambient_fluid", var1.getX(), var1.getY(), var1.getZ());
                int var4 = Fx.count(Fx.range(3.0F, 7.0F), var3);

                for (int var5 = 0; var5 < var4; var5++) {
                    var0.addParticle(
                        ParticleTypes.BUBBLE,
                        var1.getX() + 0.5 + Fx.signed(0.2F),
                        var1.getY() + 0.3 + var5 * 0.15,
                        var1.getZ() + 0.5 + Fx.signed(0.2F),
                        0.0,
                        Fx.range(0.03F, 0.08F),
                        0.0
                    );
                }
            }
        }
    }

    public static void honeyHarvested(Level var0, BlockPos var1, Direction var2) {
        if (clientLevel(var0) != null) {
            double var3 = var1.getX() + 0.5 + var2.getStepX() * 0.52;
            double var5 = var1.getY() + 0.5;
            double var7 = var1.getZ() + 0.5 + var2.getStepZ() * 0.52;
            float var9 = Fx.amount("item_use_debris", var3, var5, var7);
            int var10 = Fx.count(10.0F, var9);

            for (int var11 = 0; var11 < var10; var11++) {
                FxField.spawn(
                    Shape.CUBE,
                    var3 + Fx.signed(0.3F),
                    var5 + Fx.signed(0.3F),
                    var7 + Fx.signed(0.3F),
                    var2.getStepX() * 0.03F + Fx.signed(0.02F),
                    Fx.range(-0.02F, 0.04F),
                    var2.getStepZ() * 0.03F + Fx.signed(0.02F),
                    Fx.range(0.04F, 0.07F),
                    Fx.shade(-1070806, Fx.range(0.9F, 1.1F)),
                    0.03F,
                    0.06F,
                    0.0F,
                    0.0F,
                    Fx.RANDOM.nextInt(40) + 50,
                    false,
                    true
                );
            }
        }
    }

    public static void blockWorked(Level var0, BlockPos var1, BlockState var2, Vec3 var3, Direction var4) {
        ClientLevel var5 = clientLevel(var0);
        if (var5 != null) {
            Material var6 = MaterialTable.of(var2);
            if (var6 != Material.NONE) {
                float var7 = Fx.amount("item_use_debris", var3.x, var3.y, var3.z);
                int var8 = Fx.count(10.0F, var7);
                int var9 = var6.tinted ? LightmapUtil.getBlockColor(var2, var5, var1, 0) : -1;

                for (int var10 = 0; var10 < var8; var10++) {
                    int var11 = Fx.shade(Fx.tint(BlockPalette.pick(var2, Fx.RANDOM), var9), Fx.range(0.85F, 1.05F));
                    FxField.spawn(
                        var6.shape == Shape.GLOW ? Shape.CUBE : var6.shape,
                        var3.x + Fx.signed(0.25F),
                        var3.y + 0.02,
                        var3.z + Fx.signed(0.25F),
                        var4.getStepX() * 0.08F + Fx.signed(0.05F),
                        Fx.range(0.08F, 0.18F),
                        var4.getStepZ() * 0.08F + Fx.signed(0.05F),
                        var6.size * Fx.range(0.6F, 1.0F),
                        var11,
                        var6,
                        Fx.RANDOM.nextInt(25) + 25,
                        false,
                        true
                    );
                }
            }
        }
    }

    public static void brushed(Level var0, BlockPos var1, BlockState var2, Vec3 var3, Direction var4) {
        if (clientLevel(var0) != null) {
            Material var5 = MaterialTable.of(var2);
            if (var5 != Material.NONE && Fx.RANDOM.nextInt(2) == 0) {
                float var6 = Fx.amount("item_use_debris", var3.x, var3.y, var3.z);
                int var7 = Fx.count(2.0F, var6);

                for (int var8 = 0; var8 < var7; var8++) {
                    FxField.spawn(
                        Shape.CUBE,
                        var3.x,
                        var3.y,
                        var3.z,
                        var4.getStepX() * 0.04F + Fx.signed(0.03F),
                        Fx.range(0.0F, 0.06F),
                        var4.getStepZ() * 0.04F + Fx.signed(0.03F),
                        Fx.range(0.025F, 0.045F),
                        Fx.shade(BlockPalette.pick(var2, Fx.RANDOM), Fx.range(0.9F, 1.1F)),
                        Material.POWDER,
                        Fx.RANDOM.nextInt(20) + 20,
                        false,
                        true
                    );
                }
            }
        }
    }

    public static void itemFrameTouched(Entity var0, boolean var1) {
        float var2 = Fx.amount("item_use_debris", var0.getX(), var0.getY(), var0.getZ());
        int var3 = Fx.count(5.0F, var2);
        AABB var4 = var0.getBoundingBox();
        Vec3 var5 = var4.getCenter();

        for (int var6 = 0; var6 < var3; var6++) {
            int var7 = var1 ? -7486 : -856346;
            FxField.spawn(
                Shape.CUBE,
                var5.x + Fx.signed((float)var4.getXsize() * 0.5F),
                var5.y + Fx.signed((float)var4.getYsize() * 0.5F),
                var5.z + Fx.signed((float)var4.getZsize() * 0.5F),
                Fx.signed(0.03F),
                Fx.range(0.0F, 0.05F),
                Fx.signed(0.03F),
                Fx.range(0.02F, 0.035F),
                var7,
                0.004F,
                0.08F,
                0.0F,
                0.0F,
                Fx.RANDOM.nextInt(15) + 15,
                var1,
                false
            );
        }
    }

    public static void redstoneClicked(Level var0, BlockPos var1) {
        if (clientLevel(var0) != null) {
            float var2 = Fx.amount("item_use_debris", var1.getX() + 0.5, var1.getY(), var1.getZ() + 0.5);
            int var3 = Fx.count(6.0F, var2);

            for (int var4 = 0; var4 < var3; var4++) {
                FxField.spawn(
                    Shape.GLOW,
                    var1.getX() + 0.5 + Fx.signed(0.3F),
                    var1.getY() + 0.15,
                    var1.getZ() + 0.5 + Fx.signed(0.3F),
                    0.0F,
                    Fx.range(0.015F, 0.035F),
                    0.0F,
                    Fx.range(0.05F, 0.08F),
                    -54758,
                    0.0F,
                    0.05F,
                    0.0F,
                    0.0F,
                    Fx.RANDOM.nextInt(10) + 12,
                    true,
                    false
                );
            }
        }
    }
}
