package com.vcraft.reborn.client.particles.entity;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.FxClock;
import com.vcraft.reborn.client.particles.Particles;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.performance.Config;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class CreeperCharge extends WorldEffect {
    private static final CreeperCharge INSTANCE = new CreeperCharge();
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/glowing.png");
    private static final double MAX_DISTANCE = 128.0;
    private static final int MOTES_PER_TICK = 5;
    private static final int PUFF_MOTES = 16;
    private static final int STALE_TICKS = 40;
    private final Int2ObjectOpenHashMap<CreeperCharge.Tracker> trackers = new Int2ObjectOpenHashMap<>();
    private final List<CreeperCharge.Mote> motes = new ArrayList<>();

    private CreeperCharge() {
    }

    public static CreeperCharge getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "creeper_charge";
    }

    @Override
    protected void clear() {
        this.trackers.clear();
        this.motes.clear();
    }

    private int cap() {
        Config.get();
        return Config.particleLimit(640, 160);
    }

    public void onCreeperTick(Creeper var1) {
        if (this.enabled() && Particles.clientLevel(var1.level()) != null) {
            boolean var2 = var1.isAlive() && !var1.isRemoved() && var1.getSwellDir() > 0 && var1.getSwelling(1.0F) >= 0.1F;
            if (!var2) {
                this.trackers.remove(var1.getId());
            } else {
                int var4 = FxClock.ticks();
                CreeperCharge.Tracker var5 = this.trackers.get(var1.getId());
                if (var5 == null) {
                    var5 = new CreeperCharge.Tracker();
                    this.trackers.put(var1.getId(), var5);
                    var5.lastTick = var4 - 1;
                }

                var5.creeper = var1;
                var5.x = var1.getX();
                var5.y = var1.getY() + var1.getBbHeight() * 0.6;
                var5.z = var1.getZ();
                var5.powered = var1.isPowered();
                if (var5.lastTick != var4) {
                    var5.lastTick = var4;
                    Vec3 var6 = Minecraft.getInstance().gameRenderer.mainCamera().position();
                    if (!(var6.distanceToSqr(var5.x, var5.y, var5.z) > 16384.0)) {
                        int var7 = Math.min(5, this.cap() - this.motes.size());

                        for (int var8 = 0; var8 < var7; var8++) {
                            this.motes.add(chargeMote(var1, var5));
                        }
                    }
                }
            }
        }
    }

    private static CreeperCharge.Mote chargeMote(Creeper var0, CreeperCharge.Tracker var1) {
        CreeperCharge.Mote var2 = new CreeperCharge.Mote();
        var2.source = var0;
        float var3 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
        float var4 = Fx.range(0.6F, 2.0F);
        var2.x = var2.ox = var0.getX() + Mth.cos(var3) * var4;
        var2.y = var2.oy = var0.getY() + 0.1 + Fx.RANDOM.nextFloat() * 0.9 * var0.getBbHeight();
        var2.z = var2.oz = var0.getZ() + Mth.sin(var3) * var4;
        var2.tx = var1.x;
        var2.ty = var1.y;
        var2.tz = var1.z;
        double var5 = var2.tx - var2.x;
        double var7 = var2.ty - var2.y;
        double var9 = var2.tz - var2.z;
        double var11 = Math.max(1.0E-4, Math.sqrt(var5 * var5 + var7 * var7 + var9 * var9));
        float var13 = Fx.signed(0.15F);
        var2.vx = var5 / var11 * 0.24 - Mth.sin(var3) * var13;
        var2.vy = var7 / var11 * 0.24 + Fx.signed(0.0175F);
        var2.vz = var9 / var11 * 0.24 + Mth.cos(var3) * var13;
        var2.life = 18 + Fx.RANDOM.nextInt(10);
        var2.size = Fx.range(0.24F, 0.32F);
        var2.alpha = Fx.range(0.85F, 0.97F);
        var2.killDistance = Fx.range(0.18F, 0.25F);
        var2.color = color(var1.powered);
        return var2;
    }

    private void puff(CreeperCharge.Tracker var1) {
        int var2 = Math.min(16, this.cap() - this.motes.size());

        for (int var3 = 0; var3 < var2; var3++) {
            CreeperCharge.Mote var4 = new CreeperCharge.Mote();
            var4.puff = true;
            float var5 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
            float var6 = (float)Math.sqrt(Fx.RANDOM.nextFloat()) * 0.55F;
            var4.x = var4.ox = var1.x + Mth.cos(var5) * var6;
            var4.y = var4.oy = var1.y + Fx.signed(0.2F);
            var4.z = var4.oz = var1.z + Mth.sin(var5) * var6;
            var4.vx = Fx.signed(0.01F);
            var4.vy = Fx.range(0.01F, 0.03F);
            var4.vz = Fx.signed(0.01F);
            var4.life = 6;
            var4.size = Fx.range(0.33F, 0.41F);
            var4.shrinkPerTick = 0.97F;
            var4.alpha = 0.95F;
            var4.color = color(var1.powered);
            this.motes.add(var4);
        }
    }

    private static int color(boolean var0) {
        return var0
            ? ARGB.srgbLerp(Fx.RANDOM.nextFloat(), 6729983, 29934) & 16777215
            : Mth.hsvToRgb(Fx.range(0.28F, 0.36F), Fx.range(0.55F, 0.8F), 0.95F) & 16777215;
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        int var3 = FxClock.ticks();
        ObjectIterator var4 = this.trackers.values().iterator();

        while (var4.hasNext()) {
            CreeperCharge.Tracker var5 = (CreeperCharge.Tracker)var4.next();
            Creeper var6 = var5.creeper;
            if (!var6.isRemoved() && var6.isAlive()) {
                if (var3 - var5.lastTick > 40) {
                    var4.remove();
                }
            } else {
                this.puff(var5);
                var4.remove();
            }
        }

        this.motes.removeIf(var0 -> {
            var0.ox = var0.x;
            var0.oy = var0.y;
            var0.oz = var0.z;
            if (var0.puff) {
                var0.size = var0.size * var0.shrinkPerTick;
            } else {
                if (var0.source.isRemoved()) {
                    return true;
                }

                var0.vx = var0.vx + (var0.tx - var0.x) * 0.12;
                var0.vy = var0.vy + (var0.ty - var0.y) * 0.12;
                var0.vz = var0.vz + (var0.tz - var0.z) * 0.12;
                var0.vx *= 0.78;
                var0.vy *= 0.78;
                var0.vz *= 0.78;
            }

            var0.x = var0.x + var0.vx;
            var0.y = var0.y + var0.vy;
            var0.z = var0.z + var0.vz;
            if (++var0.age >= var0.life) {
                return true;
            } else if (!var0.puff) {
                double var1x = var0.tx - var0.x;
                double var3x = var0.ty - var0.y;
                double var5x = var0.tz - var0.z;
                return var1x * var1x + var3x * var3x + var5x * var5x < var0.killDistance * var0.killDistance;
            } else {
                return false;
            }
        });
    }

    @Override
    protected void render(Frame var1) {
        if (!this.motes.isEmpty()) {
            VertexConsumer var2 = var1.additive(TEXTURE);
            float var3 = var1.partialTick;

            for (CreeperCharge.Mote var5 : this.motes) {
                double var12 = Mth.lerp(var3, var5.ox, var5.x);
                double var8;
                double var10;
                if (var1.within(var12, var10 = Mth.lerp(var3, var5.oy, var5.y), var8 = Mth.lerp(var3, var5.oz, var5.z), 128.0)) {
                    float var14 = var5.age + var3;
                    float var15 = Math.min(1.0F, var14 / var5.life);
                    float var6;
                    float var7;
                    if (var5.puff) {
                        var7 = var5.alpha * Math.min(1.0F, var14 / 1.5F) * (1.0F - var15);
                        var6 = var5.size;
                        if (var7 <= 0.01F) {
                            continue;
                        }
                    } else {
                        var7 = var5.alpha * Math.min(1.0F, var15 / 0.2F);
                        var6 = var5.size * (1.0F - 0.15F * var15);
                        if (var7 <= 0.02F) {
                            continue;
                        }
                    }

                    Quads.billboard(var1, var2, var12, var10, var8, var6 * 0.5F, 0.0F, var5.color, var7, 15728880);
                }
            }
        }
    }

    private static final class Mote {
        Creeper source;
        double x;
        double y;
        double z;
        double ox;
        double oy;
        double oz;
        double tx;
        double ty;
        double tz;
        double vx;
        double vy;
        double vz;
        float size;
        float alpha;
        float killDistance;
        float shrinkPerTick;
        int color;
        int age;
        int life;
        boolean puff;
    }

    private static final class Tracker {
        Creeper creeper;
        double x;
        double y;
        double z;
        boolean powered;
        int lastTick;
    }
}
