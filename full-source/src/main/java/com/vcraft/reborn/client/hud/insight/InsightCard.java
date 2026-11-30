package com.vcraft.reborn.client.hud.insight;

import com.vcraft.reborn.client.animation.TooltipAnimationState;
import com.vcraft.reborn.client.performance.Config;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;

public final class InsightCard {
    private static final float EASE_RATE = 16.0F;
    private static final long SNAP_AFTER_NANOS = 250000000L;
    private static final float TOOLTIP_FADE_SECONDS = 0.2F;
    private static List<InsightLine> lines = List.of();
    private static String significant = "";
    private static ItemStack builtFor = ItemStack.EMPTY;
    private static boolean builtOnCooldown;
    private static ItemStack tickHead = ItemStack.EMPTY;
    private static float easedTop = Float.NaN;
    private static long lastDrawNanos;
    private static boolean snapNext = true;

    private InsightCard() {
    }

    public static List<InsightLine> lines() {
        return lines;
    }

    public static void reset() {
        lines = List.of();
        significant = "";
        builtFor = ItemStack.EMPTY;
        builtOnCooldown = false;
        tickHead = ItemStack.EMPTY;
        snapNext = true;
    }

    public static void onTickHead(ItemStack var0) {
        tickHead = var0;
    }

    public static int onTickReturn(ItemStack var0) {
        if (!InsightSettings.enabled()) {
            if (!lines.isEmpty()) {
                reset();
            }

            return -1;
        } else if (var0 != null && !var0.isEmpty()) {
            boolean var1 = var0 != tickHead;
            boolean var2 = builtFor.isEmpty() || !ItemStack.matches(builtFor, var0);
            boolean var3 = isOnCooldown(var0);
            boolean var4 = InsightSettings.cooldown && var3 != builtOnCooldown;
            if (!var1 && !var2 && !var4) {
                return -1;
            }

            boolean var6 = lines.isEmpty();
            List var7 = InsightBuilder.build(var0);
            builtFor = var0.copy();
            builtOnCooldown = var3;
            String var8 = significantSignature(var7);
            boolean var9 = !var8.equals(significant);
            lines = var7;
            significant = var8;
            if (var6) {
                snapNext = true;
            }

            if (!var9) {
                return -1;
            }

            double var10 = Minecraft.getInstance().options.notificationDisplayTime().get();
            int var12 = InsightSettings.fadeBaseTicks + InsightSettings.fadePerExtraLineTicks * Math.max(0, var7.size() - 1);
            return Math.max(1, (int)(var12 * var10));
        } else {
            return -1;
        }
    }

    private static boolean isOnCooldown(ItemStack var0) {
        LocalPlayer var1 = Minecraft.getInstance().player;
        return var1 != null && var1.getCooldowns().isOnCooldown(var0);
    }

    private static String significantSignature(List<InsightLine> var0) {
        StringBuilder var1 = new StringBuilder();

        for (InsightLine var3 : var0) {
            if (!(var3 instanceof InsightLine.Meter)) {
                var1.append(var3.signature()).append('\n');
            }
        }

        return var1.toString();
    }

    public static boolean draw(GuiGraphicsExtractor var0, Font var1, ItemStack var2, int var3, int var4, int var5, int var6) {
        if (InsightSettings.enabled() && !lines.isEmpty() && var2 != null && !var2.isEmpty() && !builtFor.isEmpty() && ItemStack.isSameItem(builtFor, var2)) {
            InsightSettings.Background var7 = InsightSettings.background;
            if (lines.size() == 1 && var7 != InsightSettings.Background.CARD) {
                return false;
            }

            int var8 = ARGB.alpha(var6);
            if (Config.hotbarTooltipAnimationEnabled() && TooltipAnimationState.tooltipScale > 0.01F && TooltipAnimationState.lastKnownFadeSeconds > 0.0F) {
                float var9 = Math.min(TooltipAnimationState.lastKnownFadeSeconds / 0.2F, 1.0F);
                if (var9 < 0.1F) {
                    return true;
                }

                var8 = (int)(var9 * 255.0F);
            }

            if (var8 < 8) {
                return true;
            }

            Minecraft var33 = Minecraft.getInstance();
            List var10 = lines;
            int var11 = var10.size();
            boolean var12 = InsightSettings.nameLine && var11 > 1;
            int var13 = var12 ? InsightSettings.nameGap : 0;
            int var14 = var13;
            int var15 = 0;

            for (InsightLine var17 : var10) {
                var14 += var17.height();
                var15 = Math.max(var15, var17.width());
            }

            int var34 = ((InsightLine)var10.get(0)).height();
            float var35 = var4 - (var14 - var34) + InsightSettings.liftPerExtraLine * (var11 - 1) - heartRaise(var33);
            float var18 = easeTop(var35, var33);
            float var19 = var3 + var5 / 2.0F;
            float var20 = var7 == InsightSettings.Background.CARD ? 4.0F : 2.0F;
            float var21 = var19 - var15 / 2.0F - var20;
            float var22 = var19 + var15 / 2.0F - 1.0F + var20;
            Matrix3x2fStack var23 = var0.pose();
            pushLayout(var23, var19, var4 + var34);
            boolean var24 = TooltipAnimationState.pushScaleTransform(var0, var19, var18 + var14 / 2.0F);
            var23.pushMatrix();

            try {
                var23.translate(0.0F, var18);
                drawBackground(var0, var33, var7, Math.round(var21), Math.round(var22), Math.round(var14 + var20 * 2.0F), Math.round(var20), var8);
                int var25 = 0;
                float var26 = var33.getDeltaTracker().getGameTimeDeltaPartialTick(false);

                for (int var27 = 0; var27 < var11; var27++) {
                    InsightLine var28 = (InsightLine)var10.get(var27);
                    int var29 = Math.round(var19 - var28.width() / 2.0F);
                    drawLine(var0, var1, var28, var29, var25, var8, var26);
                    var25 += var28.height();
                    if (var27 == 0) {
                        var25 += var13;
                    }
                }
            } finally {
                var23.popMatrix();
                if (var24) {
                    TooltipAnimationState.popScaleTransform(var0);
                }

                var23.popMatrix();
            }

            return true;
        } else {
            return false;
        }
    }

