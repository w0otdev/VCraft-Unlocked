package com.vcraft.reborn.client.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class LevelNumerals {
    private static final String[][] PLACES = new String[][]{
        {"", "M", "MM", "MMM"},
        {"", "C", "CC", "CCC", "CD", "D", "DC", "DCC", "DCCC", "CM"},
        {"", "X", "XX", "XXX", "XL", "L", "LX", "LXX", "LXXX", "XC"},
        {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"}
    };

    private LevelNumerals() {
    }

    public static String forKey(String var0) {
        for (LevelNumerals.Family var4 : LevelNumerals.Family.values()) {
            if (var0.startsWith(var4.prefix)) {
                Integer var5 = number(var0.substring(var4.prefix.length()));
                return var5 == null ? null : format((long)var5.intValue() + var4.offset);
            }
        }

        return null;
    }

    public static String format(long var0) {
        if (var0 >= 1L && var0 <= 3999L) {
            int var2 = (int)var0;
            return PLACES[0][var2 / 1000] + PLACES[1][var2 / 100 % 10] + PLACES[2][var2 / 10 % 10] + PLACES[3][var2 % 10];
        } else {
            return String.valueOf(var0);
        }
    }

    private static Integer number(String var0) {
        String var1 = !var0.startsWith("+") && !var0.startsWith("-") ? var0 : var0.substring(1);
        if (!var1.isEmpty() && var1.chars().allMatch(Character::isDigit) && var1.chars().allMatch(var0x -> var0x < 128)) {
            try {
                return Integer.parseInt(var0.startsWith("+") ? var1 : var0);
            } catch (NumberFormatException var4) {
                return null;
            }
        } else {
            return null;
        }
    }

    private enum Family {
        LEVEL("enchantment.level.", 0),
        POTENCY("potion.potency.", 1);

        final String prefix;
        final int offset;

        Family(String nullxx, int nullxxx) {
            this.prefix = nullxx;
            this.offset = nullxxx;
        }
    }
}
