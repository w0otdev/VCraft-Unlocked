package com.vcraft.reborn.client.motion;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Objective;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class TabListPop {
    private static final float FROM = 0.9F;
    private static final long DURATION_MS = 300L;
    private static final int TOP = 10;
    private static final int ROW = 9;
    private static final int MAX_ROWS = 20;
    private static final int MAX_PLAYERS = 80;
    private static boolean animating;
    private static long startMs;

    private TabListPop() {
    }

    public static void visibilityChanged(boolean var0) {
        if (var0) {
            animating = true;
            startMs = MotionClock.now();
        } else {
            animating = false;
        }
    }

    public static boolean push(GuiGraphicsExtractor var0, int var1, @Nullable Objective var2, @Nullable Component var3, @Nullable Component var4) {
        if (!animating) {
            return false;
        } else {
            float var5 = (float)(MotionClock.now() - startMs) / 300.0F;
            if (var5 >= 1.0F) {
                animating = false;
                return false;
            } else {
                float var6 = 0.9F + 0.100000024F * Ease.outBack(var5);
                float var7 = var1 / 2.0F;
                float var8 = listCenterY(var1, var2, var3, var4);
                Matrix3x2fStack var9 = var0.pose();
                var9.pushMatrix();
                var9.translate(var7, var8);
                var9.scale(var6, var6);
                var9.translate(-var7, -var8);
                return true;
            }
        }
    }

    public static void pop(GuiGraphicsExtractor var0, boolean var1) {
        if (var1) {
            var0.pose().popMatrix();
        }
    }

    private static float listCenterY(int var0, @Nullable Objective var1, @Nullable Component var2, @Nullable Component var3) {
        Minecraft var4 = Minecraft.getInstance();
        Font var5 = var4.font;
        ClientPacketListener var6 = var4.getConnection();
        int var7 = var6 == null ? 1 : Math.min(80, var6.getListedOnlinePlayers().size());
        int var8 = Math.max(1, var7);

        for (int var9 = 1; var8 > 20; var8 = (var7 + var9 - 1) / var9) {
            var9++;
        }

        int var10 = Math.max(1, var0 - 50);
        float var11 = var8 * 9;
        if (var2 != null) {
            var11 += var5.split(var2, var10).size() * 9 + 1;
        }

        if (var3 != null) {
            var11 += var5.split(var3, var10).size() * 9 + 1;
        }

        if (var1 != null) {
            var11 += 2.0F;
        }

        return 10.0F + var11 / 2.0F;
    }
}
