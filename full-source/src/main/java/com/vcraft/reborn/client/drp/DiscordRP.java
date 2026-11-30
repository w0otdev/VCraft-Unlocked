package com.vcraft.reborn.client.drp;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import net.arikia.dev.drpc.DiscordEventHandlers;
import net.arikia.dev.drpc.DiscordRPC;
import net.arikia.dev.drpc.DiscordEventHandlers.Builder;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.server.IntegratedServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DiscordRP {
    private static final Logger LOGGER = LoggerFactory.getLogger("vcraft-reborn");
    private static final String AVATAR_URL = "https://crafthead.net/avatar/";
    private static final long CALLBACK_INTERVAL_MS = 500L;
    private static final long MIN_RETRY_MS = 500L;
    private static final long MAX_RETRY_MS = 60000L;
    private static final Object LOCK = new Object();
    private static boolean registered;
    private static boolean running;
    private static boolean disabled;
    private static volatile boolean connected;
    private static long startEpochSeconds;
    private static String lastDetails;
    private static String lastState;
    private static String lastSmallKey;
    private static String lastSmallText;
    private static String avatarIdentity;
    private static String avatarKey = "";

    private DiscordRP() {
    }

    public static void registerEvents() {
        if (!registered) {
            registered = true;
            Config.init();
            start();
            ClientTickEvents.END_CLIENT_TICK.register(DiscordRP::tick);
            ClientLifecycleEvents.CLIENT_STOPPING.register(var0 -> stop());
            Runtime.getRuntime().addShutdownHook(new Thread(DiscordRP::stop, "Nexora Discord RPC Shutdown"));
        }
    }

    public static void start() {
        synchronized (LOCK) {
            if (!running && !disabled) {
                if (platformSupported() && Config.discordAppId != null && !Config.discordAppId.isBlank()) {
                    startEpochSeconds = System.currentTimeMillis() / 1000L;

                    try {
                        DiscordEventHandlers var2 = new Builder().setReadyEventHandler(var0 -> {
                            connected = true;
                            LOGGER.info("Discord Rich Presence connected for {}", var0.username);
                        }).setDisconnectedEventHandler((var0, var1) -> connected = false).setErroredEventHandler((var0, var1) -> connected = false).build();
                        DiscordRPC.discordInitialize(Config.discordAppId, var2, true);
                        running = true;
                        Thread var3 = new Thread(() -> callbackLoop(var2), "Discord RPC Callback");
                        var3.setDaemon(true);
                        var3.start();
                    } catch (Throwable var5) {
                        disable(var5);
                    }
                } else {
                    disabled = true;
                }
            }
        }
    }

    private static void callbackLoop(DiscordEventHandlers var0) {
        long var1 = 500L;
        long var3 = System.currentTimeMillis() + var1;

        while (true) {
            synchronized (LOCK) {
                if (!running) {
                    return;
                }

                try {
                    DiscordRPC.discordRunCallbacks();
                    long var7 = System.currentTimeMillis();
                    if (connected) {
                        var1 = 500L;
                        var3 = var7 + var1;
                    } else if (var7 >= var3) {
                        DiscordRPC.discordInitialize(Config.discordAppId, var0, true);
                        var1 = Math.min(60000L, var1 * 2L);
                        var3 = var7 + var1;
                    }
                } catch (Throwable var11) {
                    disable(var11);
                    return;
                }
            }

            try {
                Thread.sleep(500L);
            } catch (InterruptedException var10) {
                return;
            }
        }
    }

    public static void stop() {
        synchronized (LOCK) {
            if (running) {
                running = false;
                connected = false;

                try {
                    DiscordRPC.discordShutdown();
                } catch (Throwable var4) {
                    LOGGER.warn("Discord Rich Presence shutdown failed", var4);
                }
            }
        }
    }

    public static void update(String var0, String var1, String var2, String var3, long var4) {
        synchronized (LOCK) {
            if (running) {
                try {
                    net.arikia.dev.drpc.DiscordRichPresence.Builder var8 = new net.arikia.dev.drpc.DiscordRichPresence.Builder(var1)
                        .setDetails(var0)
                        .setBigImage("large", "Minecraft " + SharedConstants.getCurrentVersion().name())
                        .setStartTimestamps(var4 > 0L ? var4 : startEpochSeconds);
                    if (var2 != null && !var2.isEmpty()) {
                        var8.setSmallImage(var2, var3);
                    }

                    DiscordRPC.discordUpdatePresence(var8.build());
                } catch (Throwable var10) {
                    disable(var10);
                }
            }
        }
    }

    private static void tick(Minecraft var0) {
        if (running) {
            String var4 = SharedConstants.getCurrentVersion().name();
            String var2;
            String var3;
            if (var0.player != null && var0.level != null) {
                IntegratedServer var8 = var0.getSingleplayerServer();
                ServerData var6 = var0.getCurrentServer();
                if (var0.hasSingleplayerServer() && var8 != null && !var8.isPublished()) {
                    var3 = "Singleplayer";
                    var2 = "Minecraft " + var4;
                } else if (var6 != null) {
                    var3 = "Multiplayer " + var4;
                    var2 = "Playing on " + serverLabel(var6);
                } else {
                    var3 = "In Game";
                    var2 = "Minecraft " + var4;
                }
            } else {
                Screen var5 = var0.gui.screen();
                if (var5 instanceof TitleScreen) {
                    var3 = "Main Menu";
                    var2 = "Idle";
                } else if (var5 instanceof JoinMultiplayerScreen) {
                    var3 = "Server Selection";
                    var2 = "Browsing";
                } else if (var5 instanceof SelectWorldScreen) {
                    var3 = "World Selection";
                    var2 = "Browsing";
                } else if (!(var5 instanceof OptionsScreen) && !(var5 instanceof OptionsSubScreen)) {
                    var3 = "Main Menu";
                    var2 = "Idle";
                } else {
                    var3 = "Options";
                    var2 = "Configuring";
                }
            }

            String var9 = playerName(var0);
            String var10 = avatarKey(var0, var9);
            String var1 = var9.isBlank() ? "" : "IGN: " + var9;
            if (!Objects.equals(var3, lastDetails)
                || !Objects.equals(var2, lastState)
                || !Objects.equals(var10, lastSmallKey)
                || !Objects.equals(var1, lastSmallText)) {
                lastDetails = String.valueOf(var3);
                lastState = String.valueOf(var2);
                lastSmallKey = var10;
                lastSmallText = String.valueOf(var1);
                update(var3, var2, var10, var1, startEpochSeconds);
            }
        }
    }

    private static String serverLabel(ServerData var0) {
        if (var0.ip != null && !var0.ip.isBlank()) {
            return var0.ip;
        } else {
            return var0.name != null && !var0.name.isBlank() ? var0.name : "Unknown Server";
        }
    }

    private static String playerName(Minecraft var0) {
        if (var0.player != null) {
            return var0.player.getName().getString();
        }

        String var1 = var0.getUser().getName();
        return var1 == null ? "" : var1;
    }

    private static String avatarKey(Minecraft var0, String var1) {
        UUID var2 = var0.player != null ? var0.player.getUUID() : var0.getUser().getProfileId();
        String var3 = var2 + ":" + var1;
        if (!var3.equals(avatarIdentity)) {
            avatarIdentity = var3;
            avatarKey = var2 != null
                ? "https://crafthead.net/avatar/" + var2.toString().replace("-", "")
                : (!var1.isBlank() ? "https://crafthead.net/avatar/" + var1 : "");
        }

        return avatarKey;
    }

    private static boolean platformSupported() {
        String var0 = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String var1 = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        if (var0.contains("android")) {
            LOGGER.warn("Discord Rich Presence is not available on Android");
            return false;
        }

        if (!var0.contains("linux") || !var1.contains("arm") && !var1.contains("aarch")) {
            return true;
        }

        LOGGER.warn("Discord Rich Presence is not available on ARM Linux");
        return false;
    }

    private static void disable(Throwable var0) {
        LOGGER.warn("Discord Rich Presence disabled for this session", var0);
        disabled = true;
        running = false;
        connected = false;
    }
}
