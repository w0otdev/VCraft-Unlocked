package com.vcraft.reborn.client.particles.world;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.render.FxDraw;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class Wind extends WorldEffect {
    private static final Wind INSTANCE = new Wind();
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/glowing.png");
    private static final float BASE_OPACITY = 0.65F;
    private static final int FADE_TICKS = 10;
    private static final int BURST_TICKS = 6;
    private final List<Wind.Line> lines = new ArrayList<>();
    private int burstTicks;
    private final Vector3f forward = new Vector3f();

    private Wind() {
    }

    public static Wind getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "wind";
    }

    @Override
    protected void clear() {
        this.lines.clear();
        this.burstTicks = 0;
    }

    public void spawnLungeScreenParticles() {
        if (this.enabled()) {
            this.burstTicks = 6;
        }
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        this.lines.removeIf(var0 -> {
            var0.x = var0.x + var0.vx;
            var0.y = var0.y + var0.vy;
            var0.z = var0.z + var0.vz;
            return ++var0.age >= var0.life;
        });
        LocalPlayer var6 = var1.player;
        if (var6 != null) {
            float var7 = var1.gameRenderer.mainCamera().getFov();
            if (!(var7 > 1.0F)) {
                var7 = 70.0F;
            }

            float var8 = (float)Math.tan(Math.toRadians(var7) * 0.5);
            float var9 = var1.getWindow().getHeight() > 0 ? (float)var1.getWindow().getWidth() / var1.getWindow().getHeight() : 1.7777778F;
            double var10 = var6.getX() - var6.xo;
            double var12 = var6.getZ() - var6.zo;
            if (var6.isSprinting() && var6.hasEffect(MobEffects.SPEED) && !var6.isPassenger() && var10 * var10 + var12 * var12 > 0.0025000000000000005) {
                for (int var14 = 0; var14 < 2; var14++) {
                    this.forwardLine(var8, var9, false);
                }
            }

            Entity var19 = var6.getVehicle() != null ? var6.getVehicle() : var6;
            double var15 = (var19.getY() - var19.yo) * 20.0;
            if (var15 <= -20.0) {
                for (int var3 = 0; var3 < 2; var3++) {
                    this.verticalLine(var8, var9, true, var1.getWindow().getHeight());
                }
            } else if (var15 >= 18.0) {
                for (int var17 = 0; var17 < 2; var17++) {
                    this.verticalLine(var8, var9, false, var1.getWindow().getHeight());
                }
            }

            if (this.burstTicks > 0) {
                this.burstTicks--;

                for (int var18 = 0; var18 < 8; var18++) {
                    this.forwardLine(var8, var9, true);
                }
            }
        }
    }

    private void forwardLine(float var1, float var2, boolean var3) {
        Wind.Line var4 = new Wind.Line();
        var4.z = var3 ? Fx.range(9.0F, 17.0F) : Fx.range(15.0F, 25.0F);
        float var5 = var4.z * var1;
        float var6 = var5 * var2;
        float var7 = Math.min(var6, var5);
        float var8 = var3 ? var7 * 0.18F : Math.min(5.0F, var7 * 0.9F);
        float var9 = Fx.range(var8, var7 * (var3 ? 0.85F : 0.95F));
        float var10 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
        var4.x = Mth.cos(var10) * var9;
        var4.y = Mth.sin(var10) * var9;
        var4.wx = -Mth.sin(var10);
        var4.wy = Mth.cos(var10);
        var4.vz = var3 ? -Fx.range(4.8F, 6.96F) : -Fx.range(2.4F, 3.9F);
        var4.halfWidth = var3 ? Fx.range(0.08F, 0.12F) : 0.15F;
        var4.halfLength = var3 ? Fx.range(1.9F, 3.1F) : 4.0F;
        var4.life = var3 ? 16 : 40;
        var4.alpha = var3 ? 0.95F : 1.0F;
        this.lines.add(var4);
    }

    private void verticalLine(float var1, float var2, boolean var3, int var4) {
        Wind.Line var5 = new Wind.Line();
        var5.vertical = true;
        var5.z = 10.0F;
        float var6 = var5.z * var1;
        float var7 = var6 * var2;
        float var8 = var4 > 0 ? 80.0F * (2.0F * var6 / var4) : 0.5F;
        var5.x = (Fx.RANDOM.nextBoolean() ? 1.0F : -1.0F) * var7 * Fx.range(0.6F, 1.0F);
        if (var3) {
            var5.y = -(var6 + var8) - Fx.range(0.0F, 6.5F);
            var5.vy = Fx.range(1.75F, 3.5F);
        } else {
            var5.y = var6 + var8 + Fx.range(0.0F, 4.0F);
            var5.vy = -Fx.range(1.75F, 3.5F);
        }

        var5.wx = 1.0F;
        var5.halfWidth = 0.1F;
        var5.halfLength = 3.0F;
        var5.life = 40;
        var5.alpha = 1.0F;
        this.lines.add(var5);
    }

    @Override
    protected void render(Frame var1) {
        if (!this.lines.isEmpty()) {
            VertexConsumer var2 = var1.additiveNoDepth(TEXTURE);
            this.forward.set(var1.camera.forwardVector());
            Vector3f var3 = var1.right;
            Vector3f var4 = var1.up;
            Vector3f var5 = this.forward;
            float var6 = var1.partialTick;

            for (Wind.Line var8 : this.lines) {
                float var12 = var8.age + var6;
                float var13 = Math.min(1.0F, var12 / 10.0F) * Math.min(1.0F, (var8.life - var12) / 10.0F) * 0.65F * var8.alpha;
                if (!(var13 <= 0.01F)) {
                    float var14 = var8.x + var8.vx * var6;
                    float var15 = var8.y + var8.vy * var6;
                    float var16 = var8.z + var8.vz * var6;
                    float var17 = var3.x * var14 + var4.x * var15 + var5.x * var16;
                    float var18 = var3.y * var14 + var4.y * var15 + var5.y * var16;
                    float var19 = var3.z * var14 + var4.z * var15 + var5.z * var16;
                    float var9;
                    float var10;
                    float var11;
                    if (var8.vertical) {
                        var11 = var4.x;
                        var10 = var4.y;
                        var9 = var4.z;
                    } else {
                        var11 = var5.x;
                        var10 = var5.y;
                        var9 = var5.z;
                    }

                    float var20 = var3.x * var8.wx + var4.x * var8.wy;
                    float var21 = var3.y * var8.wx + var4.y * var8.wy;
                    float var22 = var3.z * var8.wx + var4.z * var8.wy;
                    float var23 = var8.halfLength;
                    float var24 = var8.halfWidth;
                    int var25 = 15728880;
                    FxDraw.vertex(
                        var2,
                        var1.pose,
                        var17 - var11 * var23 - var20 * var24,
                        var18 - var10 * var23 - var21 * var24,
                        var19 - var9 * var23 - var22 * var24,
                        0.0F,
                        1.0F,
                        1.0F,
                        1.0F,
                        1.0F,
                        var13,
                        var25
                    );
                    FxDraw.vertex(
                        var2,
                        var1.pose,
                        var17 + var11 * var23 - var20 * var24,
                        var18 + var10 * var23 - var21 * var24,
                        var19 + var9 * var23 - var22 * var24,
                        0.0F,
                        0.0F,
                        1.0F,
                        1.0F,
                        1.0F,
                        var13,
                        var25
                    );
                    FxDraw.vertex(
                        var2,
                        var1.pose,
                        var17 + var11 * var23 + var20 * var24,
                        var18 + var10 * var23 + var21 * var24,
                        var19 + var9 * var23 + var22 * var24,
                        1.0F,
                        0.0F,
                        1.0F,
                        1.0F,
                        1.0F,
                        var13,
                        var25
                    );
                    FxDraw.vertex(
                        var2,
                        var1.pose,
                        var17 - var11 * var23 + var20 * var24,
                        var18 - var10 * var23 + var21 * var24,
                        var19 - var9 * var23 + var22 * var24,
                        1.0F,
                        1.0F,
                        1.0F,
                        1.0F,
                        1.0F,
                        var13,
                        var25
                    );
                }
            }
        }
    }

    private static final class Line {
        float x;
        float y;
        float z;
        float vx;
        float vy;
        float vz;
        float halfWidth;
        float halfLength;
        float alpha;
        float wx;
        float wy;
        boolean vertical;
        int age;
        int life;
    }
}
