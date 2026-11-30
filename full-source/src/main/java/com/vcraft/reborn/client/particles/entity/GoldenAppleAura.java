package com.vcraft.reborn.client.particles.entity;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.hud.overlay.DamageVignetteRenderer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.Particles;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.performance.Config;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

@Environment(EnvType.CLIENT)
public final class GoldenAppleAura extends WorldEffect {
    private static final GoldenAppleAura INSTANCE = new GoldenAppleAura();
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/glowing.png");
    private static final float DT = 0.05F;
    private static final int GOLD = 16762688;
    private static final int PALE_GOLD = 16771980;
    private final Int2ObjectOpenHashMap<GoldenAppleAura.State> states = new Int2ObjectOpenHashMap<>();
    private final List<GoldenAppleAura.Mote> motes = new ArrayList<>();

    private GoldenAppleAura() {
    }

    public static GoldenAppleAura getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "golden_apple_aura";
    }

    @Override
    protected void clear() {
        this.motes.clear();
    }

    public void onEntityRemoved(int var1) {
        this.states.remove(var1);
    }

    public void onLevelChanged() {
        this.states.clear();
        this.motes.clear();
    }

    public void tickPlayer(AbstractClientPlayer var1) {
        if (Particles.clientLevel(var1.level()) != null && !Minecraft.getInstance().isPaused()) {
            MobEffectInstance var2 = var1.getEffect(MobEffects.ABSORPTION);
            float var3 = var1.getAbsorptionAmount();
            int var4 = var2 != null ? var2.getDuration() : -1;
            int var5 = var2 != null ? var2.getAmplifier() : -1;
            GoldenAppleAura.State var6 = this.states.get(var1.getId());
            if (var6 == null) {
                var6 = new GoldenAppleAura.State();
                var6.absorption = var3;
                var6.duration = var4;
                var6.amplifier = var5;
                this.states.put(var1.getId(), var6);
            } else {
                boolean var7 = var3 > var6.absorption + 0.1F || var2 != null && var6.duration >= 0 && (var4 > var6.duration + 1 || var5 > var6.amplifier);
                var6.absorption = var3;
                var6.duration = var4;
                var6.amplifier = var5;
                if (var7) {
                    if (var1 == Minecraft.getInstance().player) {
                        DamageVignetteRenderer.getInstance().triggerGoldenAppleAnimation();
                    }

                    if (this.enabled()) {
                        this.burst(var1);
                    }
                }
            }
        }
    }

    private void burst(AbstractClientPlayer var1) {
        int var2 = 36 + Fx.RANDOM.nextInt(19);
        Config.get();
        int var3 = Math.min(var2, Config.particleLimit(640, 160) - this.motes.size());
        float var4 = Math.max(0.6F, var1.getBbWidth() * 0.5F) + 0.25F;
        float var5 = Math.max(0.35F, var1.getBbHeight() * 0.75F);

        for (int var6 = 0; var6 < var3; var6++) {
            GoldenAppleAura.Mote var7 = new GoldenAppleAura.Mote();
            float var8 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
            float var9 = var4 * Fx.range(0.4F, 1.2F);
            float var10 = Fx.RANDOM.nextFloat() * var5;
            var7.x = var7.ox = var1.getX() + Mth.cos(var8) * var9;
            var7.y = var7.oy = var1.getY() + var10;
            var7.z = var7.oz = var1.getZ() + Mth.sin(var8) * var9;
            float var11 = var8 + Fx.signed(0.225F);
            var7.dirX = Mth.cos(var11);
            var7.dirZ = Mth.sin(var11);
            var7.lateralTarget = Fx.range(0.65F, 1.45F);
            var7.lateral = var7.lateralTarget * Fx.range(0.65F, 0.9F);
            float var12 = 1.0F - 0.25F * Mth.clamp((var7.lateralTarget - 0.65F) / 0.8F, 0.0F, 1.0F);
            var7.vy = Fx.range(2.5F, 4.1F) * var12;
            float var13 = Fx.range(0.8F, 1.5F);
            var7.life = Math.round(var13 * 20.0F);
            float var14 = var1.getEyeHeight() + 0.3F - var10;
            var7.targetVy = Math.max(0.1F, var14 / (0.8F * var13)) + 0.05F * var7.lateralTarget;
            var7.slowdown = Fx.range(1.1F, 1.6F) * 0.35F;
            var7.half = Fx.range(0.09F, 0.22F);
            var7.spin = Fx.range(-120.0F, 120.0F) * (float) (Math.PI / 180.0) * 0.05F;
            var7.rotation = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
            var7.color = ARGB.srgbLerp(Fx.RANDOM.nextFloat(), 16762688, 16771980) & 16777215;
            var7.alpha = Fx.range(0.75F, 1.0F);
            this.motes.add(var7);
        }
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        this.motes.removeIf(var0 -> {
            var0.ox = var0.x;
            var0.oy = var0.y;
            var0.oz = var0.z;
            var0.lateral = var0.lateral + (var0.lateralTarget - var0.lateral) * Math.min(1.0F, 0.25F);
            var0.lateral *= 0.996F;
            var0.vy = var0.vy + ((var0.targetVy - var0.vy) * Math.min(1.0F, 0.25F) - var0.slowdown * 0.05F);
            var0.vy = Math.max(0.08F, var0.vy);
            var0.x = var0.x + var0.dirX * var0.lateral * 0.05F;
            var0.y = var0.y + var0.vy * 0.05F;
            var0.z = var0.z + var0.dirZ * var0.lateral * 0.05F;
            var0.rotation = var0.rotation + var0.spin;
            return ++var0.age >= var0.life;
        });
    }

    @Override
    protected void render(Frame var1) {
        if (!this.motes.isEmpty()) {
            VertexConsumer var2 = var1.additive(TEXTURE);
            float var3 = var1.partialTick;

            for (GoldenAppleAura.Mote var5 : this.motes) {
                double var10 = Mth.lerp(var3, var5.ox, var5.x);
                double var6;
                double var8;
                if (var1.within(var10, var8 = Mth.lerp(var3, var5.oy, var5.y), var6 = Mth.lerp(var3, var5.oz, var5.z), 80.0)) {
                    float var12 = Math.min(1.0F, (var5.age + var3) / var5.life);
                    Quads.billboard(
                        var1,
                        var2,
                        var10,
                        var8,
                        var6,
                        var5.half * Mth.lerp(var12, 1.2F, 0.85F),
                        var5.rotation + var5.spin * var3,
                        var5.color,
                        var5.alpha * (1.0F - var12 * var12),
                        15728880
                    );
                }
            }
        }
    }

    private static final class Mote {
        double x;
        double y;
        double z;
        double ox;
        double oy;
        double oz;
        float dirX;
        float dirZ;
        float lateral;
        float lateralTarget;
        float vy;
        float targetVy;
        float slowdown;
        float half;
        float spin;
        float rotation;
        float alpha;
        int color;
        int age;
        int life;
    }

    private static final class State {
        float absorption;
        int duration = -1;
        int amplifier = -1;
    }
}
