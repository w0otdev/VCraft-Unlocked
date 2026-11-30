package com.vcraft.reborn.client.particles.combat;

import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.interact.FxField;
import com.vcraft.reborn.client.interact.Shape;
import com.vcraft.reborn.client.particles.Enchants;
import com.vcraft.reborn.client.particles.FxClock;
import com.vcraft.reborn.client.particles.Particles;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.particles.world.Wind;
import com.vcraft.reborn.client.performance.Config;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class LungeTrail extends WorldEffect {
    private static final LungeTrail INSTANCE = new LungeTrail();
    private static final int TRAIL_TICKS = 8;
    private static final int SKY_BLUE = -10107139;
    private static final int CACHE_TICKS = 3;
    private static final int LOCAL_WINDOW = 6;
    private static final double LOCAL_SPEED_JUMP = 0.25;
    private final Int2ObjectOpenHashMap<LungeTrail.Trail> trails = new Int2ObjectOpenHashMap<>();
    private final Int2ObjectOpenHashMap<LungeTrail.Remote> remotes = new Int2ObjectOpenHashMap<>();
    private int pendingLevel;
    private int pendingTicks;
    private double pendingBaseSpeed;

    private LungeTrail() {
    }

    public static LungeTrail getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "lunge_trail";
    }

    @Override
    protected void clear() {
        this.trails.clear();
        this.remotes.clear();
        this.pendingTicks = 0;
    }

    public void onLevelChanged() {
        this.clear();
    }

    public void onEntityRemoved(int var1) {
        this.trails.remove(var1);
        this.remotes.remove(var1);
    }

    public boolean hasActiveTrail(int var1) {
        return this.trails.containsKey(var1);
    }

    public void spawnLungeTrail(LivingEntity var1, int var2) {
        if (this.enabled() && var2 > 0 && Particles.clientLevel(var1.level()) != null) {
            LungeTrail.Trail var3 = new LungeTrail.Trail();
            var3.entity = var1;
            var3.level = var2;
            var3.ticksLeft = 8;
            var3.look = Vec3.directionFromRotation(var1.getXRot(), var1.getYRot());
            Vec3 var4 = var3.look.cross(new Vec3(0.0, 1.0, 0.0));
            var3.right = var4.lengthSqr() < 1.0E-6 ? new Vec3(1.0, 0.0, 0.0) : var4.normalize();
            var3.up = var3.right.cross(var3.look).normalize();
            this.trails.put(var1.getId(), var3);
            if (var1 == Minecraft.getInstance().player) {
                Config.get();
                if (Config.particleEffectEnabled("wind")) {
                    Wind.getInstance().spawnLungeScreenParticles();
                }
            }
        }
    }

    public void onLocalPiercingAttack(LocalPlayer var1) {
        int var2 = lungeLevel(var1.getMainHandItem());
        if (var2 > 0 && this.enabled()) {
            this.pendingLevel = var2;
            this.pendingTicks = 6;
            this.pendingBaseSpeed = horizontalSpeed(var1);
        }
    }

    public void onRemoteSwing(Player var1) {
        if (var1 != Minecraft.getInstance().player) {
            int var2 = heldLungeLevel(var1);
            if (var2 > 0) {
                this.spawnLungeTrail(var1, var2);
            } else {
                int var3 = this.cachedLungeLevel(var1.getId());
                if (var3 > 0) {
                    this.spawnLungeTrail(var1, var3);
                }
            }
        }
    }

    public void onPlayerTick(Player var1) {
        if (Particles.clientLevel(var1.level()) != null) {
            if (var1 == Minecraft.getInstance().player) {
                if (this.pendingTicks > 0) {
                    if (horizontalSpeed(var1) - this.pendingBaseSpeed >= 0.25) {
                        this.pendingTicks = 0;
                        this.spawnLungeTrail(var1, this.pendingLevel);
                    } else {
                        this.pendingTicks--;
                    }
                }
            } else {
                int var4 = FxClock.ticks();
                int var5 = heldLungeLevel(var1);
                LungeTrail.Remote var6 = this.remotes.get(var1.getId());
                if (var5 > 0) {
                    if (var6 == null) {
                        var6 = new LungeTrail.Remote();
                        this.remotes.put(var1.getId(), var6);
                    }

                    var6.level = var5;
                    var6.seenTick = var4;
                }

                if (var6 != null) {
                    double var7 = var1.getX() - var1.xo;
                    double var2;
                    double var9 = var7 * var7 + (var2 = var1.getZ() - var1.zo) * var2;
                    if (var9 > 0.09 && var6.lastSpeedSq < 0.010000000000000002 && var4 - var6.seenTick <= 3) {
                        this.spawnLungeTrail(var1, var6.level);
                    }

                    var6.lastSpeedSq = var9;
                    if (var4 - var6.seenTick > 60) {
                        this.remotes.remove(var1.getId());
                    }
                }
            }
        }
    }

    private int cachedLungeLevel(int var1) {
        LungeTrail.Remote var2 = this.remotes.get(var1);
        return var2 != null && FxClock.ticks() - var2.seenTick <= 3 ? var2.level : 0;
    }

    private static int heldLungeLevel(Player var0) {
        ItemStack var1 = var0.getMainHandItem();
        return var1.has(DataComponents.PIERCING_WEAPON) ? lungeLevel(var1) : 0;
    }

    private static int lungeLevel(ItemStack var0) {
        return Enchants.level(var0, Enchantments.LUNGE);
    }

    private static double horizontalSpeed(Player var0) {
        double var1 = var0.getX() - var0.xo;
        double var3 = var0.getZ() - var0.zo;
        return Math.sqrt(var1 * var1 + var3 * var3);
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        ObjectIterator var3 = this.trails.values().iterator();

        while (var3.hasNext()) {
            LungeTrail.Trail var4 = (LungeTrail.Trail)var3.next();
            LivingEntity var5 = var4.entity;
            if (!var5.isRemoved() && var5.level() == var2 && var4.ticksLeft-- > 0) {
                emit(var4);
            } else {
                var3.remove();
            }
        }
    }

    private static void emit(LungeTrail.Trail var0) {
        LivingEntity var1 = var0.entity;
        double var2 = var1.position().subtract(var1.xo, var1.yo, var1.zo).length();
        float var4 = Mth.clampedMap((float)var2, 0.08F, 1.1F, 0.75F, 2.35F);
        Vec3 var5 = var0.look;
        double var6 = var1.getX() - var5.x * 0.55;
        double var8 = var1.getY() + var1.getBbHeight() * 0.7 - var5.y * 0.55;
        double var10 = var1.getZ() - var5.z * 0.55;
        int var12 = 2 * Math.min(var0.level, 3);

        for (int var13 = 0; var13 < var12; var13++) {
            double var14 = Fx.range(0.8F, 2.2F);
            double var16 = Fx.signed(0.2F);
            double var18 = Fx.signed(0.375F);
            double var20 = var6 - var5.x * var14 + var0.right.x * var16 + var0.up.x * var18;
            double var22 = var8 - var5.y * var14 + var0.right.y * var16 + var0.up.y * var18;
            double var24 = var10 - var5.z * var14 + var0.right.z * var16 + var0.up.z * var18;
            float var26 = (float)(0.3 + var2 * 0.55) * Fx.range(0.85F, 1.15F) * var4;
            int var27 = ARGB.srgbLerp(Fx.RANDOM.nextFloat(), -1, -10107139);
            FxField.spawn(
                Shape.STREAK,
                var20,
                var22,
                var24,
                (float)(-var5.x) * var26,
                (float)(-var5.y) * var26,
                (float)(-var5.z) * var26,
                Fx.range(0.03F, 0.04F),
                var27,
                0.0F,
                0.32F,
                0.0F,
                0.0F,
                9 + Fx.RANDOM.nextInt(5),
                true,
                false
            );
        }
    }

    private static final class Remote {
        int level;
        int seenTick = Integer.MIN_VALUE;
        double lastSpeedSq;
    }

    private static final class Trail {
        LivingEntity entity;
        int level;
        int ticksLeft;
        Vec3 look;
        Vec3 right;
        Vec3 up;
    }
}
