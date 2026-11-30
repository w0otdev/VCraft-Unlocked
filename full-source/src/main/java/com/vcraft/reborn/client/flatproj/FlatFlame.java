package com.vcraft.reborn.client.flatproj;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.vcraft.reborn.client.render.pipeline.VCraftRenderTypes;
import com.vcraft.reborn.client.util.LightmapUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
final class FlatFlame {
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/pixel_square.png");
    private static final float TEXEL = 0.03125F;
    private static final float HALF_DEPTH = 0.02109375F;
    private static final String[] MASK = new String[]{
        "............T...", "..........T.MT..", "...........MMMM.", "..........MCCMMT", "..........MCCCM.", "...........MCM..", "............M..."
    };
    private static final int COUNT;
    private static final byte[] COL;
    private static final byte[] ROW;
    private static final byte[] KIND;
    private static final boolean[][] FILLED = new boolean[16][16];

    private FlatFlame() {
    }

    static void submit(PoseStack var0, SubmitNodeCollector var1, float var2) {
        RenderType var3 = VCraftRenderTypes.additiveParticleCulled(WHITE);
        var1.submitCustomGeometry(var0, var3, (var1x, var2x) -> draw(var1x, var2x, var2));
    }

    private static void draw(Pose var0, VertexConsumer var1, float var2) {
        for (int var3 = 0; var3 < COUNT; var3++) {
            float var8 = Mth.sin(var2 * 0.95F + var3 * 1.7F) * 0.5F + 0.5F;
            if (KIND[var3] != 2 || !(var8 < 0.45F)) {
                float var4;
                float var5;
                float var6;
                float var7;
                if (KIND[var3] == 0) {
                    var7 = 1.0F;
                    var6 = 0.86F + 0.1F * var8;
                    var5 = 0.45F;
                    var4 = 0.85F;
                } else if (KIND[var3] == 1) {
                    var7 = 1.0F;
                    var6 = 0.45F + 0.2F * var8;
                    var5 = 0.12F;
                    var4 = 0.55F + 0.3F * var8;
                } else {
                    var7 = 0.95F;
                    var6 = 0.25F;
                    var5 = 0.06F;
                    var4 = (var8 - 0.45F) * 1.4F;
                }

                byte var9 = COL[var3];
                byte var10 = ROW[var3];
                float var11 = -0.25F + var9 * 0.03125F;
                float var12 = var11 + 0.03125F;
                float var13 = 0.25F - var10 * 0.03125F;
                float var14 = var13 - 0.03125F;
                float var15 = -0.02109375F;
                float var16 = 0.02109375F;
                quad(var1, var0, var11, var14, var16, var12, var14, var16, var12, var13, var16, var11, var13, var16, 0.0F, 0.0F, 1.0F, var7, var6, var5, var4);
                quad(var1, var0, var12, var14, var15, var11, var14, var15, var11, var13, var15, var12, var13, var15, 0.0F, 0.0F, -1.0F, var7, var6, var5, var4);
                if (empty(var10, var9 + 1)) {
                    quad(
                        var1,
                        var0,
                        var12,
                        var14,
                        var16,
                        var12,
                        var14,
                        var15,
                        var12,
                        var13,
                        var15,
                        var12,
                        var13,
                        var16,
                        1.0F,
                        0.0F,
                        0.0F,
                        var7,
                        var6,
                        var5,
                        var4
                    );
                }

                if (empty(var10, var9 - 1)) {
                    quad(
                        var1,
                        var0,
                        var11,
                        var14,
                        var15,
                        var11,
                        var14,
                        var16,
                        var11,
                        var13,
                        var16,
                        var11,
                        var13,
                        var15,
                        -1.0F,
                        0.0F,
                        0.0F,
                        var7,
                        var6,
                        var5,
                        var4
                    );
                }

                if (empty(var10 - 1, var9)) {
                    quad(
                        var1,
                        var0,
                        var11,
                        var13,
                        var16,
                        var12,
                        var13,
                        var16,
                        var12,
                        var13,
                        var15,
                        var11,
                        var13,
                        var15,
                        0.0F,
                        1.0F,
                        0.0F,
                        var7,
                        var6,
                        var5,
                        var4
                    );
                }

                if (empty(var10 + 1, var9)) {
                    quad(
                        var1,
                        var0,
                        var11,
                        var14,
                        var15,
                        var12,
                        var14,
                        var15,
                        var12,
                        var14,
                        var16,
                        var11,
                        var14,
                        var16,
                        0.0F,
                        -1.0F,
                        0.0F,
                        var7,
                        var6,
                        var5,
                        var4
                    );
                }
            }
        }
    }

    private static boolean empty(int var0, int var1) {
        return var0 < 0 || var0 >= 16 || var1 < 0 || var1 >= 16 || !FILLED[var0][var1];
    }

    private static void quad(
        VertexConsumer var0,
        Pose var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        float var12,
        float var13,
        float var14,
        float var15,
        float var16,
        float var17,
        float var18,
        float var19,
        float var20
    ) {
        vertex(var0, var1, var2, var3, var4, 0.0F, 1.0F, var14, var15, var16, var17, var18, var19, var20);
        vertex(var0, var1, var5, var6, var7, 1.0F, 1.0F, var14, var15, var16, var17, var18, var19, var20);
        vertex(var0, var1, var8, var9, var10, 1.0F, 0.0F, var14, var15, var16, var17, var18, var19, var20);
        vertex(var0, var1, var11, var12, var13, 0.0F, 0.0F, var14, var15, var16, var17, var18, var19, var20);
    }

    static void vertex(
        VertexConsumer var0,
        Pose var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        float var12,
        float var13
    ) {
        var0.addVertex(var1, var2, var3, var4)
            .setColor(var10, var11, var12, var13)
            .setUv(var5, var6)
            .setOverlay(0)
            .setLight(LightmapUtil.FULL_BRIGHT)
            .setNormal(var1, var7, var8, var9);
    }

    static {
        int var1 = 0;

        for (String var4 : MASK) {
            for (char var8 : var4.toCharArray()) {
                if (var8 != '.') {
                    var1++;
                }
            }
        }

        COUNT = var1;
        COL = new byte[var1];
        ROW = new byte[var1];
        KIND = new byte[var1];
        int var11 = 0;

        for (int var10 = 0; var10 < MASK.length; var10++) {
            for (int var9 = 0; var9 < 16; var9++) {
                char var12 = MASK[var10].charAt(var9);
                if (var12 != '.') {
                    COL[var11] = (byte)var9;
                    ROW[var11] = (byte)var10;
                    KIND[var11] = (byte)(var12 == 'C' ? 0 : (var12 == 'M' ? 1 : 2));
                    FILLED[var10][var9] = true;
                    var11++;
                }
            }
        }
    }
}
