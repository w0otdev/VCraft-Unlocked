package com.vcraft.reborn.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;

public final class LightmapUtil {
    public static final int FULL_BRIGHT = pack(15, 15);

    private LightmapUtil() {
    }

    public static int pack(int var0, int var1) {
        return var1 << 20 | var0 << 4;
    }

    public static int block(int var0) {
        return var0 >> 4 & 15;
    }

    public static int sky(int var0) {
        return var0 >> 20 & 15;
    }

    public static int getLightColor(BlockAndLightGetter var0, BlockPos var1) {
        if (var0 == null) {
            return FULL_BRIGHT;
        }

        int var2 = Math.max(var0.getBrightness(LightLayer.BLOCK, var1), var0.getBlockState(var1).getLightEmission());
        int var3 = var0.getBrightness(LightLayer.SKY, var1);
        return pack(var2, var3);
    }

    public static boolean hasLoadedChunk(ClientLevel var0, BlockPos var1) {
        return var0.getChunkSource().hasChunk(SectionPos.blockToSectionCoord(var1.getX()), SectionPos.blockToSectionCoord(var1.getZ()));
    }

    public static int brightestNeighbour(BlockAndLightGetter var0, LightLayer var1, BlockPos var2) {
        int var4 = 0;
        Direction[] var5 = Direction.values();
        int var6 = var5.length;
        int var7 = 0;

        Direction var3;
        while (var7 < var6 && (var4 = Math.max(var4, var0.getBrightness(var1, var2.relative(var3 = var5[var7])))) != 15) {
            var7++;
        }

        return var4;
    }

    public static int getEffectLight(ClientLevel var0, BlockPos var1) {
        if (!hasLoadedChunk(var0, var1)) {
            return 0;
        }

        int var2 = getLightColor(var0, var1);
        return var2 != 0 ? var2 : pack(brightestNeighbour(var0, LightLayer.BLOCK, var1), brightestNeighbour(var0, LightLayer.SKY, var1));
    }

    public static int getLightColorIfLoaded(ClientLevel var0, BlockPos var1) {
        return hasLoadedChunk(var0, var1) ? getLightColor(var0, var1) : 0;
    }

    public static int getBlockColor(BlockState var0, BlockAndLightGetter var1, BlockPos var2, int var3) {
        BlockTintSource var4 = Minecraft.getInstance().getBlockColors().getTintSource(var0, var3);
        if (var4 == null) {
            return -1;
        } else {
            return var1 instanceof BlockAndTintGetter var5 ? var4.colorInWorld(var0, var5, var2) : var4.color(var0);
        }
    }
}
