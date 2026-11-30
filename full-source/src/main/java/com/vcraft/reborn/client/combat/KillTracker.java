package com.vcraft.reborn.client.combat;

import com.vcraft.reborn.client.render.BloodKillRenderer;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;

@Environment(EnvType.CLIENT)
public final class KillTracker {
    private static final long CREDIT_WINDOW_NANOS = 5000000000L;
    private static final int PRUNE_THRESHOLD = 256;
    private static final Int2LongOpenHashMap lastDamagedByPlayer = new Int2LongOpenHashMap();

    private KillTracker() {
    }

    public static void clear() {
        lastDamagedByPlayer.clear();
    }

    public static void onDamage(int var0, int var1, int var2) {
        LocalPlayer var3 = Minecraft.getInstance().player;
        if (var3 != null) {
            if (var0 != var3.getId() && var1 == var3.getId()) {
                long var4 = System.nanoTime();
                lastDamagedByPlayer.put(var0, var4);
                if (lastDamagedByPlayer.size() > 256) {
                    lastDamagedByPlayer.int2LongEntrySet().removeIf(var2x -> var4 - var2x.getLongValue() > 5000000000L);
                }
            }
        }
    }

    public static void onDeath(LivingEntity var0) {
        long var1 = lastDamagedByPlayer.remove(var0.getId());
        if (var1 != 0L && !(var0 instanceof ArmorStand)) {
            if (System.nanoTime() - var1 <= 5000000000L) {
                LocalPlayer var3 = Minecraft.getInstance().player;
                if (var3 != null) {
                    BloodKillRenderer.spawn(var0, var3.position());
                }
            }
        }
    }
}
