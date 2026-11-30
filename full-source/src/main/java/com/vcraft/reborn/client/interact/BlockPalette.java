package com.vcraft.reborn.client.interact;

import com.mojang.blaze3d.platform.NativeImage;
import com.vcraft.reborn.mixin.client.interact.SpriteImageAccess;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public final class BlockPalette {
    private static final int SAMPLES = 24;
    private static final int[] FALLBACK = new int[]{-7697782, -8750470, -6645094};
    private static final Map<BlockState, BlockPalette.Entry> CACHE = new IdentityHashMap<>();

    private BlockPalette() {
    }

    public static int[] of(BlockState var0) {
        TextureAtlasSprite var1 = particleSprite(var0);
        BlockPalette.Entry var2 = CACHE.get(var0);
        if (var2 == null || var2.sprite != var1) {
            var2 = new BlockPalette.Entry(var1, var1 == null ? FALLBACK : sample(var1, var0));
            CACHE.put(var0, var2);
        }

        return var2.colors;
    }

    public static int pick(BlockState var0, Random var1) {
        int[] var2 = of(var0);
        return var2[var1.nextInt(var2.length)];
    }

    public static void clear() {
        CACHE.clear();
    }

    private static TextureAtlasSprite particleSprite(BlockState var0) {
        try {
            return Minecraft.getInstance().getModelManager().getBlockStateModelSet().getParticleMaterial(var0).sprite();
        } catch (RuntimeException var2) {
            return null;
        }
    }

    public static int[] sample(TextureAtlasSprite var0, BlockState var1) {
        return sample(var0, var1.hashCode(), FALLBACK);
    }

    public static int[] sample(TextureAtlasSprite var0, int var1, int[] var2) {
        SpriteContents var4 = var0.contents();
        NativeImage var5 = ((SpriteImageAccess)var4).vcraft$sourceImage();
        if (var5 == null) {
            return var2;
        }

        int var6 = Math.min(var4.width(), var5.getWidth());
        int var7 = Math.min(var4.height(), var5.getHeight());
        if (var6 > 0 && var7 > 0) {
            int[] var8 = new int[var6 * var7];
            int var9 = 0;

            for (int var3 = 0; var3 < var7; var3++) {
                for (int var10 = 0; var10 < var6; var10++) {
                    int var11 = var5.getPixel(var10, var3);
                    if (var11 >>> 24 >= 176) {
                        var8[var9++] = var11 | 0xFF000000;
                    }
                }
            }

            if (var9 == 0) {
                return var2;
            }

            int var15 = Math.min(24, var9);
            int[] var16 = new int[var15];
            Random var17 = new Random(var1);
            int var12 = Math.max(1, var9 / var15);
            int var13 = var17.nextInt(var12);

            for (int var14 = 0; var14 < var15; var14++) {
                var16[var14] = var8[Math.min(var9 - 1, var13 + var14 * var12)];
            }

            return var16;
        } else {
            return var2;
        }
    }

    private static final class Entry {
        final TextureAtlasSprite sprite;
        final int[] colors;

        Entry(TextureAtlasSprite var1, int[] var2) {
            this.sprite = var1;
            this.colors = var2;
        }
    }
}
