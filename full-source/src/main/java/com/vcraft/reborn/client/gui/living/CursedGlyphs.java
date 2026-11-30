package com.vcraft.reborn.client.gui.living;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.enchantment.Enchantment;

@Environment(EnvType.CLIENT)
public final class CursedGlyphs {
    private static final long WINDOW_MS = 480L;
    private static final int CACHE_SIZE = 64;
    private static final Map<CursedGlyphs.Key, Component> CACHE = new LinkedHashMap<CursedGlyphs.Key, Component>(64, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Entry<CursedGlyphs.Key, Component> var1) {
            return this.size() > 64;
        }
    };

    private CursedGlyphs() {
    }

    public static Component decorate(Holder<Enchantment> var0, int var1, Component var2) {
        if (LivingGuiSettings.cursedNames && var2 != null && var0.is(EnchantmentTags.CURSE)) {
            Minecraft var3 = Minecraft.getInstance();
            if (var3 != null && var3.isSameThread()) {
                String var4 = var2.getString();
                if (var4.isEmpty()) {
                    return var2;
                }

                long var5 = System.currentTimeMillis() / 480L;
                CursedGlyphs.Key var7 = new CursedGlyphs.Key(var4, var2.getStyle().hashCode(), var1, var5);
                Component var8 = CACHE.get(var7);
                if (var8 == null) {
                    var8 = corrupt(var2, var4, var1, var5);
                    CACHE.put(var7, var8);
                }

                return var8;
            } else {
                return var2;
            }
        } else {
            return var2;
        }
    }

    private static Component corrupt(Component var0, String var1, int var2, long var3) {
        int var5 = 0;

        for (int var6 = 0; var6 < var1.length(); var6++) {
            if (!Character.isWhitespace(var1.charAt(var6))) {
                var5++;
            }
        }

        if (var5 == 0) {
            return var0;
        }

        long var17 = mix(var1.hashCode() * -7046029254386353131L ^ var2 * -4417276706812531889L ^ var3);
        float var8 = 0.11F + (float)(var17 >>> 40 & 255L) / 255.0F * 0.06F;
        int var9 = Math.max(1, Math.round(var5 * var8));
        boolean[] var10 = new boolean[var1.length()];
        long var11 = var17;
        int var13 = 0;
        int var14 = 0;

        while (var13 < var9 && var14++ < 64) {
            int var15 = (int)Long.remainderUnsigned(var11 = mix(var11 + 7146057691288625177L), var1.length());
            if (!var10[var15] && !Character.isWhitespace(var1.charAt(var15))) {
                var10[var15] = true;
                var13++;
            }
        }

        MutableComponent var18 = Component.empty();
        int[] var16 = new int[]{0};
        var0.visit((var3x, var4) -> {
            int var5x = 0;

            for (int var6x = 0; var6x <= var4.length(); var6x++) {
                int var7 = var16[0] + var6x;
                boolean var8x = var6x == var4.length() || var6x > var5x && var10[var7] != var10[var7 - 1];
                if (var8x && var6x > var5x) {
                    boolean var10x = var10[var16[0] + var5x];
                    Style var11x = var10x ? var3x.withObfuscated(true).withColor(ChatFormatting.DARK_RED) : var3x;
                    var18.append(Component.literal(var4.substring(var5x, var6x)).withStyle(var11x));
                    var5x = var6x;
                }
            }

            var16[0] += var4.length();
            return Optional.empty();
        }, Style.EMPTY);
        return var16[0] == var1.length() ? var18 : var0;
    }

    private static long mix(long var0) {
        var0 = (var0 ^ var0 >>> 33) * -49064778989728563L;
        var0 = (var0 ^ var0 >>> 33) * -4265267296055464877L;
        return var0 ^ var0 >>> 33;
    }

    private record Key(String text, int style, int level, long window) {
    }
}
