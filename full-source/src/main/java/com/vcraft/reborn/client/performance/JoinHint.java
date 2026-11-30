package com.vcraft.reborn.client.performance;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class JoinHint {
    private static final int RETRY_TICKS = 600;
    private static boolean registered;
    private static boolean pending;
    private static int budget;

    private JoinHint() {
    }

    public static void register() {
        if (!registered) {
            registered = true;
            ClientPlayConnectionEvents.JOIN.register((var0, var1, var2) -> schedule());
            ClientPlayConnectionEvents.DISCONNECT.register((var0, var1) -> clear());
            ClientTickEvents.END_CLIENT_TICK.register(JoinHint::tick);
        }
    }

    public static void markConfigOpened() {
        clear();
    }

    private static void schedule() {
        if (!Config.joinHintEnabled()) {
            clear();
        } else {
            pending = true;
            budget = 600;
        }
    }

    private static void clear() {
        pending = false;
        budget = 0;
    }

    private static void tick(Minecraft var0) {
        if (pending) {
            if (var0.player != null && var0.level != null) {
                clear();
                MutableComponent var1 = Component.literal("[Nexora] ")
                    .withStyle(ChatFormatting.GOLD)
                    .append(Component.literal("Press ").withStyle(ChatFormatting.YELLOW))
                    .append(Keybindings.openConfigKeyLabel().copy().withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD))
                    .append(Component.literal(" to open Nexora settings.").withStyle(ChatFormatting.YELLOW));
                var0.gui.hud.getChat().addClientSystemMessage(var1);
            } else {
                if (--budget <= 0) {
                    clear();
                }
            }
        }
    }
}
