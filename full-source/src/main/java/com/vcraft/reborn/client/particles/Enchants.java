package com.vcraft.reborn.client.particles;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

@Environment(EnvType.CLIENT)
public final class Enchants {
    private Enchants() {
    }

    public static int level(ItemStack var0, ResourceKey<Enchantment> var1) {
        if (var0.isEmpty()) {
            return 0;
        }

        for (Entry var3 : var0.getEnchantments().entrySet()) {
            if (((Holder)var3.getKey()).is(var1)) {
                return var3.getIntValue();
            }
        }

        return 0;
    }
}
