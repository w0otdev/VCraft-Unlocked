package com.vcraft.reborn.client.interact;

import java.util.IdentityHashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.AzaleaBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.CaveVinesBlock;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.GrowingPlantBlock;
import net.minecraft.world.level.block.HangingRootsBlock;
import net.minecraft.world.level.block.HayBlock;
import net.minecraft.world.level.block.LeafLitterBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public final class MaterialTable {
    private static final Map<BlockState, Material> CACHE = new IdentityHashMap<>();

    private MaterialTable() {
    }

    public static Material of(BlockState var0) {
        Material var1 = CACHE.get(var0);
        if (var1 == null) {
            var1 = resolve(var0);
            CACHE.put(var0, var1);
        }

        return var1;
    }

    public static void clear() {
        CACHE.clear();
    }

    private static Material resolve(BlockState var0) {
        Block var1 = var0.getBlock();
        if (var0.isAir() || var1 instanceof LiquidBlock || var1 == Blocks.BARRIER || var1 == Blocks.LIGHT || var1 == Blocks.STRUCTURE_VOID) {
            return Material.NONE;
        }

        if (var1 instanceof RedstoneWireBlock || var1 instanceof RedstoneTorchBlock || var1 == Blocks.REDSTONE_BLOCK) {
            return Material.REDSTONE;
        }

        if (var1 instanceof SnowLayerBlock || var1 instanceof PowderSnowBlock || var1 == Blocks.SNOW_BLOCK) {
            return Material.SNOW;
        }

        if (var1 instanceof LeavesBlock || var1 instanceof LeafLitterBlock) {
            return Material.LEAF;
        }

        if (var1 instanceof FlowerBlock
            || var1 instanceof FlowerBedBlock
            || var1 instanceof CaveVinesBlock
            || var1 instanceof AzaleaBlock
            || var0.is(BlockTags.FLOWERS)) {
            return Material.PETAL;
        }

        if (var1 == Blocks.MOSS_BLOCK || var1 == Blocks.MOSS_CARPET || var1 == Blocks.PALE_MOSS_BLOCK || var1 == Blocks.PALE_MOSS_CARPET) {
            return Material.MOSS;
        }

        if (!(var1 instanceof VegetationBlock)
            && !(var1 instanceof VineBlock)
            && !(var1 instanceof MultifaceBlock)
            && !(var1 instanceof GrowingPlantBlock)
            && !(var1 instanceof SugarCaneBlock)
            && !(var1 instanceof BambooStalkBlock)
            && !(var1 instanceof HangingRootsBlock)
            && !(var1 instanceof WebBlock)
            && !(var1 instanceof HayBlock)) {
            if (var1 instanceof NetherPortalBlock || var0.getSoundType() == SoundType.GLASS) {
                return Material.SHARD;
            } else if (var1 instanceof AnvilBlock
                || var1 instanceof ChainBlock
                || var0.getSoundType() == SoundType.METAL
                || var0.getSoundType() == SoundType.CHAIN) {
                return Material.METAL;
            } else {
                return !(var1 instanceof FallingBlock)
                        && !(var1 instanceof BrushableBlock)
                        && !var0.is(BlockTags.SAND)
                        && var1 != Blocks.SOUL_SAND
                        && var1 != Blocks.SOUL_SOIL
                    ? Material.SOLID
                    : Material.POWDER;
            }
        } else {
            return Material.BLADE;
        }
    }
}
