package com.vcraft.reborn.client.particles.entity;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.FxClock;
import com.vcraft.reborn.client.particles.Particles;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.rendering.BurningEntityTint;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

@Environment(EnvType.CLIENT)
public final class BurningFireDust extends WorldEffect {
    private static final BurningFireDust INSTANCE = new BurningFireDust();
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/dust.png");
    private static final float EMIT_INTERVAL = 3.6F;
    private static final float LIFE = 25.714285F;
    private static final float FRAMES_PER_TICK = 0.35F;
    private static final int HOT = 8923904;
    private static final int WARM = 8018477;
    private static final int ASH = 5592405;
    private final ArrayDeque<BurningFireDust.Puff> puffs = new ArrayDeque<>();
    private final Map<LivingEntity, Float> lastEmit = new WeakHashMap<>();

    private BurningFireDust() {
    }

    public static BurningFireDust getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "burning_fire_dust";
    }

    @Override
    protected void clear() {
        this.puffs.clear();
        this.lastEmit.clear();
    }

    public void onFireLayerRendered(LivingEntity var1, boolean var2) {
        if (var2 && this.enabled() && BurningEntityTint.shouldApplyTo(var1)) {
            Minecraft var3 = Minecraft.getInstance();
            if (!var3.isPaused() && Particles.clientLevel(var1.level()) != null) {
                if (var1 != var3.gameRenderer.mainCamera().entity() || var3.gameRenderer.mainCamera().isDetached()) {
                    float var4 = FxClock.now();
                    Float var5 = this.lastEmit.get(var1);
                    if (var5 == null || !(var4 - var5 < 3.6F) || !(var4 >= var5)) {
                        this.lastEmit.put(var1, var4);
                        this.emit(var1, var4);
                    }
                }
            }
        }
    }

    private void emit(LivingEntity var1, float var2) {
        AABB var3 = var1.getBoundingBox();
        float var4 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
        float var5 = (float)Math.sqrt(Fx.RANDOM.nextFloat()) * var1.getBbWidth() * 0.48F;
        BurningFireDust.Puff var6 = new BurningFireDust.Puff();
        var6.x = var1.getX() + Mth.cos(var4) * var5;
        var6.y = var3.minY + Fx.RANDOM.nextFloat() * (var3.maxY - var3.minY);
        var6.z = var1.getZ() + Mth.sin(var4) * var5;
        var6.rise = Fx.range(1.0F, 1.5F);
        var6.driftX = Fx.signed(0.5F);
        var6.driftZ = Fx.signed(0.5F);
        var6.half = Fx.range(0.18F, 0.315F);
        var6.born = var2;
        Config.get();
        int var7 = Config.particleLimit(384, 96);

        while (this.puffs.size() >= var7) {
            this.puffs.pollFirst();
        }

        this.puffs.addLast(var6);
    }

    @Override
    protected void render(Frame var1) {
        this.puffs.removeIf(var1x -> var1.time - var1x.born >= 25.714285F || var1.time < var1x.born);
        if (!this.puffs.isEmpty()) {
            VertexConsumer var2 = var1.translucent(TEXTURE);

            for (BurningFireDust.Puff var4 : this.puffs) {
                float var5 = var1.time - var4.born;
                float var6 = var5 / 25.714285F;
                double var7 = var4.x + var4.driftX * var6;
                double var9 = var4.y + var4.rise * var6;
                double var11 = var4.z + var4.driftZ * var6;
                if (var1.within(var7, var9, var11, 64.0)) {
                    int var13 = var6 < 0.5F ? ARGB.srgbLerp(var6 / 0.5F, 8923904, 8018477) : ARGB.srgbLerp((var6 - 0.5F) / 0.5F, 8018477, 5592405);
                    float var14 = var6 < 0.8F ? 1.0F : 1.0F - (var6 - 0.8F) / 0.2F;
                    int var15 = Math.min(8, (int)(var5 * 0.35F));
                    Quads.billboard(var1, var2, var7, var9, var11, var4.half, 0.0F, var13, var14, var15 / 9.0F, 0.5F, (var15 + 1) / 9.0F, 0.75F, 15728880);
                }
            }
        }
    }

    private static final class Puff {
        double x;
        double y;
        double z;
        float rise;
        float driftX;
        float driftZ;
        float half;
        float born;
    }
}
