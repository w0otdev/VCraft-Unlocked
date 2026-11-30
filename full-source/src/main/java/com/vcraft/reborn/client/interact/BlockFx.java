package com.vcraft.reborn.client.interact;

import com.vcraft.reborn.client.util.LightmapUtil;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.PathBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

@Environment(EnvType.CLIENT)
public final class BlockFx {
    private static final int GRASS_BLADE_BASE = -4934476;
    static final int MIN_DEBRIS = 3;
    private static final Int2ObjectMap<BlockFx.Faller> fallers = new Int2ObjectOpenHashMap<>();
    private static final Int2ObjectMap<BlockFx.Faller> seen = new Int2ObjectOpenHashMap<>();

    private BlockFx() {
    }

    public static boolean onBlockDestroyed(ClientLevel var0, BlockPos var1, BlockState var2) {
        Material var8 = MaterialTable.of(var2);
        if (var8 == Material.NONE) {
            return false;
        }

        float var9 = Fx.amount("block_debris", var1.getX() + 0.5, var1.getY() + 0.5, var1.getZ() + 0.5);
        if (var9 <= 0.0F) {
            return false;
        }

        VoxelShape var10 = var2.getShape(var0, var1);
        AABB var11 = var10.isEmpty() ? new AABB(0.25, 0.0, 0.25, 0.75, 0.5, 0.75) : var10.bounds();
        double var12 = var11.getXsize() * var11.getYsize() * var11.getZsize();
        int var14 = Fx.count((float)(6.0 + 22.0 * var12) * var8.amount, var9);
        if (var14 >= 3 && FxField.size() + var14 <= 4096) {
            int var15 = var8.tinted ? LightmapUtil.getBlockColor(var2, var0, var1, 0) : -1;
            int var16 = var2.hasProperty(BlockStateProperties.POWER) ? var2.getValue(BlockStateProperties.POWER) : 15;
            double var17 = var1.getX() + (var11.minX + var11.maxX) * 0.5;
            double var19 = var1.getY() + (var11.minY + var11.maxY) * 0.5;
            double var21 = var1.getZ() + (var11.minZ + var11.maxZ) * 0.5;

            for (int var7 = 0; var7 < var14; var7++) {
                double var23 = var1.getX() + Mth.lerp(Fx.RANDOM.nextDouble(), var11.minX, var11.maxX);
                double var5 = var1.getY() + Mth.lerp(Fx.RANDOM.nextDouble(), var11.minY, var11.maxY);
                double var3 = var1.getZ() + Mth.lerp(Fx.RANDOM.nextDouble(), var11.minZ, var11.maxZ);
                spawnPiece(var8, var2, var23, var5, var3, var23 - var17, var5 - var19 + 0.35, var3 - var21, var15, var16, 1.0F);
            }

            if (var2.getBlock() instanceof GrassBlock || var2.getBlock() instanceof PathBlock) {
                int var29 = LightmapUtil.getBlockColor(Blocks.SHORT_GRASS.defaultBlockState(), var0, var1, 0);
                int var30 = Fx.count(6.0F, var9);

                for (int var24 = 0; var24 < var30; var24++) {
                    double var28 = var1.getX() + Fx.RANDOM.nextDouble();
                    double var27 = var1.getZ() + Fx.RANDOM.nextDouble();
                    double var25 = var1.getY() + var11.maxY;
                    FxField.spawn(
                        Shape.BLADE,
                        var28,
                        var25,
                        var27,
                        Fx.signed(0.06F),
                        Fx.range(0.08F, 0.18F),
                        Fx.signed(0.06F),
                        Material.BLADE.size * Fx.range(0.7F, 1.2F),
                        Fx.tint(Fx.shade(-4934476, Fx.range(0.8F, 1.1F)), var29),
                        Material.BLADE,
                        Fx.RANDOM.nextInt(40) + 40,
                        false,
                        true
                    );
                }
            }

            if (var8 == Material.METAL) {
                HeatFx.sparks(var17, var19, var21, Fx.count(4.0F, var9), 0.18F, 0.3F, false);
            }

            bubblesIfSubmerged(var0, var1, Fx.count(5.0F, var9));
            return true;
        } else {
            return false;
        }
    }

