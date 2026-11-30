package com.vcraft.reborn.client.interact.place;

import com.vcraft.reborn.client.util.LightmapUtil;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

@Environment(EnvType.CLIENT)
public final class HiddenBlocks {
    private static final Set<Long> HIDDEN = ConcurrentHashMap.newKeySet();
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    private HiddenBlocks() {
    }

    static void hide(BlockPos var0) {
        HIDDEN.add(var0.asLong());
    }

    static void show(BlockPos var0) {
        HIDDEN.remove(var0.asLong());
    }

    static void clear() {
        HIDDEN.clear();
    }

    public static boolean isHidden(BlockPos var0) {
        return !HIDDEN.isEmpty() && HIDDEN.contains(var0.asLong());
    }

    public static boolean isHidden(int var0, int var1, int var2) {
        return !HIDDEN.isEmpty() && HIDDEN.contains(BlockPos.asLong(var0, var1, var2));
    }

    public static boolean touches(SectionPos var0) {
        if (HIDDEN.isEmpty()) {
            return false;
        }

        int var1 = var0.minBlockX() - 1;
        int var2 = var0.minBlockY() - 1;
        int var3 = var0.minBlockZ() - 1;
        int var4 = var0.maxBlockX() + 1;
        int var5 = var0.maxBlockY() + 1;
        int var6 = var0.maxBlockZ() + 1;

        for (long var8 : HIDDEN) {
            int var10 = BlockPos.getX(var8);
            int var11 = BlockPos.getY(var8);
            int var12 = BlockPos.getZ(var8);
            if (var10 >= var1 && var10 <= var4 && var11 >= var2 && var11 <= var5 && var12 >= var3 && var12 <= var6) {
                return true;
            }
        }

        return false;
    }

    public static BlockAndTintGetter view(BlockAndTintGetter var0) {
        return new HiddenBlocks.View(var0);
    }

    private record View(BlockAndTintGetter base) implements BlockAndTintGetter {
        @Override
        public BlockState getBlockState(BlockPos var1) {
            return HiddenBlocks.isHidden(var1) ? HiddenBlocks.AIR : this.base.getBlockState(var1);
        }

        @Override
        public FluidState getFluidState(BlockPos var1) {
            return HiddenBlocks.isHidden(var1) ? Fluids.EMPTY.defaultFluidState() : this.base.getFluidState(var1);
        }

        @Override
        public BlockEntity getBlockEntity(BlockPos var1) {
            return HiddenBlocks.isHidden(var1) ? null : this.base.getBlockEntity(var1);
        }

        @Override
        public CardinalLighting cardinalLighting() {
            return this.base.cardinalLighting();
        }

        @Override
        public int getBlockTint(BlockPos var1, ColorResolver var2) {
            return this.base.getBlockTint(var1, var2);
        }

        @Override
        public LevelLightEngine getLightEngine() {
            return this.base.getLightEngine();
        }

        @Override
        public int getBrightness(LightLayer var1, BlockPos var2) {
            return HiddenBlocks.isHidden(var2) ? LightmapUtil.brightestNeighbour(this.base, var1, var2) : this.base.getBrightness(var1, var2);
        }

        @Override
        public int getHeight() {
            return this.base.getHeight();
        }

        @Override
        public int getMinY() {
            return this.base.getMinY();
        }
    }
}
