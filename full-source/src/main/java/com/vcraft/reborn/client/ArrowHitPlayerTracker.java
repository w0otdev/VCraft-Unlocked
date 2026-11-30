package com.vcraft.reborn.client;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class ArrowHitPlayerTracker {
    private static final int SNAPSHOT_TTL_TICKS = 5;
    private static final long DEDUP_WINDOW_MS = 200L;
    private static final Map<String, BiConsumer<Player, ArrowHitPlayerTracker.ArrowHitContext>> callbacks = new ConcurrentHashMap<>();
    private static final Map<Integer, ArrowHitPlayerTracker.ArrowSnapshot> snapshots = new HashMap<>();
    private static final Map<Integer, Long> recentFires = new HashMap<>();
    private static ClientLevel trackedLevel;

    private ArrowHitPlayerTracker() {
    }

    public static void addCallback(String var0, BiConsumer<Player, ArrowHitPlayerTracker.ArrowHitContext> var1) {
        callbacks.put(var0, var1);
    }

    public static void removeCallback(String var0) {
        callbacks.remove(var0);
    }

    public static void onArrowTick(AbstractArrow var0) {
        Level var1;
        if (!var0.isRemoved() && !callbacks.isEmpty() && (var1 = var0.level()) instanceof ClientLevel) {
            ClientLevel var2 = (ClientLevel)var1;
            ensureLevel(var2);
            pruneSnapshots(var2.getGameTime());
            Vec3 var3 = var0.getDeltaMovement();
            if (var3.lengthSqr() > 0.01) {
                snapshots.put(var0.getId(), new ArrowHitPlayerTracker.ArrowSnapshot(var0.position(), var3, var2.getGameTime(), var0.getId()));
            }
        }
    }

    public static void onEntityRemoved(int var0) {
        recentFires.remove(var0);
    }

    public static void onClientTick(Minecraft var0) {
        if (!(var0.level instanceof ClientLevel var2)) {
            onLevelChanged();
        } else {
            ensureLevel(var2);
            pruneSnapshots(var2.getGameTime());
        }
    }

    public static void onLevelChanged() {
        trackedLevel = null;
        snapshots.clear();
        recentFires.clear();
    }

    public static void handleArrowDamage(int var0, int var1) {
        Minecraft var5 = Minecraft.getInstance();
        if (var5.level instanceof ClientLevel var3 && !callbacks.isEmpty()) {
            ensureLevel(var3);
            pruneSnapshots(var3.getGameTime());
            Entity var6 = var3.getEntity(var0);
            Player var2;
            if (var6 instanceof Player && (var2 = (Player)var6) != var5.player) {
                if (var3.getEntity(var1) instanceof AbstractArrow var9) {
                    fireCallbacks(var2, var9.position(), var9.getDeltaMovement(), var9);
                } else {
                    ArrowHitPlayerTracker.ArrowSnapshot var8 = snapshots.remove(var1);
                    if (var8 != null) {
                        fireCallbacks(var2, var8.position, var8.velocity, null);
                    }
                }
            }
        }
    }

    private static void fireCallbacks(Player var0, Vec3 var1, Vec3 var2, AbstractArrow var3) {
        if (!isDeduplicated(var0.getId())) {
            long var4 = System.currentTimeMillis();
            recentFires.entrySet().removeIf(var2x -> var4 - var2x.getValue() > 600L);
            recentFires.put(var0.getId(), var4);
            Vec3 var6 = var2;
            if (var6.lengthSqr() < 1.0E-6) {
                var6 = var1.subtract(var0.position());
            }

            if (var6.lengthSqr() < 1.0E-6) {
                var6 = new Vec3(0.0, -1.0, 0.0);
            }

            ArrowHitPlayerTracker.ArrowHitContext var7 = new ArrowHitPlayerTracker.ArrowHitContext(var3, var0, var1, var6.normalize());

            for (BiConsumer var9 : callbacks.values()) {
                var9.accept(var0, var7);
            }
        }
    }

    private static boolean isDeduplicated(int var0) {
        Long var1 = recentFires.get(var0);
        long var2 = System.currentTimeMillis();
        if (var1 != null && var2 - var1 < 200L) {
            return true;
        }

        recentFires.remove(var0);
        return false;
    }

    private static void ensureLevel(ClientLevel var0) {
        if (var0 != trackedLevel) {
            trackedLevel = var0;
            snapshots.clear();
            recentFires.clear();
        }
    }

    private static void pruneSnapshots(long var0) {
        snapshots.entrySet().removeIf(var2 -> var0 - var2.getValue().tick > 5L);
    }

    public record ArrowHitContext(AbstractArrow arrow, Player target, Vec3 hitPosition, Vec3 incomingDirection) {
    }

    private record ArrowSnapshot(Vec3 position, Vec3 velocity, long tick, int entityId) {
    }
}
