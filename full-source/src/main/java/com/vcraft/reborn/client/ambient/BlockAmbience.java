package com.vcraft.reborn.client.ambient;

import com.vcraft.reborn.client.interact.BlockPalette;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.interact.FxField;
import com.vcraft.reborn.client.interact.Material;
import com.vcraft.reborn.client.interact.Shape;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Direction.Plane;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class BlockAmbience {
    private static final int AMETHYST = -4158224;
    private static final int ANCHOR = -7317761;
    private static final int FIREFLY = -3148438;
    private static final int[] SCULK = new int[]{-13901588, -16738406, -16100000};
    private static final int[] PORTAL = new int[]{-11731028, -13985130, -12205832, -13859128, -8027974};
    private static final int[] BEACON = new int[]{-3746091, -6098196};
    private static final Set<BlockPos> beacons = new HashSet<>();

    private BlockAmbience() {
    }

    static void reset() {
        beacons.clear();
    }

    static void beaconLoaded(BlockPos var0) {
        beacons.add(var0.immutable());
    }

    static void beaconUnloaded(BlockPos var0) {
        beacons.remove(var0);
    }

    public static void sample(ClientLevel var0, BlockPos var1, BlockState var2) {
        if (var2.isAir()) {
            firefly(var0, var1);
        } else {
            if (!var2.is(Blocks.AMETHYST_BLOCK)
                && !var2.is(Blocks.BUDDING_AMETHYST)
                && !var2.is(Blocks.AMETHYST_CLUSTER)
                && !var2.is(Blocks.LARGE_AMETHYST_BUD)) {
                if (!var2.is(Blocks.SCULK) && !var2.is(Blocks.SCULK_VEIN)) {
                    if (var2.getBlock() instanceof RespawnAnchorBlock) {
                        if (var2.getValue(RespawnAnchorBlock.CHARGE) == 0 || Fx.RANDOM.nextInt(5) != 0) {
                            return;
                        }

                        Direction var8 = Plane.HORIZONTAL.getRandomDirection(var0.getRandom());
                        if (!var0.getBlockState(var1.relative(var8)).isAir()) {
                            return;
                        }

                        float var11 = Fx.amount("block_ambience", var1.getX(), var1.getY(), var1.getZ());
                        if (Fx.RANDOM.nextFloat() > var11) {
                            return;
                        }

                        Vec3 var13 = onFace(var1, var8, 0.03);
                        FxField.spawn(
                            Shape.GLOW,
                            var13.x,
                            var1.getY() + Fx.range(0.2F, 0.8F),
                            var13.z,
                            0.0F,
                            0.0F,
                            0.0F,
                            0.06F,
                            -7317761,
                            0.0012F,
                            0.01F,
                            0.0F,
                            0.0F,
                            60,
                            true,
                            false
                        );
                    } else if (var2.is(Blocks.END_PORTAL)) {
                        if (Fx.RANDOM.nextBoolean()) {
                            return;
                        }

                        float var9 = Fx.amount("block_ambience", var1.getX(), var1.getY(), var1.getZ());
                        if (Fx.RANDOM.nextFloat() > var9) {
                            return;
                        }

                        FxField.spawn(
                            Shape.GLOW,
                            var1.getX() + Fx.RANDOM.nextFloat(),
                            var1.getY() + 0.8,
                            var1.getZ() + Fx.RANDOM.nextFloat(),
                            0.0F,
                            Fx.range(0.02F, 0.06F),
                            0.0F,
                            Fx.range(0.03F, 0.06F),
                            PORTAL[Fx.RANDOM.nextInt(PORTAL.length)],
                            0.0F,
                            0.04F,
                            0.0F,
                            0.0F,
                            Fx.RANDOM.nextInt(30) + 20,
                            true,
                            false
                        );
                    } else if (var2.is(Blocks.FLOWERING_AZALEA_LEAVES)) {
                        if (Fx.RANDOM.nextInt(10) != 0 || !var0.getBlockState(var1.below()).isAir()) {
                            return;
                        }

                        float var10 = Fx.amount("block_ambience", var1.getX(), var1.getY(), var1.getZ());
                        if (Fx.RANDOM.nextFloat() > var10) {
                            return;
                        }

                        int var12 = BlockPalette.pick(Blocks.PINK_PETALS.defaultBlockState(), Fx.RANDOM);
                        FxField.spawn(
                            Shape.FLAKE,
                            var1.getX() + Fx.RANDOM.nextFloat(),
                            var1.getY() - 0.05,
                            var1.getZ() + Fx.RANDOM.nextFloat(),
                            Fx.signed(0.01F),
                            0.0F,
                            Fx.signed(0.01F),
                            Material.PETAL.size * 1.4F,
                            var12,
                            Material.PETAL,
                            Fx.RANDOM.nextInt(60) + 80,
                            false,
                            true
                        );
                    }
                } else {
                    if (Fx.RANDOM.nextInt(20) != 0) {
                        return;
                    }

                    if (!var0.getBlockState(var1.above()).isAir()) {
                        return;
                    }

                    float var7 = Fx.amount("block_ambience", var1.getX(), var1.getY(), var1.getZ());
                    if (Fx.RANDOM.nextFloat() > var7) {
                        return;
                    }

                    FxField.spawn(
                        Shape.GLOW,
                        var1.getX() + Fx.RANDOM.nextFloat(),
                        var1.getY() + 1.05,
                        var1.getZ() + Fx.RANDOM.nextFloat(),
                        Fx.signed(0.004F),
                        Fx.range(0.002F, 0.01F),
                        Fx.signed(0.004F),
                        Fx.range(0.025F, 0.04F),
                        SCULK[Fx.RANDOM.nextInt(SCULK.length)],
                        0.0F,
                        0.02F,
                        0.0F,
                        0.0F,
                        Fx.RANDOM.nextInt(80) + 40,
                        true,
                        false
                    );
                }
            } else {
                if (Fx.RANDOM.nextInt(5) != 0) {
                    return;
                }

                Direction var3 = Direction.getRandom(var0.getRandom());
                if (!var0.getBlockState(var1.relative(var3)).isAir()) {
                    return;
                }

                float var4 = Fx.amount("block_ambience", var1.getX(), var1.getY(), var1.getZ());
                if (Fx.RANDOM.nextFloat() > var4) {
                    return;
                }

                Vec3 var5 = onFace(var1, var3, 0.06);
                int var6 = FxField.spawn(
                    Shape.GLOW,
                    var5.x,
                    var5.y,
                    var5.z,
                    0.0F,
                    0.002F,
                    0.0F,
                    Fx.range(0.04F, 0.07F),
                    -4158224,
                    0.0F,
                    0.1F,
                    0.0F,
                    0.0F,
                    Fx.RANDOM.nextInt(60) + 30,
                    true,
                    false
                );
                FxField.pulse(var6);
            }
        }
    }

    private static void firefly(ClientLevel var0, BlockPos var1) {
        if (var1.getY() >= 50 && Fx.RANDOM.nextInt(300) == 0) {
            BlockState var3 = var0.getBlockState(var1.below());
            boolean var4 = var3.is(Blocks.GRASS_BLOCK) || var3.is(Blocks.SHORT_GRASS) || var3.is(BlockTags.FLOWERS);
            Holder var5 = var0.getBiome(var1);
            boolean var2 = var5.is(Biomes.SWAMP) || var5.is(Biomes.MANGROVE_SWAMP);
            if (var4 || var2) {
                if (var2 || Fx.RANDOM.nextInt(6) == 0) {
                    if (!var0.isBrightOutside() || var0.getBrightness(LightLayer.SKY, var1) <= 4) {
                        if (var0.getBrightness(LightLayer.BLOCK, var1) <= 5 && !var0.isRainingAt(var1)) {
                            if (((Biome)var5.value()).hasPrecipitation() && !(((Biome)var5.value()).getBaseTemperature() < 0.5F)) {
                                float var7 = Fx.amount("fireflies", var1.getX(), var1.getY(), var1.getZ());
                                if (!(Fx.RANDOM.nextFloat() > var7)) {
                                    int var8 = FxField.spawn(
                                        Shape.GLOW,
                                        var1.getX() + Fx.RANDOM.nextFloat(),
                                        var1.getY() + Fx.range(0.2F, 1.2F),
                                        var1.getZ() + Fx.RANDOM.nextFloat(),
                                        Fx.signed(0.02F),
                                        Fx.signed(0.01F),
                                        Fx.signed(0.02F),
                                        Fx.range(0.07F, 0.1F),
                                        -3148438,
                                        0.0F,
                                        0.01F,
                                        0.0F,
                                        0.0F,
                                        Fx.RANDOM.nextInt(80) + 100,
                                        true,
                                        false
                                    );
                                    FxField.swirl(var8);
                                    FxField.pulse(var8);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static Vec3 onFace(BlockPos var0, Direction var1, double var2) {
        double var4 = var0.getX() + 0.5 + var1.getStepX() * (0.5 + var2) + (var1.getStepX() == 0 ? Fx.signed(0.45F) : 0.0);
        double var6 = var0.getY() + 0.5 + var1.getStepY() * (0.5 + var2) + (var1.getStepY() == 0 ? Fx.signed(0.45F) : 0.0);
        double var8 = var0.getZ() + 0.5 + var1.getStepZ() * (0.5 + var2) + (var1.getStepZ() == 0 ? Fx.signed(0.45F) : 0.0);
        return new Vec3(var4, var6, var8);
    }

    static void tick(Minecraft var0) {
        ClientLevel var1 = var0.level;
        if (var1 != null && !beacons.isEmpty() && !var0.isPaused()) {
            Vec3 var2 = var0.gameRenderer.mainCamera().position();

            for (BlockPos var4 : beacons) {
                BeaconBlockEntity var5;
                BlockEntity var6;
                if (!(var2.distanceToSqr(var4.getX() + 0.5, var4.getY(), var4.getZ() + 0.5) > 4096.0)
                    && Fx.RANDOM.nextInt(3) == 0
                    && (var6 = var1.getBlockEntity(var4)) instanceof BeaconBlockEntity
                    && AmbientFx.beacon(var5 = (BeaconBlockEntity)var6)) {
                    float var7 = Fx.amount("block_ambience", var4.getX(), var4.getY(), var4.getZ());
                    if (!(Fx.RANDOM.nextFloat() > var7)) {
                        float var8 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
                        int var9 = FxField.spawn(
                            Shape.GLOW,
                            var4.getX() + 0.5 + Mth.cos(var8) * 0.3,
                            var4.getY() + 1.0 + Fx.range(0.0F, 2.0F),
                            var4.getZ() + 0.5 + Mth.sin(var8) * 0.3,
                            0.0F,
                            Fx.range(0.04F, 0.08F),
                            0.0F,
                            Fx.range(0.05F, 0.08F),
                            BEACON[Fx.RANDOM.nextInt(BEACON.length)],
                            -0.0015F,
                            0.0F,
                            0.0F,
                            0.0F,
                            Fx.RANDOM.nextInt(80) + 120,
                            true,
                            false
                        );
                        FxField.swirl(var9);
                    }
                }
            }
        }
    }
}
