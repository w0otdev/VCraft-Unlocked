package com.vcraft.reborn.client.hud.widget;

import com.vcraft.reborn.client.hud.manager.HudConfig;
import com.vcraft.reborn.client.hud.manager.HudWidget;
import com.vcraft.reborn.client.hud.util.CpsTracker;
import com.vcraft.reborn.client.hud.util.HudDraw;
import com.vcraft.reborn.client.motion.Ease;
import com.vcraft.reborn.client.motion.MotionClock;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class KeystrokesWidget extends HudWidget {
    private static final int WIDTH = 70;
    private static final int HEIGHT = 78;
    private static final int SPACE_LINE_WIDTH = 39;
    private static final int SPACE_SHADOW = -12632257;
    private static final float PRESS_SPEED = 15.0F;
    private static final float RELEASE_SPEED = 5.0F;
    private static final float MAX_DT = 0.1F;
    private static final float PRESSED_SCALE = 0.85F;
    private static final long PRESS_IN_MS = 50L;
    private static final long PRESS_OUT_MS = 200L;
    private final KeystrokesWidget.Key up = new KeystrokesWidget.Key(KeystrokesWidget.Kind.KEY, 24, 0, 22, 22);
    private final KeystrokesWidget.Key left = new KeystrokesWidget.Key(KeystrokesWidget.Kind.KEY, 0, 24, 22, 22);
    private final KeystrokesWidget.Key down = new KeystrokesWidget.Key(KeystrokesWidget.Kind.KEY, 24, 24, 22, 22);
    private final KeystrokesWidget.Key right = new KeystrokesWidget.Key(KeystrokesWidget.Kind.KEY, 48, 24, 22, 22);
    private final KeystrokesWidget.Key lmb = new KeystrokesWidget.Key(KeystrokesWidget.Kind.LEFT_MOUSE, 0, 48, 34, 14);
    private final KeystrokesWidget.Key rmb = new KeystrokesWidget.Key(KeystrokesWidget.Kind.RIGHT_MOUSE, 36, 48, 34, 14);
    private final KeystrokesWidget.Key space = new KeystrokesWidget.Key(KeystrokesWidget.Kind.SPACE, 0, 64, 70, 14);
    private final KeystrokesWidget.Key[] keys = new KeystrokesWidget.Key[]{this.up, this.left, this.down, this.right, this.lmb, this.rmb, this.space};
    private long lastFrameMs = -1L;

    public KeystrokesWidget() {
        super("keystrokes", "Keystrokes (WASD)");
        this.fallbackLayout(0.01F, 0.3F, null, false);
    }

    @Override
    public int getWidth() {
        return 70;
    }

    @Override
    public int getHeight() {
        return 78;
    }

    private KeyMapping mapping(KeystrokesWidget.Key var1) {
        Minecraft var2 = mc();
        if (var1 == this.up) {
            return var2.options.keyUp;
        } else if (var1 == this.left) {
            return var2.options.keyLeft;
        } else if (var1 == this.down) {
            return var2.options.keyDown;
        } else if (var1 == this.right) {
            return var2.options.keyRight;
        } else {
            return var1 == this.space ? var2.options.keyJump : null;
        }
    }

    private boolean isDown(KeystrokesWidget.Key var1) {
        Minecraft var2 = mc();
        if (var2.gui.screen() != null) {
            return false;
        }

        return switch (var1.kind) {
            case LEFT_MOUSE -> var2.mouseHandler.isLeftPressed();
            case RIGHT_MOUSE -> var2.mouseHandler.isRightPressed();
            default -> {
                KeyMapping var3 = this.mapping(var1);
                yield var3 != null && var3.isDown();
            }
        };
    }

    private String label(KeystrokesWidget.Key var1, long var2) {
        if (var1.kind == KeystrokesWidget.Kind.LEFT_MOUSE) {
            int var8 = CpsTracker.getLeftCps(var2);
            return var8 > 0 ? var8 + " CPS" : "LMB";
        } else if (var1.kind == KeystrokesWidget.Kind.RIGHT_MOUSE) {
            int var7 = CpsTracker.getRightCps(var2);
            return var7 > 0 ? var7 + " CPS" : "RMB";
        } else {
            KeyMapping var4 = this.mapping(var1);
            String var5 = var4 == null ? "" : var4.getTranslatedKeyMessage().getString().toUpperCase(Locale.ROOT);
            if (var5.isEmpty()) {
                return "?";
            } else if (var5.length() > 3) {
                return var5.equals("SPACE") ? "___" : var5.substring(0, 1);
            } else {
                return var5;
            }
        }
    }

    private void update(long var1) {
        float var3 = this.lastFrameMs < 0L ? 0.0F : Math.min((float)(var1 - this.lastFrameMs) / 1000.0F, 0.1F);
        this.lastFrameMs = var1;

        for (KeystrokesWidget.Key var7 : this.keys) {
            boolean var8 = this.isDown(var7);
            if (var8 && !var7.wasDown) {
                var7.pressStart = var1;
            }

            var7.wasDown = var8;
            float var9 = var8 ? 1.0F : 0.0F;
            float var10 = var8 ? 15.0F : 5.0F;
            var7.anim = var7.anim + (var9 - var7.anim) * Math.min(var10 * var3, 1.0F);
            if (Math.abs(var9 - var7.anim) < 0.005F) {
                var7.anim = var9;
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        long var3 = MotionClock.now();
        this.update(var3);
        HudConfig.WidgetConfig var5 = this.config();

        for (KeystrokesWidget.Key var9 : this.keys) {
            this.drawKey(var1, var5, var9, this.label(var9, var3), var9.anim, var9.pressScale(var3), var3);
        }
    }

    @Override
    public void extractEditorRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        this.renderPreviewContent(var1);
    }

    @Override
    protected void renderPreviewContent(GuiGraphicsExtractor var1) {
        long var2 = MotionClock.now();
        HudConfig.WidgetConfig var4 = this.config();

        for (KeystrokesWidget.Key var8 : this.keys) {
            String var9 = var8.kind == KeystrokesWidget.Kind.LEFT_MOUSE
                ? "LMB"
                : (var8.kind == KeystrokesWidget.Kind.RIGHT_MOUSE ? "RMB" : this.label(var8, var2));
            boolean var10 = var8 == this.up;
            this.drawKey(var1, var4, var8, var9, var10 ? 0.7F : 0.0F, var10 ? 0.95F : 1.0F, var2);
        }
    }

    private void drawKey(GuiGraphicsExtractor var1, HudConfig.WidgetConfig var2, KeystrokesWidget.Key var3, String var4, float var5, float var6, long var7) {
        Matrix3x2fStack var9 = var1.pose();
        boolean var10 = var6 != 1.0F;
        if (var10) {
            float var12 = var3.x + var3.w / 2.0F;
            float var13 = var3.y + var3.h / 2.0F;
            var9.pushMatrix();
            var9.translate(var12, var13);
            var9.scale(var6, var6);
            var9.translate(-var12, -var13);
        }

        if (var2.showBackground || var5 > 0.01F) {
            int var14 = Math.round(Mth.clamp(var5, 0.0F, 1.0F) * 255.0F);
            int var15 = var2.showBackground ? ARGB.alpha(var2.backgroundColor) : Math.round(Mth.clamp(var5, 0.0F, 1.0F) * ARGB.alpha(var2.backgroundColor));
            HudDraw.pill(var1, var3.x, var3.y, var3.x + var3.w, var3.y + var3.h, ARGB.color(var15, var14, var14, var14));
        }

        if (var3.kind == KeystrokesWidget.Kind.SPACE && var4.equals("___")) {
            drawSpaceLine(var1, var2, var3, var7);
        } else {
            drawLabel(var1, var2, var3, var4, var7);
        }

        if (var10) {
            var9.popMatrix();
        }
    }

    private static void drawLabel(GuiGraphicsExtractor var0, HudConfig.WidgetConfig var1, KeystrokesWidget.Key var2, String var3, long var4) {
        Font var6 = Minecraft.getInstance().font;
        int var7 = var2.x + (var2.w - var6.width(var3)) / 2;
        int var8 = var2.y + (var2.h - 9) / 2 + 1;
        if (!var1.keystrokesRainbow) {
            var0.text(var6, var3, var7, var8, var1.textColor, true);
        } else {
            for (int var9 = 0; var9 < var3.length(); var9++) {
                String var10 = String.valueOf(var3.charAt(var9));
                var0.text(var6, var10, var7, var8, rainbow(var1, var7, var8, var4), true);
                var7 += var6.width(var10);
            }
        }
    }

    private static void drawSpaceLine(GuiGraphicsExtractor var0, HudConfig.WidgetConfig var1, KeystrokesWidget.Key var2, long var3) {
        int var8 = var2.x + (var2.w - 39) / 2;
        int var9 = var2.y + var2.h / 2;
        int var10 = var8 + 39;
        if (!var1.keystrokesRainbow) {
            var0.fill(var8 + 1, var9 + 1, var10 + 1, var9 + 2, -12632257);
            var0.fill(var8 + 1, var9, var8 + 2, var9 + 1, -12632257);
            var0.fill(var10, var9, var10 + 1, var9 + 1, -12632257);
            var0.fill(var8, var9, var10, var9 + 1, var1.textColor);
            var0.fill(var8, var9 - 1, var8 + 1, var9, var1.textColor);
            var0.fill(var10 - 1, var9 - 1, var10, var9, var1.textColor);
        } else {
            for (int var7 = var8; var7 < var10; var7++) {
                boolean var6 = var7 == var8 || var7 == var10 - 1;
                int var5 = rainbow(var1, var7, var9, var3);
                int var11 = ARGB.color(ARGB.alpha(var5), ARGB.red(var5) / 4, ARGB.green(var5) / 4, ARGB.blue(var5) / 4);
                var0.fill(var7 + 1, var9 + 1, var7 + 2, var9 + 2, var11);
                if (var6) {
                    var0.fill(var7 + 1, var9, var7 + 2, var9 + 1, var11);
                }
            }

            for (int var14 = var8; var14 < var10; var14++) {
                boolean var13 = var14 == var8 || var14 == var10 - 1;
                int var12 = rainbow(var1, var14, var9, var3);
                var0.fill(var14, var9, var14 + 1, var9 + 1, var12);
                if (var13) {
                    var0.fill(var14, var9 - 1, var14 + 1, var9, var12);
                }
            }
        }
    }

    private static int rainbow(HudConfig.WidgetConfig var0, int var1, int var2, long var3) {
        double var5 = var3 / 1000.0 * var0.keystrokesRainbowSpeed + (var1 - var2) / 200.0 * var0.keystrokesRainbowScale;
        var5 -= Math.floor(var5);
        return ARGB.color(ARGB.alpha(var0.textColor), Mth.hsvToRgb((float)var5, 0.8F, 1.0F));
    }

    private static final class Key {
        final KeystrokesWidget.Kind kind;
        final int x;
        final int y;
        final int w;
        final int h;
        float anim;
        boolean wasDown;
        long pressStart = -1L;

        Key(KeystrokesWidget.Kind var1, int var2, int var3, int var4, int var5) {
            this.kind = var1;
            this.x = var2;
            this.y = var3;
            this.w = var4;
            this.h = var5;
        }

        float pressScale(long var1) {
            if (this.pressStart < 0L) {
                return 1.0F;
            } else {
                long var3 = var1 - this.pressStart;
                if (var3 < 50L) {
                    return Mth.lerp(Ease.outCubic((float)var3 / 50.0F), 1.0F, 0.85F);
                } else {
                    return var3 < 250L ? Mth.lerp(Ease.outCubic((float)(var3 - 50L) / 200.0F), 0.85F, 1.0F) : 1.0F;
                }
            }
        }
    }

    private enum Kind {
        KEY,
        LEFT_MOUSE,
        RIGHT_MOUSE,
        SPACE;
    }
}
