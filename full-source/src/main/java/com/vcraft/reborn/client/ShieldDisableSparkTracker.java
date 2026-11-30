package com.vcraft.reborn.client;

import com.vcraft.reborn.client.interact.InteractFx;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class ShieldDisableSparkTracker {
    private static final long ATTACK_ENTRY_TTL_MS = 1000L;
    private static final int PENDING_BREAK_DELAY_TICKS = 1;
    private static final Map<Integer, Integer> shieldUseTicks = new HashMap<>();
    private static final Map<Player, ShieldDisableSparkTracker.AttackEntry> attackedPlayerEntries = new HashMap<>();
    private static long currentTick;
    private static int localShieldCooldownTicks;
    private static ShieldDisableSparkTracker.PendingBreak pendingBreak;

    private ShieldDisableSparkTracker() {
    }

    public static void onPlayerTick(Player var0) {
        if (var0.level() instanceof ClientLevel && !var0.isRemoved()) {
            int var1 = var0.getId();
            if (isHoldingUsableShield(var0) && var0.isUsingItem()) {
                shieldUseTicks.merge(var1, 1, Integer::sum);
            } else {
                shieldUseTicks.remove(var1);
            }
        }
    }

    public static void onLocalPlayerTick(Minecraft var0) {
        ClientLevel var1 = var0.level;
        if (var1 == null) {
            clear();
        } else {
            currentTick = var1.getGameTime();
            updateLocalShieldCooldown(var0.player);
            processPendingBreak(var0);
            removeExpiredAttackEntries();
        }
    }

    public static void handleAttack(Player var0) {
        Minecraft var1 = Minecraft.getInstance();
        if (var0 != null && var1.player != null && isHoldingAxe(var1.player)) {
            attackedPlayerEntries.put(
                var0, new ShieldDisableSparkTracker.AttackEntry(var0.position(), System.currentTimeMillis(), shieldUseTicks.getOrDefault(var0.getId(), 0) >= 3)
            );
        }
    }

    public static void handleShieldBreakSound(double var0, double var2, double var4) {
        Minecraft var7 = Minecraft.getInstance();
        if (var7.level instanceof ClientLevel var6 && var7.player != null) {
            if (localShieldCooldownTicks > 2) {
                spawnFor(nearestPlayerToSound(var6, var7.player, var0, var2, var4));
            } else {
                Player var9 = findBestAttackedBlockingPlayer(var7.player, var0, var2, var4);
                if (var9 != null) {
                    attackedPlayerEntries.remove(var9);
                    pendingBreak = new ShieldDisableSparkTracker.PendingBreak(var9, currentTick);
                }
            }
        }
    }

    public static void spawnFor(Player var0) {
        Minecraft var1 = Minecraft.getInstance();
        if (var0 != null && var1.level instanceof ClientLevel) {
            InteractFx.shieldBroken(var0);
        }
    }

    public static void onEntityRemoved(int var0) {
        shieldUseTicks.remove(var0);
        attackedPlayerEntries.entrySet().removeIf(var1 -> var1.getKey().getId() == var0);
        if (pendingBreak != null && pendingBreak.target().getId() == var0) {
            pendingBreak = null;
        }
    }

    public static void onLevelChanged() {
        clear();
    }

    private static void updateLocalShieldCooldown(LocalPlayer var0) {
        if (var0 != null && var0.getCooldowns().isOnCooldown(Items.SHIELD.getDefaultInstance())) {
            localShieldCooldownTicks++;
        } else {
            localShieldCooldownTicks = 0;
        }
    }

    private static void processPendingBreak(Minecraft var0) {
        if (pendingBreak != null && currentTick - pendingBreak.createdTick() >= 1L) {
            if (var0.player == null || !var0.player.getCooldowns().isOnCooldown(Items.SHIELD.getDefaultInstance())) {
                spawnFor(pendingBreak.target());
            }

            pendingBreak = null;
        }
    }

    private static Player findBestAttackedBlockingPlayer(LocalPlayer var0, double var1, double var3, double var5) {
        long var7 = System.currentTimeMillis();
        Player var9 = null;
        double var10 = Double.POSITIVE_INFINITY;

        for (Entry var13 : attackedPlayerEntries.entrySet()) {
            Player var20 = (Player)var13.getKey();
            ShieldDisableSparkTracker.AttackEntry var21 = (ShieldDisableSparkTracker.AttackEntry)var13.getValue();
            double var18;
            if (var20 != null
                && var20 != var0
                && var7 - var21.time() <= 1000L
                && var21.wasBlocking()
                && !((var18 = Math.min(distanceSquared(var20.position(), var1, var3, var5), distanceSquared(var21.targetPos(), var1, var3, var5))) > 36.0)
                && !(var18 >= var10)) {
                var10 = var18;
                var9 = var20;
            }
        }

        if (var9 == null) {
            return null;
        } else {
            double var22 = distanceSquared(var0.position(), var1, var3, var5);
            if (var10 < var22) {
                spawnFor(var9);
                attackedPlayerEntries.remove(var9);
                return null;
            } else {
                return var9;
            }
        }
    }

    private static Player nearestPlayerToSound(ClientLevel var0, LocalPlayer var1, double var2, double var4, double var6) {
        Player var8 = null;
        double var9 = Double.POSITIVE_INFINITY;

        for (Player var12 : var0.players()) {
            double var13;
            if (var12 != var1 && (var13 = distanceSquared(var12.position(), var2, var4, var6)) < var9) {
                var9 = var13;
                var8 = var12;
            }
        }

        return var8;
    }

    private static void removeExpiredAttackEntries() {
        long var0 = System.currentTimeMillis();
        Iterator var2 = attackedPlayerEntries.entrySet().iterator();

        while (var2.hasNext()) {
            if (var0 - ((ShieldDisableSparkTracker.AttackEntry)((Entry)var2.next()).getValue()).time() > 1000L) {
                var2.remove();
            }
        }
    }

    private static boolean isHoldingUsableShield(Player var0) {
        return (var0.getMainHandItem().is(Items.SHIELD) || var0.getOffhandItem().is(Items.SHIELD)) && !isHoldingAnimationItemMainHand(var0);
    }

    private static boolean isHoldingAnimationItemMainHand(Player var0) {
        return var0.getMainHandItem().getUseDuration(var0) != 0 && !var0.getOffhandItem().is(Items.SHIELD);
    }

    private static boolean isHoldingAxe(Player var0) {
        return var0.getWeaponItem().is(ItemTags.AXES);
    }

    private static double distanceSquared(Vec3 var0, double var1, double var3, double var5) {
        double var7 = var0.x - var1;
        double var9 = var0.y - var3;
        double var11 = var0.z - var5;
        return var7 * var7 + var9 * var9 + var11 * var11;
    }

    private static void clear() {
        shieldUseTicks.clear();
        attackedPlayerEntries.clear();
        currentTick = 0L;
        localShieldCooldownTicks = 0;
        pendingBreak = null;
    }

    private record AttackEntry(Vec3 targetPos, long time, boolean wasBlocking) {
    }

    private record PendingBreak(Player target, long createdTick) {
    }
}
