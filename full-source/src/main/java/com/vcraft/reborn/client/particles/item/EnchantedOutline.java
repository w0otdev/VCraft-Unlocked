package com.vcraft.reborn.client.particles.item;

import com.vcraft.reborn.client.performance.Config;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public final class EnchantedOutline {
    private static final int BRIGHT = -34049;
    private static final int DARK = -10874961;
    private static final long PERIOD_MS = 2000L;

    private EnchantedOutline() {
    }

    public static void renderItemOutline(GuiGraphicsExtractor var0, ItemStack var1, int var2, int var3) {
        if (var1 != null && !var1.isEmpty() && (var1.hasFoil() || var1.isEnchanted())) {
            Config.get();
            if (Config.particleEffectEnabled("enchanted_outline")) {
                float var4 = (float)(System.currentTimeMillis() % 2000L) / 2000.0F * (float) (Math.PI * 2);
                float var5 = Mth.sin(var4);
                float var6 = Mth.cos(var4);
                int var7 = side(-var5);
                int var8 = side(var5);
                int var9 = side(-var6);
                int var10 = side(var6);
                int var11 = var2 - 1;
                int var12 = var3 - 1;
                int var13 = var2 + 17;
                int var14 = var3 + 17;
                var0.fill(var11, var12, var13, var12 + 1, var7);
                var0.fill(var11, var14 - 1, var13, var14, var8);
                var0.fillGradient(var11, var12 + 1, var11 + 1, var14 - 1, ARGB.srgbLerp(0.35F, var9, var7), ARGB.srgbLerp(0.65F, var9, var8));
                var0.fillGradient(var13 - 1, var12 + 1, var13, var14 - 1, ARGB.srgbLerp(0.35F, var10, var7), ARGB.srgbLerp(0.65F, var10, var8));
                return;
            }
        }
    }

    private static int side(float var0) {
        return ARGB.srgbLerp((var0 + 1.0F) * 0.5F, -10874961, -34049);
    }
}
