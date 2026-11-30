package com.vcraft.reborn.client.hud.overlay;

import com.vcraft.reborn.client.performance.Config;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class HotbarTextOverlayRenderer {
    private static final HotbarTextOverlayRenderer INSTANCE = new HotbarTextOverlayRenderer();
    private static final int SLOTS = 9;
    private static final int WHITE = -1;
    private static final int SELECTED = -256;
    private final int[] slotX = new int[9];
    private final int[] slotY = new int[9];
    private final boolean[] slotCaptured = new boolean[9];
    private float offhandX;
    private float offhandY;
    private boolean offhandCaptured;

    private HotbarTextOverlayRenderer() {
    }

    public static HotbarTextOverlayRenderer getInstance() {
        return INSTANCE;
    }

    public void captureSlotPosition(int var1, int var2, int var3) {
        if (var1 >= 0 && var1 < 9) {
            this.slotX[var1] = var2 - 3;
            this.slotY[var1] = var3 - 3;
            this.slotCaptured[var1] = true;
        }
    }

    public void captureOffhandPosition(float var1, float var2) {
        this.offhandX = var1;
        this.offhandY = var2;
        this.offhandCaptured = true;
    }

    public void extractRenderState(GuiGraphicsExtractor var1) {
        this.renderHotbar(var1);
        this.renderOffhand(var1);
    }

    public void renderHotbar(GuiGraphicsExtractor var1) {
        Minecraft var3 = Minecraft.getInstance();
        LocalPlayer var2 = var3.player;
        if (visible(var3, var3.player)) {
            Font var4 = var3.font;
            int var5 = var2.getInventory().getSelectedSlot();
            KeyMapping[] var6 = var3.options.keyHotbarSlots;
            int var7 = var1.guiWidth();
            int var8 = var1.guiHeight();

            for (int var9 = 0; var9 < 9 && var9 < var6.length; var9++) {
                String var10 = label(var6[var9]);
                if (var10 != null) {
                    float var11 = this.slotCaptured[var9] ? this.slotX[var9] : var7 / 2 - 91 + 20 * var9;
                    float var12 = this.slotCaptured[var9] ? this.slotY[var9] : var8 - 22;
                    draw(var1, var4, var10, var11, var12, var9 == var5 ? -256 : -1);
                }
            }
        }
    }

    public void renderOffhand(GuiGraphicsExtractor var1) {
        try {
            Minecraft var4 = Minecraft.getInstance();
            LocalPlayer var5 = var4.player;
            if (!visible(var4, var5)) {
                return;
            }

            if (var5.getOffhandItem().isEmpty()) {
                return;
            }

            String var6 = label(var4.options.keySwapOffhand);
            if (var6 != null) {
                float var2;
                float var3;
                if (this.offhandCaptured) {
                    var3 = this.offhandX;
                    var2 = this.offhandY;
                } else {
                    int var7 = var1.guiWidth() / 2;
                    var3 = var5.getMainArm().getOpposite() == HumanoidArm.LEFT ? var7 - 117 : var7 + 101;
                    var2 = var1.guiHeight() - 19;
                }

                draw(var1, var4.font, var6, var3 - 3.0F, var2 - 4.0F, -1);
                return;
            }
        } finally {
            this.clearCaptures();
        }
    }

    private static boolean visible(Minecraft var0, LocalPlayer var1) {
        return Config.hotbarTextEnabled() && var1 != null && var0.font != null && !var1.isSpectator();
    }

    private static void draw(GuiGraphicsExtractor var0, Font var1, String var2, float var3, float var4, int var5) {
        float var6 = var3 + 10.0F - var1.width(var2) / 2 + 1.0F;
        float var7 = var4 - 2.0F;
        Matrix3x2fStack var8 = var0.pose();
        var8.pushMatrix();
        var8.translate(var6, var7);
        var0.text(var1, var2, 0, 0, var5, true);
        var8.popMatrix();
    }

    private void clearCaptures() {
        for (int var1 = 0; var1 < 9; var1++) {
            this.slotCaptured[var1] = false;
        }

        this.offhandCaptured = false;
    }

    private static String label(KeyMapping var0) {
        if (var0 != null && !var0.isUnbound()) {
            String var1;
            switch (var1 = var0.saveString()) {
                case "key.mouse.left":
                    return "LMB";
                case "key.mouse.right":
                    return "RMB";
                case "key.mouse.middle":
                    return "MMB";
                default:
                    if (var1.startsWith("key.mouse.")) {
                        try {
                            return "MB" + (Integer.parseInt(var1.substring("key.mouse.".length())) + 1);
                        } catch (NumberFormatException var4) {
                        }
                    }

                    if (var1.length() == "key.keyboard.".length() + 1 && var1.startsWith("key.keyboard.") && Character.isDigit(var1.charAt(var1.length() - 1))) {
                        return var1.substring(var1.length() - 1);
                    } else {
                        String var5 = var0.getTranslatedKeyMessage().getString();
                        return var5.isEmpty() ? var1 : var5;
                    }
            }
        } else {
            return null;
        }
    }
}
