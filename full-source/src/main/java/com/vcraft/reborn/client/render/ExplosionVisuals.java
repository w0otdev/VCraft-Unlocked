package com.vcraft.reborn.client.render;

import com.vcraft.reborn.client.cosmetic.Cosmetics;
import com.vcraft.reborn.client.cosmetic.ExplosionStyle;
import com.vcraft.reborn.client.performance.Config;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class ExplosionVisuals {
    private static final int BUBBLE_TICKS = 8;
    private static final List<ExplosionVisuals.BubbleBurst> bubbleBursts = new ArrayList<>();
    private static ClientLevel bubbleLevel;

    private ExplosionVisuals() {
    }

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(ExplosionVisuals::tickBubbles);
    }

    public static boolean replacesVanilla() {
        return Config.particleEffectEnabled("tnt_explosion_blast") && Cosmetics.explosionStyle() != ExplosionStyle.VANILLA;
    }

    public static boolean isWindBurst(ParticleOptions var0) {
        return var0 == ParticleTypes.GUST_EMITTER_SMALL || var0 == ParticleTypes.GUST_EMITTER_LARGE;
    }

    public static boolean keepCentreBurst(ParticleOptions var0) {
        return isWindBurst(var0) || !replacesVanilla();
    }

    public static boolean keepDebrisPuff(ParticleOptions var0) {
        return var0 != ParticleTypes.POOF && var0 != ParticleTypes.SMOKE || !replacesVanilla();
    }

    public static void onExplosion(Vec3 var0, float var1, ParticleOptions var2) {
        if (!isWindBurst(var2)) {
            TntExplosionBlastRenderer.spawnBlast(var0.x, var0.y, var0.z, var1);
            ClientLevel var3 = Minecraft.getInstance().level;
            if (var2 == ParticleTypes.EXPLOSION_EMITTER && var3 != null && var3.getFluidState(BlockPos.containing(var0)).is(FluidTags.WATER)) {
                if (var3 != bubbleLevel) {
                    bubbleBursts.clear();
                    bubbleLevel = var3;
                }

                bubbleBursts.add(new ExplosionVisuals.BubbleBurst(var0.x, var0.y, var0.z));
            }
        }
    }

    private static void tickBubbles(Minecraft var0) {
        if (!bubbleBursts.isEmpty()) {
            ClientLevel var1 = var0.level;
            if (var1 == null || var1 != bubbleLevel) {
                bubbleBursts.clear();
                bubbleLevel = null;
            } else if (!var0.isPaused()) {
                bubbleBursts.removeIf(
                    var1x -> {
                        if (var1 != null) {
                            ThreadLocalRandom var2 = ThreadLocalRandom.current();

                            for (int var3 = 0; var3 < 6; var3++) {
                                var1.addParticle(
                                    ParticleTypes.BUBBLE,
                                    var1x.x + (var2.nextDouble() - 0.5) * 1.0,
                                    var1x.y + var2.nextDouble() * 0.6,
                                    var1x.z + (var2.nextDouble() - 0.5) * 1.0,
                                    0.0,
                                    0.08,
                                    0.0
                                );
                            }
                        }

                        return ++var1x.ticks >= 8;
                    }
                );
            }
        }
    }

    private static final class BubbleBurst {
        final double x;
        final double y;
        final double z;
        int ticks;

        BubbleBurst(double var1, double var3, double var5) {
            this.x = var1;
            this.y = var3;
            this.z = var5;
        }
    }
}
