package com.vcraft.reborn.client.hud.feed;

import com.vcraft.reborn.client.hud.overlay.PickupEffectRenderer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

public final class PickupEvents {
    public static final Event<PickupEvents.LocalPickup> LOCAL_PLAYER_PICKUP = EventFactory.createArrayBacked(
        PickupEvents.LocalPickup.class, var0 -> (var1, var2, var3) -> {
            for (PickupEvents.LocalPickup var7 : var0) {
                var7.onPickup(var1, var2, var3);
            }
        }
    );
    private static boolean forwarding;

    private PickupEvents() {
    }

    public static void fire(ClientLevel var0, Entity var1, int var2) {
        if (var0 != null && var1 != null) {
            LOCAL_PLAYER_PICKUP.invoker().onPickup(var0, var1, var2);
        }
    }

    public static void forwardToPickupEffectRenderer() {
        if (!forwarding) {
            forwarding = true;
            LOCAL_PLAYER_PICKUP.register((var0, var1, var2) -> {
                LocalPlayer var3 = Minecraft.getInstance().player;
                if (var3 != null) {
                    PickupEffectRenderer.getInstance().onEntityPickup(var0, var1.getId(), var3.getId(), var2);
                }
            });
        }
    }

    @FunctionalInterface
    public interface LocalPickup {
        void onPickup(ClientLevel var1, Entity var2, int var3);
    }
}
