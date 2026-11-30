package com.vcraft.reborn.client.interact;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material.Baked;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public final class ItemPalette {
    private static final int[] FALLBACK = new int[]{-3628960, -5207984, -2575240};
    private static final ItemStackRenderState SCRATCH = new ItemStackRenderState();
    private static final RandomSource PICK = RandomSource.create(0L);
    private static final int MAX_CACHED = 256;
    private static final Map<TextureAtlasSprite, int[]> CACHE = new IdentityHashMap<>();

    private ItemPalette() {
    }

    public static int[] of(ItemStack var0, ClientLevel var1) {
        TextureAtlasSprite var2 = particleSprite(var0, var1);
        if (var2 == null) {
            return FALLBACK;
        }

        int[] var3 = CACHE.get(var2);
        if (var3 == null) {
            if (CACHE.size() >= 256) {
                CACHE.clear();
            }

            var3 = BlockPalette.sample(var2, var2.contents().name().hashCode(), FALLBACK);
            CACHE.put(var2, var3);
        }

        return var3;
    }

    public static TextureAtlasSprite sprite(ItemStack var0, ClientLevel var1) {
        return particleSprite(var0, var1);
    }

    public static int pick(int[] var0, Random var1) {
        return var0[var1.nextInt(var0.length)];
    }

    private static TextureAtlasSprite particleSprite(ItemStack var0, ClientLevel var1) {
        try {
            Minecraft.getInstance().getItemModelResolver().updateForTopItem(SCRATCH, var0, ItemDisplayContext.GROUND, var1, null, 0);
            PICK.setSeed(0L);
            Baked var2 = SCRATCH.pickParticleMaterial(PICK);
            return var2 != null ? var2.sprite() : null;
        } catch (RuntimeException var3) {
            return null;
        }
    }
}
