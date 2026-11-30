package com.vcraft.reborn.client.hud.rings;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.vcraft.reborn.mixin.client.GuiGraphicsAccessor;
import java.util.Arrays;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.joml.Matrix3x2f;

public final class ColorQuads {
    private float[] xy = new float[64];
    private int[] colors = new int[32];
    private int quads;
    private float minX = Float.MAX_VALUE;
    private float minY = Float.MAX_VALUE;
    private float maxX = -Float.MAX_VALUE;
    private float maxY = -Float.MAX_VALUE;

    public ColorQuads quad(
        float var1, float var2, int var3, float var4, float var5, int var6, float var7, float var8, int var9, float var10, float var11, int var12
    ) {
        this.ensure(this.quads + 1);
        int var13 = this.quads * 8;
        this.xy[var13] = var1;
        this.xy[var13 + 1] = var2;
        this.xy[var13 + 2] = var4;
        this.xy[var13 + 3] = var5;
        this.xy[var13 + 4] = var7;
        this.xy[var13 + 5] = var8;
        this.xy[var13 + 6] = var10;
        this.xy[var13 + 7] = var11;
        int var14 = this.quads * 4;
        this.colors[var14] = var3;
        this.colors[var14 + 1] = var6;
        this.colors[var14 + 2] = var9;
        this.colors[var14 + 3] = var12;
        this.quads++;
        this.include(var1, var2);
        this.include(var4, var5);
        this.include(var7, var8);
        this.include(var10, var11);
        return this;
    }

    public ColorQuads horizontalGradient(float var1, float var2, float var3, float var4, int var5, int var6) {
        return !(var3 <= var1) && !(var4 <= var2) ? this.quad(var1, var2, var5, var1, var4, var5, var3, var4, var6, var3, var2, var6) : this;
    }

    public ColorQuads verticalGradient(float var1, float var2, float var3, float var4, int var5, int var6) {
        return !(var3 <= var1) && !(var4 <= var2) ? this.quad(var1, var2, var5, var1, var4, var6, var3, var4, var6, var3, var2, var5) : this;
    }

    public ColorQuads rect(float var1, float var2, float var3, float var4, int var5) {
        return this.horizontalGradient(var1, var2, var3, var4, var5, var5);
    }

    public boolean isEmpty() {
        return this.quads == 0;
    }

    public void submit(GuiGraphicsExtractor var1) {
        if (this.quads != 0 && var1 instanceof GuiGraphicsAccessor var2) {
            GuiRenderState var3 = var2.vcraft$getGuiRenderState();
            if (var3 != null) {
                Matrix3x2f var4 = new Matrix3x2f(var1.pose());
                int var5 = (int)Math.floor(this.minX);
                int var6 = (int)Math.floor(this.minY);
                int var7 = Math.max(1, (int)Math.ceil(this.maxX) - var5);
                int var8 = Math.max(1, (int)Math.ceil(this.maxY) - var6);
                ScreenRectangle var9 = new ScreenRectangle(var5, var6, var7, var8).transformMaxBounds(var4);
                var3.addGuiElement(
                    new ColorQuads.State(
                        RenderPipelines.GUI, var4, Arrays.copyOf(this.xy, this.quads * 8), Arrays.copyOf(this.colors, this.quads * 4), this.quads, var9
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
        if (var1 * 8 > this.xy.length) {
            int var2 = Math.max(var1 * 8, this.xy.length * 2);
            this.xy = Arrays.copyOf(this.xy, var2);
            this.colors = Arrays.copyOf(this.colors, var2 / 2);
        }
    }

    private record State(RenderPipeline pipeline, Matrix3x2f pose, float[] xy, int[] colors, int quads, ScreenRectangle bounds)
        implements GuiElementRenderState {
        @Override
        public void buildVertices(VertexConsumer var1) {
            for (int var2 = 0; var2 < this.quads; var2++) {
                int var3 = var2 * 8;
                int var4 = var2 * 4;

                for (int var5 = 0; var5 < 4; var5++) {
                    var1.addVertexWith2DPose(this.pose, this.xy[var3 + var5 * 2], this.xy[var3 + var5 * 2 + 1]).setColor(this.colors[var4 + var5]);
                }
            }
        }

        @Override
        public TextureSetup textureSetup() {
            return TextureSetup.noTexture();
        }

        @Override
        public ScreenRectangle scissorArea() {
            return null;
        }
    }
}
