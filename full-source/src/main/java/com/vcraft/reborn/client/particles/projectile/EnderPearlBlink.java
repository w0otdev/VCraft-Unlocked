package com.vcraft.reborn.client.particles.projectile;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.motion.Ease;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.Particles;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.render.FxDraw;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class EnderPearlBlink extends WorldEffect {
    private static final EnderPearlBlink INSTANCE = new EnderPearlBlink();
    private static final Identifier SPARKLE_TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/teleport_dust.png");
    private static final Identifier CIRCLE_TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/teleport.png");
    private static final Identifier STREAK_TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/non_glowing.png");
    private static final double MAX_DISTANCE = 220.0;
    private static final int SPARKLE_FRAMES = 8;
    private static final float SPARKLE_HOLD_TICKS = 16.0F;
    private static final int SPARKLE_CAP = 320;
    private static final int CIRCLE_CAP = 16;
    private static final int STREAK_CAP = 128;
    private static final int SPARKLE_LOW = 10701567;
    private static final int SPARKLE_HIGH = 16738009;
    private static final int STREAK_PINK = 16547836;
    private final Int2ObjectOpenHashMap<EnderPearlBlink.Pearl> pearls = new Int2ObjectOpenHashMap<>();
    private final List<EnderPearlBlink.Circle> circles = new ArrayList<>();
    private final List<EnderPearlBlink.Sparkle> sparkles = new ArrayList<>();
    private final List<EnderPearlBlink.Streak> streaks = new ArrayList<>();
    private final Vector3f side = new Vector3f();
    private final Vector3f other = new Vector3f();

    private EnderPearlBlink() {
    }

    public static EnderPearlBlink getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "ender_pearl_blink";
    }

    @Override
    protected void clear() {
        this.pearls.clear();
        this.circles.clear();
        this.sparkles.clear();
        this.streaks.clear();
    }

    public void onLevelChanged() {
        this.clear();
    }

    public void onEnderPearlTick(ThrownEnderpearl var1) {
        if (this.enabled() && Particles.clientLevel(var1.level()) != null) {
            EnderPearlBlink.Pearl var2 = this.pearls.get(var1.getId());
            if (var2 == null) {
                var2 = new EnderPearlBlink.Pearl();
                this.pearls.put(var1.getId(), var2);
            }

            if (var2.impact == null) {
                var2.last = var1.position();
                var2.motion = var1.getDeltaMovement();
            }
        }
    }

    public void onEnderPearlImpact(ThrownEnderpearl var1, Vec3 var2) {
        if (this.enabled() && Particles.clientLevel(var1.level()) != null) {
            EnderPearlBlink.Pearl var3 = this.pearls.get(var1.getId());
            if (var3 == null) {
                var3 = new EnderPearlBlink.Pearl();
                this.pearls.put(var1.getId(), var3);
            }

            if (var3.impact == null) {
                var3.impact = var2;
            }
        }
    }

    public void onEntityRemoved(int var1) {
        EnderPearlBlink.Pearl var4 = this.pearls.remove(var1);
        if (var4 != null && this.enabled()) {
            ClientLevel var5 = Minecraft.getInstance().level;
            if (var5 != null) {
                Vec3 var6 = var4.impact;
                BlockHitResult var3;
                if (var6 == null
                    && var4.last != null
                    && (var3 = var5.clip(
                                new ClipContext(var4.last, var4.last.add(var4.motion.scale(2.0)), Block.COLLIDER, Fluid.NONE, CollisionContext.empty())
                            ))
                            .getType()
                        != Type.MISS) {
                    var6 = var3.getLocation();
                }

                if (var6 != null) {
                    Vec3 var2 = Minecraft.getInstance().gameRenderer.mainCamera().position();
                    if (!(var2.distanceToSqr(var6) > 48400.0)) {
                        this.burst(var5, var6);
                    }
                }
            }
        }
    }

    private void burst(ClientLevel var1, Vec3 var2) {
        BlockHitResult var5 = var1.clip(
            new ClipContext(var2.add(0.0, 4.0, 0.0), var2.add(0.0, -4.0, 0.0), Block.COLLIDER, Fluid.NONE, CollisionContext.empty())
        );
        double var6 = var5.getType() != Type.MISS ? var5.getLocation().y + 0.02 : var2.y;
        double var8 = var2.x;
        double var10 = var2.z;
        if (this.circles.size() < 16) {
            EnderPearlBlink.Circle var12 = new EnderPearlBlink.Circle();
            var12.x = var8;
            var12.y = var6;
            var12.z = var10;
            var12.rotation = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
            this.circles.add(var12);
        }

        int var18 = Math.min(40, 320 - this.sparkles.size());

        for (int var4 = 0; var4 < var18; var4++) {
            EnderPearlBlink.Sparkle var3 = new EnderPearlBlink.Sparkle();
            var3.cx = var8;
            var3.cz = var10;
            var3.y = var6 + Fx.signed(0.2F);
            var3.angle = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
            var3.startRadius = Fx.range(0.15F, 0.4F);
            var3.endRadius = Fx.range(3.4F, 4.2F);
            var3.life = Fx.range(1.71F, 1.89F) * 20.0F;
            var3.half = Fx.range(0.06F, 0.2F);
            var3.rotation = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
            var3.spin = Fx.signed(3.0F) / 20.0F;
            var3.frame = Fx.RANDOM.nextInt(8);
            int var13 = ARGB.srgbLerp(Fx.RANDOM.nextFloat(), 10701567, 16738009);
            var3.color = ARGB.scaleRGB(var13, Fx.range(0.7F, 1.3F)) & 16777215;
            this.sparkles.add(var3);
        }

        var18 = Math.min(12, 128 - this.streaks.size());

        for (int var17 = 0; var17 < var18; var17++) {
            EnderPearlBlink.Streak var16 = new EnderPearlBlink.Streak();
            float var20 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
            float var14 = Fx.range(0.58F, 0.75F);
            var16.x = var8 + Mth.cos(var20) * var14;
            var16.y = var6 + 0.03;
            var16.z = var10 + Mth.sin(var20) * var14;
            float var15 = Fx.range(1.08F, 1.32F);
            var16.life = var15 * 20.0F;
            var16.height = Fx.range(1.85F, 3.35F) * var15;
            var16.exponent = Fx.range(1.45F, 3.2F);
            var16.size = Fx.range(0.12F, 0.155F);
            var16.scaleW = Fx.range(0.5F, 1.1F);
            var16.scaleL = Fx.range(0.5F, 1.1F);
            var16.stretch = Fx.range(36.0F, 62.0F);
            var16.lag = Fx.range(0.03F, 0.09F) * 20.0F;
            var16.alpha = Fx.range(0.7F, 1.0F);
            this.streaks.add(var16);
        }
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        this.circles.removeIf(var0 -> ++var0.age >= 20);
        this.sparkles.removeIf(var0 -> {
            var0.age++;
            return var0.age >= var0.life;
        });
        this.streaks.removeIf(var0 -> {
            var0.age++;
            return var0.age >= var0.life;
        });
    }

    private static float risePosition(EnderPearlBlink.Streak var0, float var1) {
        float var2 = Mth.clamp(var1 / var0.life, 0.0F, 1.0F);
        return var0.height * (1.0F - (float)Math.pow(1.0F - var2, var0.exponent));
    }

    @Override
    protected void render(Frame var1) {
        float var6 = var1.partialTick;
        if (!this.circles.isEmpty()) {
            VertexConsumer var5 = var1.translucent(CIRCLE_TEXTURE);

            for (EnderPearlBlink.Circle var8 : this.circles) {
                float var4 = var8.age + var6;
                float var3 = var4 / 20.0F;
                float var2 = Ease.outCubic(var3 / 0.58F) * 1.5F;
                float var9 = var3 < 0.58F ? 1.0F : 1.0F - inQuint((var3 - 0.58F) / 0.42F);
                float var10 = var8.rotation + var3 * 222.0F * (float) (Math.PI / 180.0);
                Quads.flat(var1, var5, var8.x, var8.y, var8.z, var2, var10, 16777215, Math.max(0.0F, var9), 0.0F, 0.0F, 1.0F, 1.0F, 15728880);
            }
        }

        if (!this.sparkles.isEmpty()) {
            VertexConsumer var20 = var1.additive(SPARKLE_TEXTURE);

            for (EnderPearlBlink.Sparkle var24 : this.sparkles) {
                float var19 = var24.age + var6;
                float var18 = Math.min(1.0F, var19 / var24.life);
                float var17 = Mth.lerp(Ease.outCubic(var18), var24.startRadius, var24.endRadius);
                double var26 = var24.cx + Mth.cos(var24.angle) * var17;
                double var11 = var24.y + 0.1 * var18;
                double var13 = var24.cz + Mth.sin(var24.angle) * var17;
                float var15 = Mth.clamp((var24.life - var19) / (var24.life - 16.0F), 0.0F, 1.0F);
                float var16 = (var19 < 16.0F ? 0.95F : 0.95F * var15 * var15) * nearCameraFade(var1, var26, var11, var13);
                Quads.billboard(
                    var1,
                    var20,
                    var26,
                    var11,
                    var13,
                    var24.half,
                    var24.rotation + var24.spin * var19,
                    var24.color,
                    var16,
                    var24.frame / 8.0F,
                    0.0F,
                    (var24.frame + 1) / 8.0F,
                    1.0F,
                    15728880
                );
            }
        }

        if (!this.streaks.isEmpty()) {
            VertexConsumer var21 = var1.additive(STREAK_TEXTURE);

            for (EnderPearlBlink.Streak var25 : this.streaks) {
                this.drawStreak(var1, var21, var25, var25.age + var6);
            }
        }
    }

    private static float nearCameraFade(Frame var0, double var1, double var3, double var5) {
        double var7 = var1 - var0.camPos.x;
        double var9 = var3 - var0.camPos.y;
        double var11 = var5 - var0.camPos.z;
        double var13 = Math.sqrt(var7 * var7 + var9 * var9 + var11 * var11);
        return Mth.clamp((float)((var13 - 0.8) / 1.5), 0.0F, 1.0F);
    }

    private static float inQuint(float var0) {
        var0 = Mth.clamp(var0, 0.0F, 1.0F);
        return var0 * var0 * var0 * var0 * var0;
    }

    private void drawStreak(Frame var1, VertexConsumer var2, EnderPearlBlink.Streak var3, float var4) {
        float var5 = Math.min(1.0F, var4 / var3.life);
        float var6 = risePosition(var3, var4);
        float var7 = risePosition(var3, var4 - var3.lag);
        float var8 = Ease.outCubic(var5 / 0.16F) * (1.0F - 0.78F * inQuint(var5));
        float var9 = var3.size * var3.scaleL * Math.max(1.0F, (var6 - var7) * var3.stretch * var8);
        float var10 = var3.size * var3.scaleW * 0.5F;
        float var11 = var3.alpha * (1.0F - var5 * var5 * var5 * var5 * var5) * nearCameraFade(var1, var3.x, var3.y + var6, var3.z);
        if (!(var11 <= 0.01F)) {
            int var12 = ARGB.srgbLerp(var5, 16777215, 16547836);
            float var13 = Quads.red(var12);
            float var14 = Quads.green(var12);
            float var15 = Quads.blue(var12);
            float var16 = (float)(var3.x - var1.camPos.x);
            float var17 = (float)(var3.y + var6 - var1.camPos.y);
            float var18 = (float)(var3.z - var1.camPos.z);
            float var19 = var17 - var9;
            this.side.set(1.0F, 0.0F, 0.0F).mul(var10);
            this.other.set(0.0F, 0.0F, 1.0F).mul(var10);

            for (Vector3f var23 : new Vector3f[]{this.side, this.other}) {
                for (int var24 = 0; var24 < 2; var24++) {
                    float var25 = var24 == 0 ? var23.x : -var23.x;
                    float var26 = var24 == 0 ? var23.z : -var23.z;
                    FxDraw.vertex(var2, var1.pose, var16 - var25, var19, var18 - var26, 0.0F, 1.0F, var13, var14, var15, var11, 15728880);
                    FxDraw.vertex(var2, var1.pose, var16 + var25, var19, var18 + var26, 1.0F, 1.0F, var13, var14, var15, var11, 15728880);
                    FxDraw.vertex(var2, var1.pose, var16 + var25, var17, var18 + var26, 1.0F, 0.0F, var13, var14, var15, var11, 15728880);
                    FxDraw.vertex(var2, var1.pose, var16 - var25, var17, var18 - var26, 0.0F, 0.0F, var13, var14, var15, var11, 15728880);
                }
            }
        }
    }

    private static final class Circle {
        double x;
        double y;
        double z;
        float rotation;
        int age;
    }

    private static final class Pearl {
        Vec3 last;
        Vec3 motion = Vec3.ZERO;
        Vec3 impact;
    }

    private static final class Sparkle {
        double cx;
        double y;
        double cz;
        float angle;
        float startRadius;
        float endRadius;
        float half;
        float rotation;
        float spin;
        float life;
        int frame;
        int color;
        int age;
    }

    private static final class Streak {
        double x;
        double y;
        double z;
        float height;
        float life;
        float exponent;
        float size;
        float scaleW;
        float scaleL;
        float stretch;
        float lag;
        float alpha;
        int age;
    }
}