    private static void spawnPiece(
        Material var0, BlockState var1, double var2, double var4, double var6, double var8, double var10, double var12, int var14, int var15, float var16
    ) {
        double var17 = Math.sqrt(var8 * var8 + var10 * var10 + var12 * var12);
        if (var17 < 1.0E-4) {
            var8 = Fx.signed(1.0F);
            var10 = 0.5;
            var12 = Fx.signed(1.0F);
            var17 = Math.sqrt(var8 * var8 + var10 * var10 + var12 * var12);
        }

        float var19 = Fx.range(0.07F, 0.2F) * var0.speed * var16;
        float var20 = (float)(var8 / var17) * var19;
        float var21 = (float)(var10 / var17) * var19;
        float var22 = (float)(var12 / var17) * var19;
        if (var0 == Material.REDSTONE) {
            float var28 = var15 / 15.0F;
            int var29 = (int)(110.0F + 145.0F * var28);
            int var25 = (int)(8.0F + 40.0F * var28 * var28);
            int var26 = 0xFF000000 | var29 << 16 | var25 << 8 | 12;
            FxField.spawn(
                Shape.GLOW,
                var2,
                var4,
                var6,
                var20 * 0.4F,
                Math.abs(var21) * 0.4F + 0.02F,
                var22 * 0.4F,
                Fx.range(0.06F, 0.12F),
                var26,
                var0,
                Fx.RANDOM.nextInt(20) + 20,
                true,
                false
            );
        } else {
            int var23 = BlockPalette.pick(var1, Fx.RANDOM);
            var23 = Fx.shade(Fx.tint(var23, var14), Fx.range(0.88F, 1.08F));
            int var24 = var0.shape == Shape.CUBE ? Fx.RANDOM.nextInt(30) + 35 : Fx.RANDOM.nextInt(50) + 60;
            FxField.spawn(var0.shape, var2, var4, var6, var20, var21, var22, var0.size * Fx.range(0.7F, 1.3F), var23, var0, var24, false, true);
        }
    }

