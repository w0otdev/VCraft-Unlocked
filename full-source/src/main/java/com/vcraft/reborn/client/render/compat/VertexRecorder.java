package com.vcraft.reborn.client.render.compat;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class VertexRecorder implements VertexConsumer {
    private static final int VERTEX = 0;
    private static final int COLOR_RGBA = 1;
    private static final int COLOR_ARGB = 2;
    private static final int UV = 3;
    private static final int UV1 = 4;
    private static final int UV2 = 5;
    private static final int NORMAL = 6;
    private static final int LINE_WIDTH = 7;
    private static final int UV3 = 8;
    private int[] data = new int[256];
    private int size;

    private void put(int var1, int var2) {
        this.ensure(2);
        this.data[this.size++] = var1;
        this.data[this.size++] = var2;
    }

    private void put(int var1, int var2, int var3) {
        this.ensure(3);
        this.data[this.size++] = var1;
        this.data[this.size++] = var2;
        this.data[this.size++] = var3;
    }

    private void put(int var1, int var2, int var3, int var4) {
        this.ensure(4);
        this.data[this.size++] = var1;
        this.data[this.size++] = var2;
        this.data[this.size++] = var3;
        this.data[this.size++] = var4;
    }

    private void ensure(int var1) {
        if (this.size + var1 > this.data.length) {
            this.data = Arrays.copyOf(this.data, Math.max(this.data.length * 2, this.size + var1));
        }
    }

    private static int f(float var0) {
        return Float.floatToRawIntBits(var0);
    }

    private static float f(int var0) {
        return Float.intBitsToFloat(var0);
    }

    @Override
    public VertexConsumer addVertex(float var1, float var2, float var3) {
        this.put(0, f(var1), f(var2), f(var3));
        return this;
    }

    @Override
    public VertexConsumer setColor(int var1, int var2, int var3, int var4) {
        this.ensure(5);
        this.data[this.size++] = 1;
        this.data[this.size++] = var1;
        this.data[this.size++] = var2;
        this.data[this.size++] = var3;
        this.data[this.size++] = var4;
        return this;
    }

    @Override
    public VertexConsumer setColor(int var1) {
        this.put(2, var1);
        return this;
    }

    @Override
    public VertexConsumer setUv(float var1, float var2) {
        this.put(3, f(var1), f(var2));
        return this;
    }

    @Override
    public VertexConsumer setUv1(int var1, int var2) {
        this.put(4, var1, var2);
        return this;
    }

    @Override
    public VertexConsumer setUv2(int var1, int var2) {
        this.put(5, var1, var2);
        return this;
    }

    @Override
    public VertexConsumer setUv3(float var1, float var2) {
        this.put(8, f(var1), f(var2));
        return this;
    }

    @Override
    public VertexConsumer setNormal(float var1, float var2, float var3) {
        this.put(6, f(var1), f(var2), f(var3));
        return this;
    }

    @Override
    public VertexConsumer setLineWidth(float var1) {
        this.put(7, f(var1));
        return this;
    }

    void replay(VertexConsumer var1) {
        byte var2 = 0;

        while (var2 < this.size) {
            switch (this.data[var2]) {
                case 0:
                    var1.addVertex(f(this.data[var2 + 1]), f(this.data[var2 + 2]), f(this.data[var2 + 3]));
                    var2 += 4;
                    break;
                case 1:
                    var1.setColor(this.data[var2 + 1], this.data[var2 + 2], this.data[var2 + 3], this.data[var2 + 4]);
                    var2 += 5;
                    break;
                case 2:
                    var1.setColor(this.data[var2 + 1]);
                    var2 += 2;
                    break;
                case 3:
                    var1.setUv(f(this.data[var2 + 1]), f(this.data[var2 + 2]));
                    var2 += 3;
                    break;
                case 4:
                    var1.setUv1(this.data[var2 + 1], this.data[var2 + 2]);
                    var2 += 3;
                    break;
                case 5:
                    var1.setUv2(this.data[var2 + 1], this.data[var2 + 2]);
                    var2 += 3;
                    break;
                case 6:
                    var1.setNormal(f(this.data[var2 + 1]), f(this.data[var2 + 2]), f(this.data[var2 + 3]));
                    var2 += 4;
                    break;
                case 7:
                    var1.setLineWidth(f(this.data[var2 + 1]));
                    var2 += 2;
                    break;
                case 8:
                    var1.setUv3(f(this.data[var2 + 1]), f(this.data[var2 + 2]));
                    var2 += 3;
                    break;
                default:
                    throw new IllegalStateException("Unknown vertex op " + this.data[var2]);
            }
        }
    }
}
