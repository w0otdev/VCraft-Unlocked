package com.vcraft.reborn.client.hud.widget;

import com.vcraft.reborn.client.hud.manager.HudConfig;
import com.vcraft.reborn.client.hud.manager.HudWidget;
import com.vcraft.reborn.client.hud.util.HudDraw;
import com.vcraft.reborn.client.motion.Ease;
import com.vcraft.reborn.client.motion.MotionClock;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class ComboCounterWidget extends HudWidget {
    private static final long CONFIRM_WINDOW_MS = 500L;
    private static final long COMBO_TIMEOUT_MS = 3000L;
    private static final long POP_MS = 300L;
    private static final long DISAPPEAR_MS = 180L;
    private static final float TEXT_SCALE = 2.5F;
    private static final String LABEL = "COMBO";
    private static final int PAD_X = 4;
    private static final int PAD_Y = 2;
    private static final int GAP = 4;
    private static final int BAR_HEIGHT = 2;
    private static final int SCALED_TEXT_HEIGHT = Math.round(22.5F);
    private static final int LINE_Y = 2 + SCALED_TEXT_HEIGHT + 2;
    private static final int HEIGHT = LINE_Y + 2 + 2;
    private static final int HIGH_COMBO = 10;
    private static final int HIGH_COMBO_COLOR = 16733525;
    private static final int TRACK_RGB = 3355443;
    private static final Int2LongOpenHashMap PENDING = new Int2LongOpenHashMap();
    private static int combo;
    private static long lastHitMs;
    private static float lastPlayerHealth = -1.0F;
    private float prevLineRatio;
    private float lineRatio;
    private float prevFade;
    private float fade;

    public ComboCounterWidget() {
        super("combo_counter", "Combo Counter");
        this.fallbackLayout(0.5F, 0.6F, true, true);
    }

    public static void recordAttackAttempt(Entity var0) {
        Minecraft var2 = Minecraft.getInstance();
        LivingEntity var1;
        if (var2.player != null && var0 != var2.player && var0 instanceof LivingEntity && (var1 = (LivingEntity)var0).isAlive()) {
            PENDING.put(var0.getId(), MotionClock.now());
        }
    }

    public static void recordEntityHealthChange(int var0, float var1, float var2) {
        if (var1 - var2 > 0.01F) {
            confirmHit(var0);
        }
    }

    public static void recordDamageEvent(int var0) {
        confirmHit(var0);
    }

    private static void confirmHit(int var0) {
        Minecraft var1 = Minecraft.getInstance();
        if (var1.player == null || var1.level == null) {
            PENDING.clear();
        } else if (var0 != var1.player.getId()) {
            long var2 = MotionClock.now();
            PENDING.int2LongEntrySet().removeIf(var2x -> var2 - var2x.getLongValue() >= 500L);
            if (PENDING.containsKey(var0)) {
                PENDING.remove(var0);
                combo++;
                lastHitMs = var2;
            }
        }
    }

    private static void resetCombo() {
        combo = 0;
    }

    @Override
    public void onLevelChanged() {
        PENDING.clear();
        resetCombo();
        lastPlayerHealth = -1.0F;
    }

    @Override
    public void tick() {
        Minecraft var1 = mc();
        LocalPlayer var2 = var1.player;
        long var3 = MotionClock.now();
        if (var2 != null && var1.level != null) {
            float var5 = var2.getHealth();
            if (!var2.isDeadOrDying() && !(var5 <= 0.0F)) {
                if (lastPlayerHealth >= 0.0F && var5 < lastPlayerHealth && combo > 0) {
                    resetCombo();
                }

                lastPlayerHealth = var5;
            } else {
                resetCombo();
                lastPlayerHealth = -1.0F;
            }
        } else {
            PENDING.clear();
        }

        if (combo > 0 && var3 - lastHitMs >= 3000L) {
            resetCombo();
        }

        this.prevLineRatio = this.lineRatio;
        this.lineRatio = combo > 0 ? Math.max(0.0F, 1.0F - (float)(var3 - lastHitMs) / 3000.0F) : (this.lineRatio *= 0.9F);
        this.fade = combo > 0 ? 1.0F : 0.0F;
        this.prevFade = this.fade;
    }

    private static int scaledTextWidth(Font var0, String var1) {
        return Math.round(var0.width(var1) * 2.5F);
    }

    private static int lineWidth(Font var0, String var1) {
        return scaledTextWidth(var0, var1) + 4 + var0.width("COMBO");
    }

    @Override
    public int getWidth() {
        return Math.max(100, lineWidth(mc().font, "x" + Math.max(combo, 5)) + 8);
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        if (combo > 0) {
            float var3 = var2.getGameTimeDeltaPartialTick(false);
            float var4 = Mth.lerp(var3, this.prevLineRatio, this.lineRatio);
            float var5 = Mth.lerp(var3, this.prevFade, this.fade);
            long var6 = MotionClock.now();
            long var8 = var6 - lastHitMs;
            float var10 = var8 < 300L ? Ease.outBack((float)var8 / 300.0F) : 1.0F;
            long var11 = 3000L - var8;
            float var13 = 1.0F;
            if (var11 < 180L) {
                float var14 = 1.0F - (float)Math.max(0L, var11) / 180.0F;
                var13 = 1.0F - var14 * var14;
            }

            this.draw(var1, combo, var4, var5, var10 * var13, var13);
        }
    }

    @Override
    public void extractEditorRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        if (combo > 0) {
            this.extractRenderState(var1, var2);
        } else {
            this.renderPreviewContent(var1);
        }
    }

    @Override
    protected void renderPreviewContent(GuiGraphicsExtractor var1) {
        this.draw(var1, 5, 0.6F, 1.0F, 1.0F, 1.0F);
    }

    private void draw(GuiGraphicsExtractor var1, int var2, float var3, float var4, float var5, float var6) {
        HudConfig.WidgetConfig var7 = this.config();
        Font var8 = mc().font;
        float var9 = this.renderPhysicalScale();
        String var10 = "x" + var2;
        int var11 = scaledTextWidth(var8, var10);
        int var12 = lineWidth(var8, var10);
        if (var7.showBackground) {
            HudDraw.pill(var1, 0, 0, var12 + 8, HEIGHT, HudDraw.scaleAlpha(var7.backgroundColor, var4));
        }

        int var13 = Math.round(var4 * 255.0F);
        int var14 = var2 > 10 ? 16733525 : 16777215;
        Matrix3x2fStack var15 = var1.pose();
        float var16 = 2 + SCALED_TEXT_HEIGHT;
        var15.pushMatrix();
        var15.translate(4.0F, var16);
        var15.scale(1.0F, var5);
        var15.translate(0.0F, -SCALED_TEXT_HEIGHT);
        var15.scale(2.5F, 2.5F);
        var1.text(var8, var10, 0, 0, ARGB.color(var13, var14), true);
        var15.popMatrix();
        int var17 = 4 + var11 + 4;
        int var18 = 2 + (SCALED_TEXT_HEIGHT - 9) / 2;
        float var19 = var18 + 9;
        var15.pushMatrix();
        var15.translate(0.0F, var19);
        var15.scale(1.0F, var6);
        var15.translate(0.0F, -var19);
        var1.text(var8, "COMBO", var17, var18, ARGB.color(var13, 16777215), true);
        var15.popMatrix();
        HudDraw.fillPhysical(var1, 4.0F, LINE_Y, 4 + var12, LINE_Y + 2, var9, ARGB.color(Math.round(80.0F * var4), 3355443));
        HudDraw.fillPhysical(var1, 4.0F, LINE_Y, 4.0F + var12 * Mth.clamp(var3, 0.0F, 1.0F), LINE_Y + 2, var9, ARGB.color(Math.round(200.0F * var4), 16777215));
    }
}