    public static void onBlockCracked(ClientLevel var0, BlockPos var1, Direction var2) {
        if (Fx.RANDOM.nextInt(3) == 0) {
            BlockState var3 = var0.getBlockState(var1);
            Material var4 = MaterialTable.of(var3);
            if (var4 != Material.NONE && var4 != Material.REDSTONE) {
                float var5 = Fx.amount("block_debris", var1.getX() + 0.5, var1.getY() + 0.5, var1.getZ() + 0.5);
                if (!(var5 <= 0.0F) && !(Fx.RANDOM.nextFloat() > var5)) {
                    AABB var6 = var3.getShape(var0, var1).isEmpty() ? new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0) : var3.getShape(var0, var1).bounds();
                    double var7 = var1.getX() + Mth.lerp(Fx.RANDOM.nextDouble(), var6.minX, var6.maxX);
                    double var9 = var1.getY() + Mth.lerp(Fx.RANDOM.nextDouble(), var6.minY, var6.maxY);
                    double var11 = var1.getZ() + Mth.lerp(Fx.RANDOM.nextDouble(), var6.minZ, var6.maxZ);
                    switch (var2) {
                        case UP:
                            var9 = var1.getY() + var6.maxY + 0.02;
                            break;
                        case DOWN:
                            var9 = var1.getY() + var6.minY - 0.02;
                            break;
                        case NORTH:
                            var11 = var1.getZ() + var6.minZ - 0.02;
                            break;
                        case SOUTH:
                            var11 = var1.getZ() + var6.maxZ + 0.02;
                            break;
                        case WEST:
                            var7 = var1.getX() + var6.minX - 0.02;
                            break;
                        case EAST:
                            var7 = var1.getX() + var6.maxX + 0.02;
                    }

                    int var13 = var4.tinted ? LightmapUtil.getBlockColor(var3, var0, var1, 0) : -1;
                    spawnPiece(
                        var4,
                        var3,
                        var7,
                        var9,
                        var11,
                        var2.getStepX() + Fx.signed(0.6F),
                        var2.getStepY() + 0.6,
                        var2.getStepZ() + Fx.signed(0.6F),
                        var13,
                        15,
                        0.6F
                    );
                }
            }
        }
    }

    private static void rustle(ClientLevel var0, Player var1) {
        double var4 = var1.getX() - var1.xo;
        double var2;
        double var6 = var4 * var4 + (var2 = var1.getZ() - var1.zo) * var2;
        if (!(var6 < 0.004)) {
            boolean var8 = var6 > 0.04 || var1.isSprinting();
            if (Fx.RANDOM.nextInt(var8 ? 3 : 6) == 0) {
                BlockPos var9 = var1.blockPosition();
                BlockState var10 = var0.getBlockState(var9);
                Material var11 = MaterialTable.of(var10);
                BlockPos var12 = var9;
                if (var11.rustles() || (var11 = MaterialTable.of(var10 = var0.getBlockState(var12 = var9.above()))).rustles()) {
                    float var13 = Fx.amount("plant_rustle", var1.getX(), var1.getY(), var1.getZ());
                    int var14 = Fx.count(var8 ? 3.0F : 1.5F, var13);
                    int var15 = var11.tinted ? LightmapUtil.getBlockColor(var10, var0, var12, 0) : -1;

                    for (int var16 = 0; var16 < var14; var16++) {
                        double var17 = var1.getX() + Fx.signed(0.3F);
                        double var19 = var1.getY() + Fx.range(0.1F, 0.6F);
                        double var21 = var1.getZ() + Fx.signed(0.3F);
                        int var23 = Fx.shade(Fx.tint(BlockPalette.pick(var10, Fx.RANDOM), var15), Fx.range(0.88F, 1.08F));
                        FxField.spawn(
                            var11.shape,
                            var17,
                            var19,
                            var21,
                            (float)var4 * 1.4F + Fx.signed(0.03F),
                            Fx.range(0.04F, 0.1F),
                            (float)var2 * 1.4F + Fx.signed(0.03F),
                            var11.size * Fx.range(0.6F, 1.0F),
                            var23,
                            var11,
                            Fx.RANDOM.nextInt(40) + 40,
                            false,
                            true
                        );
                    }
                }
            }
        }
    }

    private static void tickFallingBlocks(ClientLevel var0, Vec3 var1) {
        seen.clear();

        for (Entity var5 : var0.entitiesForRendering()) {
            if (!(var5 instanceof LivingEntity) && !(var5.distanceToSqr(var1) > 1024.0) && var5 instanceof FallingBlockEntity var6) {
                BlockState var7 = var6.getBlockState();
                BlockState var2 = var7;
                double var8 = var5.getY() - var5.yo;
                seen.put(var5.getId(), new BlockFx.Faller(var7, var5.getX(), var5.getY(), var5.getZ(), var8));
                Material var10 = MaterialTable.of(var2);
                if (var10 != Material.NONE && !(Fx.RANDOM.nextFloat() > Math.min(0.9, -var8 * 2.0))) {
                    float var11 = Fx.amount("falling_block_dust", var5.getX(), var5.getY(), var5.getZ());
                    int var12 = Fx.count(2.0F, var11);

                    for (int var13 = 0; var13 < var12; var13++) {
                        int var14 = Fx.shade(BlockPalette.pick(var2, Fx.RANDOM), Fx.range(0.85F, 1.05F));
                        FxField.spawn(
                            Shape.CUBE,
                            var5.getX() + Fx.signed(0.5F),
                            var5.getY() + Fx.range(0.3F, 1.0F),
                            var5.getZ() + Fx.signed(0.5F),
                            Fx.signed(0.02F),
                            (float)(-var8) * 0.3F,
                            Fx.signed(0.02F),
                            Material.POWDER.size * Fx.range(0.6F, 1.0F),
                            var14,
                            Material.POWDER,
                            Fx.RANDOM.nextInt(20) + 20,
                            false,
                            true
                        );
                    }
                }
            }
        }

        ObjectIterator var15 = fallers.int2ObjectEntrySet().iterator();

        while (var15.hasNext()) {
            Entry var16 = (Entry)var15.next();
            if (!seen.containsKey(var16.getIntKey())) {
                BlockFx.Faller var3 = (BlockFx.Faller)var16.getValue();
                var15.remove();
                BlockFx.Faller var17 = var3;
                BlockPos var18 = BlockPos.containing(var17.x, var17.y + 0.2, var17.z);
                if (!(var17.vy > -0.1)
                    && (
                        var0.getBlockState(var18).getBlock() == var17.state.getBlock()
                            || var0.getBlockState(var18.below()).getBlock() == var17.state.getBlock()
                    )) {
                    landingRing(var0, var3, var18);
                }
            }
        }

        fallers.putAll(seen);
    }

    private static void landingRing(ClientLevel var0, BlockFx.Faller var1, BlockPos var2) {
        float var3 = Fx.amount("falling_block_dust", var1.x, var1.y, var1.z);
        int var4 = Fx.count(16.0F, var3);
        float var5 = (float)Math.min(0.35, -var1.vy * 0.5);
        double var6 = var0.getBlockState(var2).getBlock() == var1.state.getBlock() ? var2.getY() + 0.05 : var2.getY() + 1.05;

        for (int var8 = 0; var8 < var4; var8++) {
            float var9 = (var8 + Fx.RANDOM.nextFloat() * 0.5F) / var4 * (float) (Math.PI * 2);
            float var10 = Mth.cos(var9);
            float var11 = Mth.sin(var9);
            int var12 = Fx.shade(BlockPalette.pick(var1.state, Fx.RANDOM), Fx.range(0.85F, 1.05F));
            FxField.spawn(
                Shape.CUBE,
                var1.x + var10 * 0.55,
                var6,
                var1.z + var11 * 0.55,
                var10 * var5 * Fx.range(0.6F, 1.0F),
                Fx.range(0.03F, 0.09F),
                var11 * var5 * Fx.range(0.6F, 1.0F),
                Material.POWDER.size * Fx.range(0.7F, 1.1F),
                var12,
                Material.POWDER,
                Fx.RANDOM.nextInt(20) + 25,
                false,
                true
            );
        }
    }

    private static void bubblesIfSubmerged(ClientLevel var0, BlockPos var1, int var2) {
        int var3 = 0;

        for (Direction var7 : Direction.values()) {
            if (var0.getFluidState(var1.relative(var7)).is(FluidTags.WATER)) {
                var3++;
            }
        }

        if (var3 >= 3) {
            for (int var8 = 0; var8 < var2; var8++) {
                var0.addParticle(
                    ParticleTypes.BUBBLE,
                    var1.getX() + Fx.RANDOM.nextDouble(),
                    var1.getY() + Fx.RANDOM.nextDouble(),
                    var1.getZ() + Fx.RANDOM.nextDouble(),
                    Fx.signed(0.05F),
                    Fx.range(0.05F, 0.15F),
                    Fx.signed(0.05F)
                );
            }
        }
    }

    public static void tick(Minecraft var0) {
        ClientLevel var1 = var0.level;
        if (var1 != null && !var0.isPaused()) {
            Vec3 var2 = var0.gameRenderer.mainCamera().position();

            for (Player var4 : var1.players()) {
                if (!var4.isSpectator() && !(var4.distanceToSqr(var2) > 1024.0)) {
                    rustle(var1, var4);
                }
            }

            tickFallingBlocks(var1, var2);
        } else {
            fallers.clear();
        }
    }

    private record Faller(BlockState state, double x, double y, double z, double vy) {
    }
}
