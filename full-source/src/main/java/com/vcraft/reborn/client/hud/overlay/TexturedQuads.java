package com.vcraft.reborn.client.hud.overlay;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.vcraft.reborn.mixin.client.GuiGraphicsAccessor;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
final class TexturedQuads {
    private static final int FLOATS_PER_QUAD = 16;
    private float[] data = new float[128];
    private int[] colors = new int[8];
    private int quads;
    private float minX = Float.MAX_VALUE;
    private float minY = Float.MAX_VALUE;
    private float maxX = -Float.MAX_VALUE;
    private float maxY = -Float.MAX_VALUE;

    static boolean supported(GuiGraphicsExtractor var0) {
        GuiGraphicsExtractor var2 = var0;
        GuiGraphicsAccessor var1;
        return var2 instanceof GuiGraphicsAccessor && (var1 = (GuiGraphicsAccessor)var2).vcraft$getGuiRenderState() != null;
    }

    TexturedQuads rect(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9) {
        return this.quad(var1, var2, var5, var6, var1, var4, var5, var8, var3, var4, var7, var8, var3, var2, var7, var6, var9);
    }

    TexturedQuads rotated(float var1, float var2, float var3, float var4, int var5) {
        float var6 = var3 * 0.5F;
        float var7 = (float)Math.cos(var4) * var6;
        float var8 = (float)Math.sin(var4) * var6;
        return this.quad(
            var1 - var7 + var8,
            var2 - var8 - var7,
            0.0F,
            0.0F,
            var1 - var7 - var8,
            var2 - var8 + var7,
            0.0F,
            1.0F,
            var1 + var7 - var8,
            var2 + var8 + var7,
            1.0F,
            1.0F,
            var1 + var7 + var8,
            var2 + var8 - var7,
            1.0F,
            0.0F,
            var5
        );
    }

    TexturedQuads quad(
        float var1,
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
        int var17
    ) {
        this.ensure(this.quads + 1);
        int var18 = this.quads * 16;
        float[] var19 = this.data;
        var19[var18] = var1;
        var19[var18 + 1] = var2;
        var19[var18 + 2] = var3;
        var19[var18 + 3] = var4;
        var19[var18 + 4] = var5;
        var19[var18 + 5] = var6;
        var19[var18 + 6] = var7;
        var19[var18 + 7] = var8;
        var19[var18 + 8] = var9;
        var19[var18 + 9] = var10;
        var19[var18 + 10] = var11;
        var19[var18 + 11] = var12;
        var19[var18 + 12] = var13;
        var19[var18 + 13] = var14;
        var19[var18 + 14] = var15;
        var19[var18 + 15] = var16;
        this.colors[this.quads] = var17;
        this.quads++;
        this.include(var1, var2);
        this.include(var5, var6);
        this.include(var9, var10);
        this.include(var13, var14);
        return this;
    }

    boolean isEmpty() {
        return this.quads == 0;
    }

    void submit(GuiGraphicsExtractor var1, RenderPipeline var2, Identifier var3) {
        this.submit(var1, var2, var3, null);
    }

    void submit(GuiGraphicsExtractor var1, RenderPipeline var2, Identifier var3, GpuSampler var4) {
        if (this.quads != 0 && var1 instanceof GuiGraphicsAccessor var5) {
            GuiRenderState var6 = var5.vcraft$getGuiRenderState();
            if (var6 != null) {
                AbstractTexture var7 = Minecraft.getInstance().getTextureManager().getTexture(var3);
                TextureSetup var8 = TextureSetup.singleTexture(var7.getTextureView(), var4 != null ? var4 : var7.getSampler());
                Matrix3x2f var9 = new Matrix3x2f(var1.pose());
                int var10 = (int)Math.floor(this.minX);
                int var11 = (int)Math.floor(this.minY);
                int var12 = Math.max(1, (int)Math.ceil(this.maxX) - var10);
                int var13 = Math.max(1, (int)Math.ceil(this.maxY) - var11);
                ScreenRectangle var14 = new ScreenRectangle(var10, var11, var12, var13).transformMaxBounds(var9);
                var6.addGuiElement(
                    new TexturedQuads.State(
                        var2, var8, var9, Arrays.copyOf(this.data, this.quads * 16), Arrays.copyOf(this.colors, this.quads), this.quads, var14
                    )
                );
            }
        }
    }

    private void include(float var1, float var2) {
        this.minX = Math.min(this.minX, var1);
        this.minY = Math.min(this.minY, var2);
        this.maxX = Math.max(this.maxX, var1);
        this.maxY = Math.max(this.maxY, var2);
    }

    private void ensure(int var1) {
        if (var1 > this.colors.length) {
            int var2 = Math.max(var1, this.colors.length * 2);
            this.data = Arrays.copyOf(this.data, var2 * 16);
            this.colors = Arrays.copyOf(this.colors, var2);
        }
    }

    private record State(RenderPipeline pipeline, TextureSetup textureSetup, Matrix3x2f pose, float[] data, int[] colors, int quads, ScreenRectangle bounds)
        implements GuiElementRenderState {
        @Override
        public void buildVertices(VertexConsumer var1) {
            for (int var2 = 0; var2 < this.quads; var2++) {
                int var3 = var2 * 16;
                int var4 = this.colors[var2];

                for (int var5 = 0; var5 < 4; var5++) {
                    int var6 = var3 + var5 * 4;
                    var1.addVertexWith2DPose(this.pose, this.data[var6], this.data[var6 + 1]).setUv(this.data[var6 + 2], this.data[var6 + 3]).setColor(var4);
                }
            }
        }

        @Override
        public ScreenRectangle scissorArea() {
            return null;
        }
    }
}
