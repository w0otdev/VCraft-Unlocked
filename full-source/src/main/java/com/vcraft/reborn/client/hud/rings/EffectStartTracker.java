package com.vcraft.reborn.client.hud.rings;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public final class EffectStartTracker {
    private static final Map<Holder<MobEffect>, EffectStartTracker.Start> STARTS = new HashMap<>();
    private static boolean registered;

    private EffectStartTracker() {
    }

    public static void init() {
        if (!registered) {
            registered = true;
            ClientPlayConnectionEvents.DISCONNECT.register((var0, var1) -> clear());
            ClientPlayConnectionEvents.JOIN.register((var0, var1, var2) -> clear());
            ClientTickEvents.END_CLIENT_TICK.register(var0 -> {
                if (var0.player != null && var0.player.isDeadOrDying()) {
                    clear();
                }
            });
        }
    }

    public static void onEffectUpdated(Holder<MobEffect> var0, int var1, int var2) {
        if (var0 != null) {
            EffectStartTracker.Start var3 = STARTS.get(var0);
            int var4 = var2;
            if (var3 != null && var3.amplifier() == var1 && var2 >= 0) {
                var4 = Math.max(var3.ticks(), var2);
            }

            STARTS.put(var0, new EffectStartTracker.Start(var4, var1));
        }
    }

    public static void onEffectRemoved(Holder<MobEffect> var0) {
        if (var0 != null) {
            STARTS.remove(var0);
        }
    }

    public static void clear() {
        STARTS.clear();
    }

    public static int startOf(MobEffectInstance var0) {
        if (var0 == null) {
            return 0;
        }

        EffectStartTracker.Start var1 = STARTS.get(var0.getEffect());
        return var1 != null && var1.amplifier() == var0.getAmplifier() ? Math.max(var1.ticks(), var0.getDuration()) : 0;
    }

    private record Start(int ticks, int amplifier) {
    }
}
