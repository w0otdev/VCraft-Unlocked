package com.vcraft.reborn.client.rendering;

import com.mojang.blaze3d.platform.NativeImage;
import com.vcraft.reborn.client.performance.Config;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;

@Environment(EnvType.CLIENT)
public final class TintOverlay {
    private static final int SIZE = 16;
    private static final int RED = -65536;
    private static final int VANILLA_RED = -1291911168;
    private static final float VANILLA_RED_OPACITY = 0.30196077F;
    private static final int HIT_ROW = 3;
    private static final int FIRST_HIT_COLUMN = 1;
    private static final int BURN_ROW = 7;
    private static final int RED_ROW = 15;
    private static final int PLAIN_RED_COLUMN = 15;
    private static final int BURN_STEPS = 8;
    private static final int COMBO_STEPS = 6;
    private static final int[][] COMBO_ROWS = new int[][]{{0, 1, 2, 4, 5, 6}, {8, 9, 11, 12, 13, 14}};

    private TintOverlay() {
    }

    public static void paint(NativeImage var0) {
        for (int var3 = 0; var3 < 16; var3++) {
            float var2 = HitFlash.opacity(Math.max(0, var3 - 1) / 14.0F);
            var0.setPixel(var3, 3, var3 < 1 ? -1291911168 : ARGB.color(alphaFor(var2), -65536));

            for (int var1 = 0; var1 < 2; var1++) {
                for (int var4 = 0; var4 < 6; var4++) {
                    float var5 = BurningEntityTint.opacity(var4 / 5.0F);
                    var0.setPixel(var3, COMBO_ROWS[var1][var4], combined(BurningEntityTint.shade(var1), var5, var2));
                }
            }

            var0.setPixel(var3, 15, -1291911168);
        }

        for (int var10 = 0; var10 < 2; var10++) {
            int var11 = BurningEntityTint.shade(var10);

            for (int var6 = 0; var6 < 8; var6++) {
                float var8 = BurningEntityTint.opacity(var6 / 7.0F);
                var0.setPixel(var10 * 8 + var6, 7, ARGB.color(alphaFor(var8), var11));
            }

            for (int var7 = 0; var7 < 6; var7++) {
                float var9 = BurningEntityTint.opacity(var7 / 5.0F);
                var0.setPixel(var10 * 6 + var7, 15, combined(var11, var9, 0.30196077F));
            }
        }
    }

    private static int combined(int var0, float var1, float var2) {
        float var3 = var1 + var2 * (1.0F - var1);
        if (var3 <= 0.0F) {
            return ARGB.color(255, var0);
        }

        int var4 = ARGB.srgbLerp(var2 / var3, var0, -65536);
        return ARGB.color(alphaFor(var3), var4);
    }

    private static int alphaFor(float var0) {
        return Math.round(255.0F * (1.0F - Math.clamp(var0, 0.0F, 1.0F)));
    }

    private static int burnStep(float var0, int var1) {
        return Math.clamp(Math.round(var0 * (var1 - 1)), 0, var1 - 1);
    }

    private static int hitColumn(float var0) {
        return 1 + Math.clamp((int)(var0 * 14.0F), 0, 14);
    }

    private static int redOverBurn(int var0, float var1) {
        return OverlayTexture.pack(Math.floorMod(var0, 2) * 6 + burnStep(var1, 6), 15);
    }

    public static int livingCoords(LivingEntityRenderState var0, float var1, float var2, float var3, int var4) {
        boolean var5 = var0.displayFireAnimation && var3 >= 0.0F;
        int var6 = Math.floorMod(var4, 2);
        if (!Config.hitColorAnimationEnabled() && var0.hasRedOverlay) {
            return var5 ? redOverBurn(var6, var3) : plainRed();
        } else if (var2 >= 0.0F) {
            int var7 = hitColumn(var2);
            return OverlayTexture.pack(var7, var5 ? COMBO_ROWS[var6][burnStep(var3, 6)] : 3);
        } else if (var5) {
            return var0.hasRedOverlay ? redOverBurn(var6, var3) : OverlayTexture.pack(var6 * 8 + burnStep(var3, 8), 7);
        } else {
            return var0.hasRedOverlay ? plainRed() : OverlayTexture.pack(OverlayTexture.u(var1), OverlayTexture.v(false));
        }
    }

    public static int dragonCoords(int var0, boolean var1, float var2) {
        if (!var1) {
            return var0;
        } else {
            return Config.hitColorAnimationEnabled() && !(var2 < 0.0F) ? OverlayTexture.pack(hitColumn(var2), 3) : plainRed();
        }
    }

    public static int plainRed() {
        return OverlayTexture.pack(15, 15);
    }
}
