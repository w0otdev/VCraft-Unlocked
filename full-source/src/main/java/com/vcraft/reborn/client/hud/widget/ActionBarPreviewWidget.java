package com.vcraft.reborn.client.hud.widget;

import com.vcraft.reborn.client.hud.manager.HudConfig;
import com.vcraft.reborn.client.hud.manager.HudEditorScreen;
import com.vcraft.reborn.client.hud.manager.HudWidget;
import com.vcraft.reborn.client.hud.util.HudDraw;
import com.vcraft.reborn.client.motion.MotionClock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class ActionBarPreviewWidget extends HudWidget {
    public static final String ID = "action_bar";
    private static final String PREVIEW_TEXT = "Press LSHIFT to dismount";
    private static final int PAD = 4;
    private static final int HEIGHT = 17;
    private static final int VANILLA_BOTTOM_OFFSET = 68;
    private static ActionBarPreviewWidget instance;
    private static Component lastMessage;
    private static int lastTicks;
    private static boolean lastAnimate;
    private static long lastCaptureMs;

    public ActionBarPreviewWidget() {
        super("action_bar", "Action Bar");
        this.fallbackLayout(0.5F, 0.9F, true, false);
        instance = this;
    }

    public static void captureOverlayMessage(Component var0, int var1, boolean var2) {
        if (var0 != null && var1 > 0 && !var0.getString().isBlank()) {
            lastMessage = var0;
            lastTicks = var1;
            lastAnimate = var2;
            lastCaptureMs = MotionClock.now();
        }
    }

    public static boolean replacesVanilla() {
        HudConfig var0 = HudConfig.get();
        return instance != null && var0.hudEnabled && var0.getWidget("action_bar").enabled;
    }

    public static void renderVanillaOverlayMessage(GuiGraphicsExtractor var0, Component var1, int var2, boolean var3) {
        Minecraft var4 = Minecraft.getInstance();
        ActionBarPreviewWidget var5 = instance;
        if (var5 != null
            && var1 != null
            && !var1.getString().isBlank()
            && var4.player != null
            && var4.level != null
            && !(var4.gui.screen() instanceof HudEditorScreen)) {
            int var6 = var0.guiWidth();
            int var7 = var0.guiHeight();
            float var8 = var5.effectiveScale();
            int var9 = var4.font.width(var1) + 8;
            float var10 = Math.round(var5.config().posX * var6 - Math.round(var9 * var8) / 2.0F);
            float var11 = Math.round(var5.config().posY * var7);
            Matrix3x2fStack var12 = var0.pose();
            var12.pushMatrix();
            var12.translate(var10 - var6 / 2.0F, var11 - (var7 - 68));
            var12.scale(var8, var8);
            var5.drawContent(var0, var4.font, var1, var2, var3);
            var12.popMatrix();
        }
    }

    private void drawContent(GuiGraphicsExtractor var1, Font var2, Component var3, int var4, boolean var5) {
        HudConfig.WidgetConfig var7 = this.config();
        int var8 = var2.width(var3) + 8;
        float var9 = ARGB.alpha(var4) / 255.0F;
        if (var7.showBackground) {
            HudDraw.pill(var1, 0, 0, var8, 17, HudDraw.scaleAlpha(var7.backgroundColor, var9));
        }

        boolean var6 = var7.textColor == -1;
        if (var6 && !var5) {
            var1.text(var2, var3, 4, 4, var4, true);
        } else {
            int var11 = var6 ? var4 & 16777215 : var7.textColor & 16777215;
            var1.text(var2, var3.getString(), 4, 4, ARGB.color(ARGB.alpha(var4), var11), true);
        }
    }

    private static float remainingTicks() {
        return lastMessage == null ? 0.0F : lastTicks - (float)(MotionClock.now() - lastCaptureMs) / 50.0F;
    }

    private Component sizingText() {
        return lastMessage != null && remainingTicks() > 0.0F ? lastMessage : Component.literal("Press LSHIFT to dismount");
    }

    @Override
    public int getWidth() {
        return mc().font.width(this.sizingText()) + 8;
    }

    @Override
    public int getHeight() {
        return 17;
    }

    @Override
    public int screenX(int var1) {
        return Math.round(this.config().posX * var1 - Math.round(this.getWidth() * this.effectiveScale()) / 2.0F);
    }

    @Override
    public int screenY(int var1) {
        return Math.round(this.config().posY * var1);
    }

    @Override
    public float posXFromScreenX(int var1, int var2) {
        return (var1 + this.scaledWidth() / 2.0F) / var2;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
    }

    @Override
    public void extractEditorRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        Font var3 = mc().font;
        float var4 = remainingTicks();
        int var5 = Mth.clamp((int)(var4 * 255.0F / 20.0F), 0, 255);
        if (lastMessage != null && var5 >= 4) {
            int var6 = lastAnimate ? Mth.hsvToArgb(var4 / 50.0F, 0.7F, 0.6F, var5) : ARGB.white(var5);
            this.drawContent(var1, var3, lastMessage, var6, lastAnimate);
        } else {
            this.drawContent(var1, var3, Component.literal("Press LSHIFT to dismount"), -1, false);
        }
    }
}
