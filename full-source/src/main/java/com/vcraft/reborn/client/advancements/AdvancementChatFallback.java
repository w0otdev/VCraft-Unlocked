package com.vcraft.reborn.client.advancements;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

@Environment(EnvType.CLIENT)
public final class AdvancementChatFallback {
    private static final int SERVER_MESSAGE_GRACE_TICKS = 5;
    private static final int RECENT_SERVER_MESSAGE_TICKS = 20;
    private static final List<AdvancementChatFallback.PendingAnnouncement> pendingAnnouncements = new ArrayList<>();
    private static final Map<String, Integer> recentServerMessages = new HashMap<>();

    private AdvancementChatFallback() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(AdvancementChatFallback::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((var0, var1) -> clear());
    }

    public static void queue(AdvancementHolder var0, DisplayInfo var1) {
        Minecraft var2 = Minecraft.getInstance();
        if (var2.player != null) {
            MutableComponent var3 = Component.translatable(
                "chat.type.advancement." + var1.type().getSerializedName(), var2.player.getDisplayName(), Advancement.name(var0)
            );
            String var4 = var3.getString();
            if (!recentServerMessages.containsKey(var4)) {
                pendingAnnouncements.removeIf(var1x -> var1x.messageText().equals(var4));
                pendingAnnouncements.add(new AdvancementChatFallback.PendingAnnouncement(var4, var3, 5));
            }
        }
    }

    public static void observeServerMessage(Component var0) {
        String var1 = var0.getString();
        recentServerMessages.put(var1, 20);
        pendingAnnouncements.removeIf(var1x -> var1x.messageText().equals(var1));
    }

    private static void tick(Minecraft var0) {
        if (var0.player != null && var0.level != null) {
            recentServerMessages.replaceAll((var0x, var1x) -> var1x - 1);
            recentServerMessages.entrySet().removeIf(var0x -> var0x.getValue() <= 0);
            Iterator var1 = pendingAnnouncements.iterator();

            while (var1.hasNext()) {
                AdvancementChatFallback.PendingAnnouncement var2 = (AdvancementChatFallback.PendingAnnouncement)var1.next();
                int var3 = var2.remainingTicks() - 1;
                if (var3 > 0) {
                    var2.setRemainingTicks(var3);
                } else {
                    var0.gui.hud.getChat().addClientSystemMessage(var2.message());
                    var1.remove();
                }
            }
        } else {
            clear();
        }
    }

    private static void clear() {
        pendingAnnouncements.clear();
        recentServerMessages.clear();
    }

    private static final class PendingAnnouncement {
        private final String messageText;
        private final Component message;
        private int remainingTicks;

        private PendingAnnouncement(String var1, Component var2, int var3) {
            this.messageText = var1;
            this.message = var2;
            this.remainingTicks = var3;
        }

        private String messageText() {
            return this.messageText;
        }

        private Component message() {
            return this.message;
        }

        private int remainingTicks() {
            return this.remainingTicks;
        }

        private void setRemainingTicks(int var1) {
            this.remainingTicks = var1;
        }
    }
}
