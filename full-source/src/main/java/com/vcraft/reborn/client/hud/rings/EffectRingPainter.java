package com.vcraft.reborn.client.hud.rings;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;

public final class EffectRingPainter {
    private static final String[] ROMAN = new String[]{"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
    private static final float TAU = (float) (Math.PI * 2);

    private EffectRingPainter() {
    }

    public static void paint(GuiGraphicsExtractor var0, DeltaTracker var1, MobEffectInstance var2, int var3, int var4, int var5, int var6, RingLayout var7) {
        if (RingSettings.enabled && var7 != null && var7.enabled && var2 != null) {
            float var8 = var1 == null ? 0.0F : var1.getGameTimeDeltaPartialTick(false);
            float var9 = var2.getDuration() - var8;
            float var10 = progressOf(var2, var9);
            if (!(var10 < 0.0F)) {
                float var11 = blinkFactor(var9);
                int var12 = colorOf(var2);
                int var13 = withGreenBoost(var12, RingSettings.greenBoost);
                int var14 = RingSettings.trackColor;
                if (var11 < 1.0F) {
                    var12 = ARGB.multiplyAlpha(var12, var11);
                    var13 = ARGB.multiplyAlpha(var13, var11);
                    var14 = ARGB.multiplyAlpha(var14, 0.5F + 0.5F * var11);
                }

                if (var7.style == RingStyle.RING) {
                    paintRing(var0, var3, var4, var7, var10, var13, var12, var14);
                } else {
                    paintBar(var0, var3, var4, var5, var6, var7, var10, var13, var12, var14);
                }
            }
        }
    }

    public static void paintLevel(GuiGraphicsExtractor var0, MobEffectInstance var1, int var2, int var3, int var4, int var5) {
        if (var1 != null) {
            Font var6 = Minecraft.getInstance().font;
            String var7 = levelLabel(var1.getAmplifier());
            int var8 = var2 + var4 - 2 - var6.width(var7);
            int var9 = var3 + var5 - 2 - 8;
            var0.text(var6, var7, var8, var9, -1, true);
        }
    }

    public static int colorOf(MobEffectInstance var0) {
        MobEffect var1 = var0.getEffect().value();

        return switch (RingSettings.colorMode) {
            case EFFECT -> ARGB.opaque(var1.getColor());
            case CATEGORY -> {
                TextColor var3 = TextColor.fromLegacyFormat(var1.getCategory().getTooltipFormatting());
                yield ARGB.opaque(var3 == null ? 16777215 : var3.getValue());
            }
            case CUSTOM -> {
                MobEffectCategory var2 = var1.getCategory();
                yield var2 == MobEffectCategory.BENEFICIAL
                    ? RingSettings.customBeneficial
                    : (var2 == MobEffectCategory.HARMFUL ? RingSettings.customHarmful : RingSettings.customNeutral);
            }
        };
    }

    public static int trackColor() {
        return RingSettings.trackColor;
    }

    public static RingLayout hudLayout() {
        return RingSettings.HUD;
    }

    public static RingLayout inventoryLayout() {
        return RingSettings.INVENTORY;
    }

    public static float progressOf(MobEffectInstance var0, float var1) {
        if (var0.isInfiniteDuration()) {
            return -1.0F;
        } else if (RingSettings.maxRemainingTicks >= 0 && var1 > RingSettings.maxRemainingTicks) {
            return -1.0F;
        } else {
            int var2 = EffectStartTracker.startOf(var0);
            if (var2 <= 0) {
                return -1.0F;
            } else {
                return var0.isAmbient() && var2 - var0.getDuration() < RingSettings.minAmbientAgeTicks ? -1.0F : Mth.clamp(var1 / var2, 0.0F, 1.0F);
            }
        }
    }

    public static int withGreenBoost(int var0, int var1) {
        return ARGB.color(ARGB.alpha(var0), ARGB.red(var0), Math.min(255, ARGB.green(var0) + var1), ARGB.blue(var0));
    }

    public static String levelLabel(int var0) {
        int var1 = var0 + 1;
        return var1 >= 1 && var1 <= ROMAN.length ? ROMAN[var1 - 1] : Integer.toString(var1);
    }

    private static void paintRing(GuiGraphicsExtractor var0, int var1, int var2, RingLayout var3, float var4, int var5, int var6, int var7) {
        float var11 = var1 + var3.ringCenterX;
        float var12 = var2 + var3.ringCenterY;
        float var13 = var3.ringRadius;
        float var14 = Math.max(0.0F, var13 - Math.max(0.5F, var3.ringThickness));
        int var15 = Math.max(12, RingSettings.ringSegments);
        float var16 = var4 * (float) (Math.PI * 2);
        ColorQuads var17 = new ColorQuads();
        if (var16 > 1.0E-4F) {
            int var18 = Math.max(1, Mth.ceil(var15 * var4));

            for (int var10 = 0; var10 < var18; var10++) {
                float var19 = (float)var10 / var18;
                float var9 = (float)(var10 + 1) / var18;
                arcSegment(var17, var11, var12, var14, var13, var16 * var19, var16 * var9, lerpColor(var5, var6, var19), lerpColor(var5, var6, var9));
            }
        }

        float var8;
        if ((var8 = (float) (Math.PI * 2) - var16) > 1.0E-4F && ARGB.alpha(var7) > 0) {
            int var21 = Math.max(1, Mth.ceil(var15 * (1.0F - var4)));

            for (int var22 = 0; var22 < var21; var22++) {
                float var20 = var16 + var8 * var22 / var21;
                float var23 = var16 + var8 * (var22 + 1) / var21;
                arcSegment(var17, var11, var12, var14, var13, var20, var23, var7, var7);
            }
        }

        var17.submit(var0);
    }

    private static void arcSegment(ColorQuads var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7, int var8) {
        float var9 = Mth.sin(var5);
        float var10 = Mth.cos(var5);
        float var11 = Mth.sin(var6);
        float var12 = Mth.cos(var6);
        var0.quad(
            var1 + var4 * var9,
            var2 - var4 * var10,
            var7,
            var1 + var3 * var9,
            var2 - var3 * var10,
            var7,
            var1 + var3 * var11,
            var2 - var3 * var12,
            var8,
            var1 + var4 * var11,
            var2 - var4 * var12,
            var8
        );
    }

    private static void paintBar(GuiGraphicsExtractor var0, int var1, int var2, int var3, int var4, RingLayout var5, float var6, int var7, int var8, int var9) {
        float var10 = physicalScale(var0);
        float var11 = Math.max(1.0F / var10, snap(var5.thickness, var10));
        boolean var12 = var5.direction.vertical();
        float var13 = (var12 ? var4 : var3) - var5.sidePadding * 2.0F;
        if (!(var13 <= 0.0F)) {
            float var14 = (var12 ? var2 : var1) + var5.sidePadding + var5.alongShift;
            float var15 = var14 + var13;
            float var16 = var12 ? var3 : var4;
            float var17 = var12 ? var1 : var2;
            float var18 = var5.anchorFarEdge ? var17 + var16 - var5.edgeOffset - var11 : var17 + var5.edgeOffset;
            var14 = snap(var14, var10);
            var15 = snap(var15, var10);
            var18 = snap(var18, var10);
            float var19 = var18 + var11;
            boolean var20 = var5.direction == BarDirection.RIGHT_TO_LEFT || var5.direction == BarDirection.BOTTOM_TO_TOP;
            float var21 = snap((var15 - var14) * var6, var10);
            ColorQuads var22 = new ColorQuads();
            if (!var20) {
                float var23 = var14 + var21;
                addAxisRect(var22, var12, var23, var15, var18, var19, var9, var9);
                addAxisRect(var22, var12, var14, var23, var18, var19, var7, var8);
            } else {
                float var27 = var15 - var21;
                addAxisRect(var22, var12, var14, var27, var18, var19, var9, var9);
                addAxisRect(var22, var12, var27, var15, var18, var19, var8, var7);
            }

            var22.submit(var0);
        }
    }

    private static void addAxisRect(ColorQuads var0, boolean var1, float var2, float var3, float var4, float var5, int var6, int var7) {
        if (!(var3 <= var2)) {
            if (var1) {
                var0.verticalGradient(var4, var2, var5, var3, var6, var7);
            } else {
                var0.horizontalGradient(var2, var4, var3, var5, var6, var7);
            }
        }
    }

    private static float blinkFactor(float var0) {
        int var1 = RingSettings.blinkThresholdTicks;
        if (RingSettings.blinkWhenExpiring && var1 > 0 && !(var0 > var1)) {
            float var2 = var1 - Math.max(0.0F, var0);
            float var3 = (var2 + var2 * var2 / var1) / 20.0F;
            float var4 = 0.5F + 0.5F * Mth.cos(var3 * (float) (Math.PI * 2));
            return 0.35F + 0.65F * var4;
        } else {
            return 1.0F;
        }
    }

    private static int lerpColor(int var0, int var1, float var2) {
        return ARGB.color(
            Math.round(Mth.lerp(var2, ARGB.alpha(var0), ARGB.alpha(var1))),
            Math.round(Mth.lerp(var2, ARGB.red(var0), ARGB.red(var1))),
            Math.round(Mth.lerp(var2, ARGB.green(var0), ARGB.green(var1))),
            Math.round(Mth.lerp(var2, ARGB.blue(var0), ARGB.blue(var1)))
        );
    }

    private static float physicalScale(GuiGraphicsExtractor var0) {
        Minecraft var1 = Minecraft.getInstance();
        double var2 = var1.getWindow() == null ? 1.0 : var1.getWindow().getGuiScale();
        float var4 = var0.pose().m00();
        float var5 = var0.pose().m01();
        float var6 = (float)Math.sqrt(var4 * var4 + var5 * var5);
        return Math.max(1.0E-4F, (float)var2 * (var6 <= 0.0F ? 1.0F : var6));
    }

    private static float snap(float var0, float var1) {
        return Math.round(var0 * var1) / var1;
    }
}