    public static void pushLayout(Matrix3x2fStack var0, float var1, float var2) {
        float var3 = Config.heldItemInfoScale();
        var0.pushMatrix();
        var0.translate(var1, var2 - Config.heldItemInfoRaise());
        var0.scale(var3, var3);
        var0.translate(-var1, -var2);
    }

    private static float easeTop(float var0, Minecraft var1) {
        long var2 = System.nanoTime();
        long var4 = var2 - lastDrawNanos;
        lastDrawNanos = var2;
        if (!Float.isNaN(easedTop) && !snapNext && var4 <= 250000000L) {
            float var6 = (float)var4 / 1.0E9F;
            easedTop = easedTop + (var0 - easedTop) * (1.0F - (float)Math.exp(-16.0F * var6));
        } else {
            easedTop = var0;
            snapNext = false;
        }

        double var8 = var1.getWindow() == null ? 1.0 : var1.getWindow().getGuiScale();
        return (float)(Math.round(easedTop * var8) / var8);
    }

    private static float heartRaise(Minecraft var0) {
        LocalPlayer var1 = var0.player;
        if (InsightSettings.avoidHeartRows && var1 != null && var0.gameMode != null && var0.gameMode.canHurtPlayer()) {
            float var2 = Math.max(var1.getMaxHealth(), var1.getHealth());
            int var3 = Mth.ceil((var2 + var1.getAbsorptionAmount()) / 2.0F / 10.0F);
            if (var3 <= 1) {
                return 0.0F;
            }

            int var4 = Math.max(10 - (var3 - 2), 3);
            return (var3 - 1) * var4;
        } else {
            return 0.0F;
        }
    }

    private static void drawBackground(
        GuiGraphicsExtractor var0, Minecraft var1, InsightSettings.Background var2, int var3, int var4, int var5, int var6, int var7
    ) {
        int var8 = -var6;
        int var9 = var8 + var5;
        switch (var2) {
            case NEVER:
            default:
                break;
            case VANILLA:
                int var28 = var1.options.getBackgroundColor(0.0F);
                if (var28 != 0) {
                    var0.fill(var3, var8, var4, var9, ARGB.multiply(var28, ARGB.white(var7)));
                }
                break;
            case ALWAYS:
                double var27 = var1.options.textBackgroundOpacity().get();
                int var29 = (int)(var27 * var7);
                if (var29 > 0) {
                    var0.fill(var3, var8, var4, var9, ARGB.color(var29, 0));
                }
                break;
            case CARD:
                float var10 = Config.heldItemInfoBackground();
                if (var10 < 0.001F) {
                    return;
                }

                int var11 = Math.round(var10 * var7);
                if (var11 > 255) {
                    var11 = 255;
                }

                if (var11 <= 0) {
                    return;
                }

                int var12 = var11 << 24 | 1446940;
                int var13 = var11 << 24 | 789008;
                int var14 = var11 << 24 | 5916200;
                int var15 = var11 << 24 | 14466640;
                int var16 = var11 << 24 | 15782510;
                int var17 = var11 << 24 | 11804200;
                int var18 = var11 << 24 | 16737400;
                var0.fill(var3 + 1, var8 + 1, var4 - 1, var9 - 1, var12);

                for (int var19 = var8 + 5; var19 < var9 - 2; var19 += 5) {
                    var0.fill(var3 + 2, var19, var4 - 2, var19 + 1, var13);
                }

                int var30 = 0;

                for (int var20 = var8 + 1; var20 < var9 - 2; var20 += 5) {
                    int var21 = var30 % 2 * 6;
                    int var22 = Math.min(var20 + 4, var9 - 2);

                    for (int var23 = var3 + 3 + var21; var23 < var4 - 3; var23 += 12) {
                        var0.fill(var23, var20, var23 + 1, var22, var13);
                    }

                    var30++;
                }

                var0.fill(var3 + 1, var8 + 1, var4 - 1, var8 + 2, var14);
                var0.fill(var3 + 1, var9 - 2, var4 - 1, var9 - 1, var14);
                var0.fill(var3 + 1, var8 + 1, var3 + 2, var9 - 1, var14);
                var0.fill(var4 - 2, var8 + 1, var4 - 1, var9 - 1, var14);
                var0.fill(var3 + 2, var8 + 2, var4 - 2, var8 + 3, var15);
                var0.fill(var3 + 2, var9 - 3, var4 - 2, var9 - 2, var15);
                var0.fill(var3 + 2, var8 + 2, var3 + 3, var9 - 2, var15);
                var0.fill(var4 - 3, var8 + 2, var4 - 2, var9 - 2, var15);
                int[][] var31 = new int[][]{{var3, var8}, {var4 - 4, var8}, {var3, var9 - 4}, {var4 - 4, var9 - 4}};

                for (int[] var24 : var31) {
                    int var25 = var24[0];
                    int var26 = var24[1];
                    var0.fill(var25, var26, var25 + 4, var26 + 4, var16);
                    var0.fill(var25 + 1, var26 + 1, var25 + 3, var26 + 3, var17);
                    var0.fill(var25 + 1, var26 + 1, var25 + 2, var26 + 2, var18);
                }
        }
    }

