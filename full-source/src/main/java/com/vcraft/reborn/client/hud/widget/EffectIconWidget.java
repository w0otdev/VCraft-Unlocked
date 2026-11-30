package com.vcraft.reborn.client.hud.widget;

import com.vcraft.reborn.client.hud.manager.HudConfig;
import com.vcraft.reborn.client.hud.manager.HudWidget;
import com.vcraft.reborn.client.hud.rings.ColorQuads;
import com.vcraft.reborn.client.hud.rings.EffectRingPainter;
import com.vcraft.reborn.client.hud.util.HudDraw;
import com.vcraft.reborn.client.motion.Ease;
import com.vcraft.reborn.client.motion.MotionClock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class EffectIconWidget extends HudWidget {
    public static final String ID = "effect_icons";
    private static final Identifier EFFECT_BACKGROUND = Identifier.withDefaultNamespace("hud/effect_background");
    private static final Identifier EFFECT_BACKGROUND_AMBIENT = Identifier.withDefaultNamespace("hud/effect_background_ambient");
    private static final int ROW_HEIGHT = 20;
    private static final int ROW_HEIGHT_NAMED = 28;
    private static final int ICON = 18;
    private static final int ICON_X = 2;
    private static final int TEXT_X = 22;
    private static final int NAME_GAP = 2;
    private static final int MIN_TEXT_WIDTH = 28;
    private static final int MIN_WIDTH = 64;
    private static final int GREEN_BOOST = 60;
    private static final float NAME_LIGHTEN = 0.65F;
    private static final int FLASH_GREEN = -16711936;
    private static final int FLASH_RED = -65536;
    private static final int WHITE = -1;
    private static final long LAYOUT_MS = 500L;
    private static final long SHRINK_DELAY_MS = 250L;
    private static final long APPEAR_MS = 930L;
    private static final long POP_DIP_MS = 70L;
    private static final float POP_MIN_SCALE = 0.7F;
    private static final long FLASH_MS = 1000L;
    private static final long PROGRESS_UP_MS = 550L;
    private static final long PROGRESS_DOWN_MS = 1100L;
    private static final long DIE_MS = 250L;
    private static final long BLINK_MS = 200L;
    private static final int CELL = 25;
    private static final int BOX = 24;
    private static final int HARMFUL_ROW_Y = 26;
    private static final List<MobEffectInstance> PREVIEW = List.of(
        new MobEffectInstance(MobEffects.SPEED, 3300, 1),
        new MobEffectInstance(MobEffects.STRENGTH, 1800, 0),
        new MobEffectInstance(MobEffects.REGENERATION, 480, 0)
    );
    private static final float[] PREVIEW_PROGRESS = new float[]{0.82F, 0.55F, 0.28F};
    private final Map<Holder<MobEffect>, EffectIconWidget.Row> rows = new LinkedHashMap<>();
    private final EffectIconWidget.Tween width = new EffectIconWidget.Tween();
    private final EffectIconWidget.Tween height = new EffectIconWidget.Tween();
    private long shrinkRequestedAt = -1L;

    public EffectIconWidget() {
        super("effect_icons", "Effect Icons");
        this.fallbackLayout(0.01F, 0.01F, null, false);
    }

    public static boolean shouldHideVanillaHud() {
        HudConfig var0 = HudConfig.get();
        return var0.hudEnabled && var0.getWidget("effect_icons").enabled;
    }

    private static boolean shown(MobEffectInstance var0) {
        return (var0.showIcon() || var0.isAmbient()) && (var0.isInfiniteDuration() || var0.getDuration() > 0);
    }

    private static List<MobEffectInstance> activeEffects() {
        LocalPlayer var0 = Minecraft.getInstance().player;
        ArrayList var1 = new ArrayList();
        if (var0 == null) {
            return var1;
        }

        for (MobEffectInstance var3 : var0.getActiveEffects()) {
            if (shown(var3)) {
                var1.add(var3);
            }
        }

        return var1;
    }

    private static List<MobEffectInstance> sortedByDuration(List<MobEffectInstance> var0) {
        ArrayList var1 = new ArrayList(var0);
        var1.sort(Comparator.comparingInt(EffectIconWidget::sortDuration).reversed());
        return var1;
    }

    private static int sortDuration(MobEffectInstance var0) {
        return var0.isInfiniteDuration() ? Integer.MAX_VALUE : var0.getDuration();
    }

    private static float tickRate() {
        Minecraft var0 = Minecraft.getInstance();
        return var0.level == null ? 20.0F : var0.level.tickRateManager().tickrate();
    }

    private boolean vanillaStyle() {
        return this.config().effectIconStyle() == HudConfig.EffectIconStyle.VANILLA;
    }

    private int rowHeight() {
        return this.config().effectIconDisplayName ? 28 : 20;
    }

    private static String nameText(MobEffectInstance var0) {
        return var0.getEffect().value().getDisplayName().getString() + " " + EffectRingPainter.levelLabel(var0.getAmplifier() & 0xFF);
    }

    private static String durationText(MobEffectInstance var0, float var1) {
        return MobEffectUtil.formatDuration(var0, 1.0F, var1).getString();
    }

    private int textWidth(Font var1, MobEffectInstance var2, boolean var3, float var4) {
        int var5 = var1.width(durationText(var2, var4));
        if (var3) {
            var5 = Math.max(var5, var1.width(nameText(var2)));
        }

        return var5;
    }

    private int listTargetWidth(Font var1, Iterable<MobEffectInstance> var2, boolean var3, float var4) {
        int var5 = 28;

        for (MobEffectInstance var7 : var2) {
            var5 = Math.max(var5, this.textWidth(var1, var7, var3, var4));
        }

        return 22 + var5 + 2;
    }

    @Override
    public int getWidth() {
        List var1 = activeEffects();
        if (var1.isEmpty()) {
            var1 = PREVIEW;
        }

        return this.vanillaStyle() ? gridWidth(var1) : Math.max(64, this.listTargetWidth(mc().font, var1, this.config().effectIconDisplayName, tickRate()));
    }

    @Override
    public int getHeight() {
        List var1 = activeEffects();
        if (var1.isEmpty()) {
            var1 = PREVIEW;
        }

        return this.vanillaStyle() ? gridHeight(var1) : var1.size() * this.rowHeight() + 2;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        if (this.vanillaStyle()) {
            List var3 = activeEffects();
            if (!var3.isEmpty()) {
                drawGrid(var1, var2, var3);
            }
        } else {
            this.drawLiveList(var1);
        }
    }

    @Override
    public void extractEditorRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        List var3 = activeEffects();
        if (this.vanillaStyle()) {
            drawGrid(var1, var2, var3.isEmpty() ? PREVIEW : var3);
        } else if (!var3.isEmpty()) {
            this.drawLiveList(var1);
        } else {
            this.renderPreviewContent(var1);
        }
    }

    @Override
    protected void renderPreviewContent(GuiGraphicsExtractor var1) {
        if (this.vanillaStyle()) {
            drawGrid(var1, null, PREVIEW);
        } else {
            HudConfig.WidgetConfig var2 = this.config();
            Font var3 = mc().font;
            float var4 = tickRate();
            boolean var5 = var2.effectIconDisplayName;
            int var6 = this.rowHeight();
            float var7 = this.renderPhysicalScale();
            int var8 = this.listTargetWidth(var3, PREVIEW, var5, var4);
            float var9 = PREVIEW.size() * var6;
            if (var2.showBackground) {
                HudDraw.pillPhysical(var1, 0.0F, 0.0F, var8, var9 + 1.0F, Math.round(var7), var7, var2.backgroundColor);
            }

            for (int var10 = 0; var10 < PREVIEW.size(); var10++) {
                MobEffectInstance var11 = PREVIEW.get(var10);
                this.drawRow(var1, var3, var11, var10 * var6, var6, var8, 1.0F, PREVIEW_PROGRESS[var10], baseNameColor(var11), -1, true, var5, var4, var7);
            }
        }
    }

    private static int gridWidth(List<MobEffectInstance> var0) {
        int var1 = 0;
        int var2 = 0;

        for (MobEffectInstance var4 : var0) {
            if (var4.getEffect().value().isBeneficial()) {
                var1++;
            } else {
                var2++;
            }
        }

        return 25 * (Math.max(Math.max(var1, var2), 1) - 1) + 24;
    }

    private static int gridHeight(List<MobEffectInstance> var0) {
        boolean var1 = false;
        boolean var2 = false;

        for (MobEffectInstance var4 : var0) {
            if (var4.getEffect().value().isBeneficial()) {
                var1 = true;
            } else {
                var2 = true;
            }
        }

        return var1 && var2 ? 50 : 24;
    }

    private static void drawGrid(GuiGraphicsExtractor var0, DeltaTracker var1, List<MobEffectInstance> var2) {
        ArrayList var3 = new ArrayList(var2);
        var3.sort(Collections.reverseOrder());
        int var4 = 0;
        int var5 = 0;

        for (MobEffectInstance var7 : var3) {
            if (var7.getEffect().value().isBeneficial()) {
                var4++;
            } else {
                var5++;
            }
        }

        int var14 = Math.max(var4, var5);
        int var15 = 0;
        int var8 = 0;

        for (MobEffectInstance var10 : var3) {
            int var11;
            int var12;
            if (var10.getEffect().value().isBeneficial()) {
                var15++;
                var12 = (var14 - var15) * 25;
                var11 = 0;
            } else {
                var8++;
                var12 = (var14 - var8) * 25;
                var11 = var4 > 0 ? 26 : 0;
            }

            Identifier var13 = var10.isAmbient() ? EFFECT_BACKGROUND_AMBIENT : EFFECT_BACKGROUND;
            var0.blitSprite(RenderPipelines.GUI_TEXTURED, var13, var12, var11, 24, 24);
            EffectRingPainter.paint(var0, var1, var10, var12, var11, 24, 24, EffectRingPainter.hudLayout());
            var0.blitSprite(RenderPipelines.GUI_TEXTURED, Hud.getMobEffectSprite(var10.getEffect()), var12 + 3, var11 + 3, 18, 18);
            EffectRingPainter.paintLevel(var0, var10, var12, var11, 24, 24);
        }
    }

    private void drawLiveList(GuiGraphicsExtractor var1) {
        long var2 = MotionClock.now();
        HudConfig.WidgetConfig var4 = this.config();
        Font var5 = mc().font;
        float var6 = tickRate();
        boolean var7 = var4.effectIconDisplayName;
        int var8 = this.rowHeight();
        List var9 = sortedByDuration(activeEffects());
        this.updateRows(var9, var8, var6, var2);
        this.updateBounds(var5, var9.size(), var8, var7, var6, var2);
        if (this.rows.isEmpty() && this.height.to <= 0.0F && this.height.done(var2)) {
            this.width.snap(0.0F);
            this.height.snap(0.0F);
            this.shrinkRequestedAt = -1L;
        } else {
            float var10 = this.renderPhysicalScale();
            float var11 = this.width.value(var2);
            float var12 = this.height.value(var2);
            if (var4.showBackground && var12 > 0.0F) {
                HudDraw.pillPhysical(var1, 0.0F, 0.0F, var11, var12 + 1.0F, Math.round(var10), var10, var4.backgroundColor);
            }

            for (EffectIconWidget.Row var14 : this.rows.values()) {
                MobEffectInstance var15 = var14.effect;
                float var16 = contentScale(var14, var2);
                if (!(var16 <= 0.0F)) {
                    int var17 = Math.round(3.0F * var6);
                    boolean var18 = !var14.infinite && var14.duration < var17;
                    boolean var19 = !var18 || var2 / 200L % 2L == 0L;
                    this.drawRow(
                        var1,
                        var5,
                        var15,
                        var14.y.value(var2),
                        var8,
                        var11,
                        var16,
                        var14.progress.value(var2),
                        nameColor(var14, var15, var2),
                        durationColor(var14, var6, var2),
                        var19,
                        var7,
                        var6,
                        var10
                    );
                }
            }
        }
    }

    private void updateRows(List<MobEffectInstance> var1, int var2, float var3, long var4) {
        HashSet var6 = new HashSet();

        for (int var7 = 0; var7 < var1.size(); var7++) {
            MobEffectInstance var8 = (MobEffectInstance)var1.get(var7);
            Holder var9 = var8.getEffect();
            var6.add(var9);
            boolean var10 = var8.isInfiniteDuration();
            int var11 = var8.getDuration();
            int var12 = var8.getAmplifier();
            float var13 = var7 * var2;
            EffectIconWidget.Row var14 = this.rows.get(var9);
            if (var14 == null) {
                var14 = new EffectIconWidget.Row();
                var14.appearStart = var4;
                var14.amplifier = var12;
                var14.duration = var11;
                var14.infinite = var10;
                var14.maxDuration = var11;
                var14.progress.snap(1.0F);
                var14.y.snap(var13);
                this.rows.put(var9, var14);
            } else {
                if (var14.dying) {
                    var14.dying = false;
                    var14.shrinkStart = -1L;
                    var14.appearStart = var4;
                    var14.popStart = -1L;
                }

                if (var12 > var14.amplifier) {
                    var14.levelFlashStart = var4;
                    var14.popStart = var4;
                }

                if (!var10 && !var14.infinite && var11 > var14.duration) {
                    var14.durationFlashStart = var4;
                    var14.popStart = var4;
                }

                var14.amplifier = var12;
                var14.duration = var11;
                var14.infinite = var10;
                if (var13 != var14.y.to) {
                    var14.y.retarget(var13, var4, 500L, false);
                }
            }

            var14.effect = var8;
            if (var10 || var11 > var14.maxDuration) {
                var14.maxDuration = var11;
            }

            if (!var10) {
                int var15 = (int)(var11 / var3);
                if (var14.lastSecond >= 0 && var15 < var14.lastSecond && var11 < 10.0F * var3) {
                    var14.redFlashStart = var4;
                }

                var14.lastSecond = var15;
            }

            float var19 = !var10 && !(var14.maxDuration <= 0.0F) ? Math.min(1.0F, var11 / var14.maxDuration) : 1.0F;
            retargetProgress(var14, var19, var4);
        }

        Iterator var16 = this.rows.entrySet().iterator();

        while (var16.hasNext()) {
            Entry var17 = (Entry)var16.next();
            if (!var6.contains(var17.getKey())) {
                EffectIconWidget.Row var18 = (EffectIconWidget.Row)var17.getValue();
                if (!var18.dying) {
                    var18.dying = true;
                    retargetProgress(var18, 0.0F, var4);
                }

                if (var18.shrinkStart < 0L && var18.progress.done(var4)) {
                    var18.shrinkStart = var4;
                }

                if (var18.shrinkStart >= 0L && var4 - var18.shrinkStart >= 250L) {
                    var16.remove();
                }
            }
        }
    }

    private static void retargetProgress(EffectIconWidget.Row var0, float var1, long var2) {
        if (!(Math.abs(var1 - var0.progress.to) <= 1.0E-4F)) {
            float var4 = var0.progress.value(var2);
            boolean var5 = var1 > var4;
            var0.progress.retarget(var1, var2, var5 ? 550L : 1100L, !var5);
        }
    }

    private void updateBounds(Font var1, int var2, int var3, boolean var4, float var5, long var6) {
        ArrayList var10 = new ArrayList(this.rows.size());
        boolean var11 = false;

        for (EffectIconWidget.Row var13 : this.rows.values()) {
            var10.add(var13.effect);
            var11 |= var13.dying;
        }

        float var9;
        if (!var10.isEmpty() && (var9 = this.listTargetWidth(var1, var10, var4, var5)) != this.width.to) {
            this.width.retarget(var9, var6, 500L, false);
        }

        float var14 = var2 * var3;
        if (var14 > this.height.to) {
            this.height.retarget(var14, var6, 500L, false);
            this.shrinkRequestedAt = -1L;
        } else if (var14 < this.height.to) {
            if (this.shrinkRequestedAt < 0L) {
                this.shrinkRequestedAt = var6;
            }

            if (var6 - this.shrinkRequestedAt >= 250L && !var11) {
                this.height.retarget(var14, var6, 500L, false);
                this.shrinkRequestedAt = -1L;
            }
        } else {
            this.shrinkRequestedAt = -1L;
        }
    }

    private static float contentScale(EffectIconWidget.Row var0, long var1) {
        float var3;
        if (var0.popStart >= 0L && var1 - var0.popStart < 1000L) {
            long var4 = var1 - var0.popStart;
            var3 = var4 < 70L ? 1.0F + -0.3F * Ease.outCubic((float)var4 / 70.0F) : 0.7F + 0.3F * Ease.outElastic((float)(var4 - 70L) / 930.0F);
        } else {
            var3 = var1 - var0.appearStart < 930L ? 0.7F + 0.3F * Ease.outElastic((float)(var1 - var0.appearStart) / 930.0F) : 1.0F;
        }

        if (var0.shrinkStart >= 0L) {
            var3 *= 1.0F - Ease.inQuad((float)(var1 - var0.shrinkStart) / 250.0F);
        }

        return var3;
    }

    private static int baseNameColor(MobEffectInstance var0) {
        int var1 = var0.getEffect().value().getColor();
        int var2 = ARGB.red(var1);
        int var3 = ARGB.green(var1);
        int var4 = ARGB.blue(var1);
        return ARGB.color(255, Math.round(var2 + (255 - var2) * 0.65F), Math.round(var3 + (255 - var3) * 0.65F), Math.round(var4 + (255 - var4) * 0.65F));
    }

    private static int nameColor(EffectIconWidget.Row var0, MobEffectInstance var1, long var2) {
        int var4 = baseNameColor(var1);
        return var0.levelFlashStart >= 0L && var2 - var0.levelFlashStart < 1000L
            ? ARGB.srgbLerp(cubicFlash(var2 - var0.levelFlashStart), -16711936, var4)
            : var4;
    }

    private static int durationColor(EffectIconWidget.Row var0, float var1, long var2) {
        if (var0.durationFlashStart >= 0L && var2 - var0.durationFlashStart < 1000L) {
            return ARGB.srgbLerp(cubicFlash(var2 - var0.durationFlashStart), -16711936, -1);
        } else if (var0.infinite) {
            return -1;
        } else if (var0.duration < 3.0F * var1) {
            return -65536;
        } else {
            return var0.duration < 10.0F * var1 && var0.redFlashStart >= 0L && var2 - var0.redFlashStart < 1000L
                ? ARGB.srgbLerp(cubicFlash(var2 - var0.redFlashStart), -65536, -1)
                : -1;
        }
    }

    private static float cubicFlash(long var0) {
        float var2 = Math.min(1.0F, (float)var0 / 1000.0F);
        return var2 * var2 * var2;
    }

    private void drawRow(
        GuiGraphicsExtractor var1,
        Font var2,
        MobEffectInstance var3,
        float var4,
        int var5,
        float var6,
        float var7,
        float var8,
        int var9,
        int var10,
        boolean var11,
        boolean var12,
        float var13,
        float var14
    ) {
        Matrix3x2fStack var15 = var1.pose();
        var15.pushMatrix();
        var15.translate(0.0F, snap(var4, var14));
        int var16 = var5 - 2;
        int var17 = (var16 - 18) / 2;
        pushScale(var15, 11.0F, var17 + 9.0F, var7);
        var1.blitSprite(RenderPipelines.GUI_TEXTURED, Hud.getMobEffectSprite(var3.getEffect()), 2, var17, 18, 18);
        var15.popMatrix();
        String var18 = var12 ? nameText(var3) : null;
        String var19 = durationText(var3, var13);
        int var20 = var12 ? 20 : 9;
        int var21 = Math.max(var2.width(var19), var18 == null ? 0 : var2.width(var18));
        int var22 = (var16 - var20) / 2;
        pushScale(var15, 22.0F + var21 / 2.0F, var22 + var20 / 2.0F, var7);
        int var23 = var22;
        if (var18 != null) {
            var1.text(var2, var18, 22, var22, var9, true);
            var23 += 11;
        }

        if (var11) {
            var1.text(var2, var19, 22, var23, var10, true);
        }

        var15.popMatrix();
        float var24 = var5 - 2;
        float var25 = snap(2.0F, var14);
        float var26 = snap(var6 - 2.0F, var14);
        if (var26 > var25) {
            float var27 = Math.max(1.0F / var14, snap(1.0F, var14));
            float var28 = snap(var25 + (var26 - var25) * Math.max(0.0F, Math.min(1.0F, var8)), var14);
            int var29 = EffectRingPainter.colorOf(var3);
            int var30 = EffectRingPainter.withGreenBoost(var29, 60);
            ColorQuads var31 = new ColorQuads();
            var31.rect(var28, var24, var26, var24 + var27, EffectRingPainter.trackColor());
            var31.horizontalGradient(var25, var24, var28, var24 + var27, var30, var29);
            var31.submit(var1);
        }

        var15.popMatrix();
    }

    private static void pushScale(Matrix3x2fStack var0, float var1, float var2, float var3) {
        var0.pushMatrix();
        if (var3 != 1.0F) {
            var0.translate(var1, var2);
            var0.scale(var3, var3);
            var0.translate(-var1, -var2);
        }
    }

    private static float snap(float var0, float var1) {
        return Math.round(var0 * var1) / var1;
    }

    private static final class Row {
        MobEffectInstance effect;
        int amplifier;
        int duration;
        boolean infinite;
        int lastSecond = -1;
        float maxDuration;
        long appearStart;
        long popStart = -1L;
        long levelFlashStart = -1L;
        long durationFlashStart = -1L;
        long redFlashStart = -1L;
        final EffectIconWidget.Tween progress = new EffectIconWidget.Tween();
        final EffectIconWidget.Tween y = new EffectIconWidget.Tween();
        boolean dying;
        long shrinkStart = -1L;
    }

    private static final class Tween {
        float from;
        float to;
        long start = Long.MIN_VALUE;
        long duration;
        boolean quint;

        float value(long var1) {
            if (this.start != Long.MIN_VALUE && this.duration > 0L) {
                float var3 = (float)(var1 - this.start) / (float)this.duration;
                if (var3 >= 1.0F) {
                    return this.to;
                }

                float var4 = this.quint ? Ease.outQuint(var3) : Ease.outCubic(var3);
                return this.from + (this.to - this.from) * var4;
            } else {
                return this.to;
            }
        }

        boolean done(long var1) {
            return this.start == Long.MIN_VALUE || var1 - this.start >= this.duration;
        }

        void retarget(float var1, long var2, long var4, boolean var6) {
            this.from = this.value(var2);
            this.to = var1;
            this.start = var2;
            this.duration = var4;
            this.quint = var6;
        }

        void snap(float var1) {
            this.from = var1;
            this.to = var1;
            this.start = Long.MIN_VALUE;
        }
    }
}
