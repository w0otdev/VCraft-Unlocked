package com.vcraft.reborn.client.gui.scroll;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class SwitcherGlide {
    private static final int FRAME = 26;
    private static final Glide X = new Glide();
    private static boolean primed;
    private static boolean selected;
    private static int targetX;
    private static int targetY;

    private SwitcherGlide() {
    }

    public static boolean active() {
        return ScrollSettings.hotbarActive();
    }

    public static void opened() {
        primed = false;
        selected = false;
    }

    public static void select(int var0, int var1) {
        targetX = var0;
        targetY = var1;
        selected = true;
    }

    public static void draw(GuiGraphicsExtractor var0, Identifier var1) {
        if (selected) {
            selected = false;
            if (!primed) {
                X.jump(targetX);
                primed = true;
            } else if (X.target() != targetX) {
                X.aim(targetX);
            }

            float var2 = PixelGrid.snap(X.update(0.2F, PixelGrid.epsilon()));
            Matrix3x2fStack var3 = var0.pose();
            var3.pushMatrix();
            var3.translate(var2, 0.0F);
            var0.blitSprite(RenderPipelines.GUI_TEXTURED, var1, 0, targetY, 26, 26);
            var3.popMatrix();
        }
    }
}