    private static int rarityRgb() {
        ChatFormatting var0 = builtFor.isEmpty() ? ChatFormatting.WHITE : builtFor.getRarity().color();
        TextColor var1 = var0 == null ? null : TextColor.fromLegacyFormat(var0);
        return var1 == null ? 16777215 : var1.getValue() & 16777215;
    }

    private static void drawLine(GuiGraphicsExtractor var0, Font var1, InsightLine var2, int var3, int var4, int var5, float var6) {
        int var7 = ARGB.color(var5, 16777215);
        if (var2 instanceof InsightLine.Text var8) {
            var0.text(var1, var8.text(), var3, var4, var7, true);
        } else if (var2 instanceof InsightLine.Icons var13) {
            int var9 = var3;

            for (int var10 = 0; var10 < var13.icons().size(); var10++) {
                InsightLine.Icon var11 = var13.icons().get(var10);
                if (var10 > 0) {
                    var9 += 8 + var11.gapBefore();
                }

                var0.blitSprite(RenderPipelines.GUI_TEXTURED, var11.background(), var9, var4, 9, 9, var7);
                if (var11.fill() != null) {
                    var0.blitSprite(RenderPipelines.GUI_TEXTURED, var11.fill(), var9, var4, 9, 9, var7);
                }
            }
        } else if (var2 instanceof InsightLine.Items var14) {
            if (var5 < 128) {
                return;
            }

            for (int var16 = 0; var16 < var14.stacks().size(); var16++) {
                ItemStack var17 = var14.stacks().get(var16);
                int var18 = var3 + var16 * 17;
                var0.item(var17, var18, var4);
                int var12 = var14.counts().get(var16);
                if (var12 > 1) {
                    var0.itemDecorations(var1, var17, var18, var4, shortCount(var12));
                }
            }
        } else if (var2 instanceof InsightLine.Meter var15) {
            drawMeter(var0, var1, var15, var3, var4, var5, var7, var6);
        }
    }

    private static void drawMeter(GuiGraphicsExtractor var0, Font var1, InsightLine.Meter var2, int var3, int var4, int var5, int var6, float var7) {
        float var8 = var2.fraction();
        if (var2.kind() == InsightLine.Meter.Kind.COOLDOWN) {
            LocalPlayer var9 = Minecraft.getInstance().player;
            var8 = var9 == null ? 0.0F : var9.getCooldowns().getCooldownPercent(builtFor, var7);
        }

        var8 = Mth.clamp(var8, 0.0F, 1.0F);
        int var20 = Math.round(var5);
        if (var20 > 255) {
            var20 = 255;
        }

        if (var20 < 0) {
            var20 = 0;
        }

        int var10 = var4 + 2;
        byte var11 = 48;
        byte var12 = 5;
        int var13 = var20 << 24 | 10519100;
        int var14 = var20 << 24 | 657422;
        var0.fill(var3, var10, var3 + var11, var10 + var12, var13);
        var0.fill(var3 + 1, var10 + 1, var3 + var11 - 1, var10 + var12 - 1, var14);
        int var15 = Math.round((var11 - 2) * var8);
        if (var15 > 0) {
            int var16 = var2.color() & 16777215;
            int var17 = var20 << 24 | 9895860;
            int var18 = var20 << 24 | var16;
            var0.fill(var3 + 1, var10 + 1, var3 + 1 + var15, var10 + 2, var17);
            var0.fill(var3 + 1, var10 + 2, var3 + 1 + var15, var10 + var12 - 1, var18);
        }

        if (var2.labelWidth() > 0) {
            var0.text(var1, var2.label(), var3 + var11 + 4, var4, var6, true);
        }
    }

    private static String shortCount(int var0) {
        return var0 >= 10000 ? var0 / 1000 + "K" : Integer.toString(var0);
    }
}
