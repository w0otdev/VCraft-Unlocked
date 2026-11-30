package com.vcraft.reborn.client.hud.overlay;

import com.vcraft.reborn.client.motion.MotionClock;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;

@Environment(EnvType.CLIENT)
final class HeartSparks {
    static final Identifier GLOW = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/glowing.png");
    static final int SPARKS_PER_HEART = 7;
    private static final float SOLID_SECONDS = 0.3F;
    private final List<HeartSparks.Spark> sparks = new ArrayList<>();
    private final RandomSource random = RandomSource.create();

    void clear() {
        this.sparks.clear();
    }

    boolean isEmpty() {
        return this.sparks.isEmpty();
    }

    RandomSource random() {
        return this.random;
    }

    void burst(float var1, float var2, HeartSparks.Palette var3) {
        long var4 = MotionClock.now();

        for (int var6 = 0; var6 < 7; var6++) {
            this.sparks
                .add(
                    new HeartSparks.Spark(
                        var1,
                        var2,
                        var4,
                        this.range(0.85F, 1.2F),
                        this.range(-36.0F, 36.0F),
                        this.range(-85.0F, -30.0F),
                        this.range(120.0F, 190.0F),
                        this.range(6.0F, 7.55F),
                        this.range(2.0F, 3.65F),
                        var3.pick(this.random)
                    )
                );
        }
    }

    void render(GuiGraphicsExtractor var1) {
        if (!this.sparks.isEmpty()) {
            long var2 = MotionClock.now();

            for (int var4 = this.sparks.size() - 1; var4 >= 0; var4--) {
                HeartSparks.Spark var6 = this.sparks.get(var4);
                float var7 = (float)(var2 - var6.bornMs) / 1000.0F;
                if (var7 >= var6.life) {
                    this.sparks.remove(var4);
                } else {
                    float var5 = var7 < 0.3F ? 1.0F : 1.0F - (var7 - 0.3F) / (var6.life - 0.3F);
                    if (!(var5 <= 0.01F)) {
                        float var9 = var6.x0 + var6.vx * var7;
                        float var10 = var6.y0 + var6.vy * var7 + 0.5F * var6.gravity * var7 * var7;
                        float var11 = var6.size0 + (var6.size1 - var6.size0) * (var7 / var6.life);
                        int var12 = Math.round(var11);
                        if (var12 > 0) {
                            int var13 = Math.round(var9 - var11 * 0.5F);
                            int var14 = Math.round(var10 - var11 * 0.5F);
                            var1.blit(RenderPipelines.GUI_TEXTURED, GLOW, var13, var14, 0.0F, 0.0F, var12, var12, 16, 16, 16, 16, ARGB.color(var5, var6.rgb));
                        }
                    }
                }
            }
        }
    }

    float range(float var1, float var2) {
        return var1 + (var2 - var1) * this.random.nextFloat();
    }

    static int between(RandomSource var0, int var1, int var2) {
        int var3 = channel(var0, ARGB.red(var1), ARGB.red(var2));
        int var4 = channel(var0, ARGB.green(var1), ARGB.green(var2));
        int var5 = channel(var0, ARGB.blue(var1), ARGB.blue(var2));
        return ARGB.color(var3, var4, var5);
    }

    static int golden(RandomSource var0) {
        float var1 = 0.7F + 0.2F * var0.nextFloat();
        float var2 = 0.1F + 0.15F * var0.nextFloat();
        return ARGB.colorFromFloat(1.0F, 1.0F, var1, var2);
    }

    private static int channel(RandomSource var0, int var1, int var2) {
        return Math.round(var1 + (var2 - var1) * var0.nextFloat());
    }

    @FunctionalInterface
    interface Palette {
        int pick(RandomSource var1);
    }

    private record Spark(float x0, float y0, long bornMs, float life, float vx, float vy, float gravity, float size0, float size1, int rgb) {
    }
}
