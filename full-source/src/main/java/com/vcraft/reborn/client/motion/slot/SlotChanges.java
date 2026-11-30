package com.vcraft.reborn.client.motion.slot;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@Environment(EnvType.CLIENT)
final class SlotChanges {
    private SlotChanges() {
    }

    static void apply(ItemStack[] var0, ItemStack[] var1, SlotMotion[] var2, int var3, int var4, long var5) {
        int var9 = var0.length;
        int[] var10 = null;
        int var11 = 0;

        for (int var12 = 0; var12 < var9; var12++) {
            if (!ItemStack.matches(var0[var12], var1[var12])) {
                if (var10 == null) {
                    var10 = new int[var9];
                }

                var10[var11++] = var12;
            }
        }

        if (var11 != 0) {
            boolean[] var19 = new boolean[var9];

            for (int var8 = 0; var8 < var11; var8++) {
                int var7 = var10[var8];

                for (int var13 = var8 + 1; var13 < var11; var13++) {
                    int var14 = var10[var13];
                    if (!var0[var7].isEmpty()
                        && !var0[var14].isEmpty()
                        && !var1[var7].isEmpty()
                        && !var1[var14].isEmpty()
                        && ItemStack.isSameItemSameComponents(var0[var7], var1[var14])
                        && ItemStack.isSameItemSameComponents(var0[var14], var1[var7])) {
                        var19[var7] = true;
                        var19[var14] = true;
                    }
                }
            }

            for (int var18 = 0; var18 < var11; var18++) {
                int var17 = var10[var18];
                ItemStack var20 = var0[var17];
                ItemStack var21 = var1[var17];
                SlotMotion var15 = var2[var17];
                if (!var20.isEmpty() && !var21.isEmpty()) {
                    if (onlyDurability(var20, var21)) {
                        if (var21.getDamageValue() > var20.getDamageValue()) {
                            var15.bump(var5);
                        }
                    } else if (ItemStack.isSameItemSameComponents(var20, var21)) {
                        var15.bump(var5);
                    } else {
                        boolean var16 = emptiedByUse(var20, var21);
                        if (!var19[var17] && (var16 || existedBefore(var0, var21))) {
                            if (var20.getCount() == var21.getCount() || var16) {
                                var15.bump(var5);
                            }

                            var15.clearGhost();
                        } else {
                            if (var17 != var4) {
                                var15.ghost(var20, var5);
                            }

                            if (var17 != var3) {
                                var15.popIn(var5);
                            }

                            var15.cancelBump();
                        }
                    }
                } else if (var21.isEmpty()) {
                    if (var17 != var4) {
                        var15.ghost(var20, var5);
                    }
                } else {
                    if (var17 != var3) {
                        var15.popIn(var5);
                    }

                    var15.clearGhost();
                }
            }
        }
    }

    private static boolean onlyDurability(ItemStack var0, ItemStack var1) {
        if (var0.getItem() == var1.getItem() && var0.getCount() == var1.getCount() && var0.isDamageableItem() && var0.getDamageValue() != var1.getDamageValue()
            )
         {
            ItemStack var2 = var0.copy();
            var2.setDamageValue(var1.getDamageValue());
            return ItemStack.isSameItemSameComponents(var2, var1);
        } else {
            return false;
        }
    }

    private static boolean existedBefore(ItemStack[] var0, ItemStack var1) {
        for (ItemStack var5 : var0) {
            if (!var5.isEmpty() && ItemStack.isSameItemSameComponents(var5, var1)) {
                return true;
            }
        }

        return false;
    }

    private static boolean emptiedByUse(ItemStack var0, ItemStack var1) {
        if (var1.is(Items.GLASS_BOTTLE)) {
            return var0.is(Items.POTION) || var0.is(Items.SPLASH_POTION) || var0.is(Items.LINGERING_POTION);
        } else if (var1.is(Items.BUCKET)) {
            return var0.is(Items.MILK_BUCKET);
        } else {
            return !var1.is(Items.BOWL)
                ? false
                : var0.is(Items.MUSHROOM_STEW) || var0.is(Items.RABBIT_STEW) || var0.is(Items.BEETROOT_SOUP) || var0.is(Items.SUSPICIOUS_STEW);
        }
    }
}
