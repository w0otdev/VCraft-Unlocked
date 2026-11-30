package com.vcraft.reborn.client.ambient;

import com.vcraft.reborn.client.interact.BlockPalette;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.interact.FxField;
import com.vcraft.reborn.client.interact.Material;
import com.vcraft.reborn.client.interact.Shape;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public final class BlockChangeFx {
    private BlockChangeFx() {
    }

    public static void changed(ClientLevel var0, BlockPos var1, BlockState var2, BlockState var3) {
        if (var2 != var3) {
            if (var2.getBlock() instanceof AbstractCauldronBlock && var3.getBlock() instanceof AbstractCauldronBlock) {
                if (var2.getBlock() != var3.getBlock() || levelOf(var2) != levelOf(var3)) {
                    cauldron(var0, var1, var2, var3);
                }
            } else if (var3.getBlock() instanceof ComposterBlock && var2.getBlock() instanceof ComposterBlock) {
                if (var3.getValue(ComposterBlock.LEVEL) > var2.getValue(ComposterBlock.LEVEL)) {
                    compost(var0, var1, var3);
                }
            } else if (var2.is(BlockTags.LOGS) && var3.is(BlockTags.LOGS) && var2.getBlock() != var3.getBlock()) {
                chips(var0, var1, var2, 10);
            } else if (var2.is(Blocks.PUMPKIN) && var3.is(Blocks.CARVED_PUMPKIN)) {
                chips(var0, var1, var2, 12);
            } else if (var2.is(Blocks.FARMLAND) && var3.is(Blocks.DIRT)) {
                chips(var0, var1, var2, 10);
            }
        }
    }

    private static int levelOf(BlockState var0) {
        return var0.hasProperty(LayeredCauldronBlock.LEVEL) ? var0.getValue(LayeredCauldronBlock.LEVEL) : 0;
    }

    private static void cauldron(ClientLevel var0, BlockPos var1, BlockState var2, BlockState var3) {
        BlockState var4 = var3.is(Blocks.CAULDRON) ? var2 : var3;
        double var5 = var1.getX() + 0.5;
        double var7 = var1.getY() + 0.9;
        double var9 = var1.getZ() + 0.5;
        float var11 = Fx.amount("item_use_debris", var5, var7, var9);
        int var12 = Fx.count(12.0F, var11);

        for (int var13 = 0; var13 < var12; var13++) {
            float var14 = Fx.signed(0.08F);
            float var15 = Fx.range(0.06F, 0.2F);
            float var16 = Fx.signed(0.08F);
            if (var4.is(Blocks.LAVA_CAULDRON)) {
                FxField.spawn(
                    Shape.GLOW,
                    var5 + Fx.signed(0.3F),
                    var7,
                    var9 + Fx.signed(0.3F),
                    var14,
                    var15,
                    var16,
                    Fx.range(0.06F, 0.1F),
                    Fx.RANDOM.nextBoolean() ? -19910 : -1748966,
                    0.05F,
                    0.02F,
                    0.0F,
                    0.0F,
                    20,
                    true,
                    true
                );
            } else if (var4.is(Blocks.POWDER_SNOW_CAULDRON)) {
                FxField.spawn(
                    Shape.FLAKE,
                    var5 + Fx.signed(0.3F),
                    var7,
                    var9 + Fx.signed(0.3F),
                    var14,
                    var15,
                    var16,
                    Material.SNOW.size,
                    -854017,
                    Material.SNOW,
                    40,
                    false,
                    true
                );
            } else {
                int var17 = 0xFF000000 | BiomeColors.getAverageWaterColor(var0, var1);
                FxField.spawn(
                    Shape.CUBE,
                    var5 + Fx.signed(0.3F),
                    var7,
                    var9 + Fx.signed(0.3F),
                    var14,
                    var15,
                    var16,
                    Fx.range(0.03F, 0.05F),
                    Fx.shade(var17, Fx.range(1.0F, 1.25F)),
                    0.06F,
                    0.02F,
                    0.0F,
                    0.0F,
                    18,
                    false,
                    true
                );
            }
        }
    }

    private static void compost(ClientLevel var0, BlockPos var1, BlockState var2) {
        double var3 = var1.getY() + 0.2 + var2.getValue(ComposterBlock.LEVEL).intValue() * 0.1;
        float var5 = Fx.amount("item_use_debris", var1.getX() + 0.5, var3, var1.getZ() + 0.5);
        int var6 = Fx.count(10.0F, var5);

        for (int var7 = 0; var7 < var6; var7++) {
            int var8 = BlockPalette.pick(Blocks.MOSS_BLOCK.defaultBlockState(), Fx.RANDOM);
            FxField.spawn(
                Shape.CUBE,
                var1.getX() + 0.5 + Fx.signed(0.3F),
                var3,
                var1.getZ() + 0.5 + Fx.signed(0.3F),
                Fx.signed(0.06F),
                Fx.range(0.08F, 0.2F),
                Fx.signed(0.06F),
                Material.MOSS.size * Fx.range(0.7F, 1.2F),
                Fx.shade(var8, Fx.range(0.85F, 1.15F)),
                Material.MOSS,
                Fx.RANDOM.nextInt(25) + 30,
                false,
                true
            );
        }
    }

    private static void chips(ClientLevel var0, BlockPos var1, BlockState var2, int var3) {
        double var4 = var1.getX() + 0.5;
        double var6 = var1.getY() + 0.5;
        double var8 = var1.getZ() + 0.5;
        float var10 = Fx.amount("item_use_debris", var4, var6, var8);
        int var11 = Fx.count(var3, var10);

        for (int var12 = 0; var12 < var11; var12++) {
            int var13 = BlockPalette.pick(var2, Fx.RANDOM);
            FxField.spawn(
                Shape.CUBE,
                var4 + Fx.signed(0.45F),
                var6 + Fx.signed(0.45F),
                var8 + Fx.signed(0.45F),
                Fx.signed(0.08F),
                Fx.range(0.04F, 0.15F),
                Fx.signed(0.08F),
                Material.SOLID.size * Fx.range(0.6F, 1.0F),
                Fx.shade(var13, Fx.range(0.85F, 1.1F)),
                Material.SOLID,
                Fx.RANDOM.nextInt(30) + 35,
                false,
                true
            );
        }
    }
}
