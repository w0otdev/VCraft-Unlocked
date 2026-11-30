package com.vcraft.reborn.client.drp;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Config {
    public static final String DEFAULT_DISCORD_APP_ID = "";
    private static final String KEY_DISCORD_APP_ID = "discordAppId";
    private static final String FILE_NAME = "nexora.properties";
    private static final Logger LOGGER = LoggerFactory.getLogger("vcraft-reborn");
    public static String discordAppId = "";

    private Config() {
    }

    public static void init() {
        init(FabricLoader.getInstance().getConfigDir().resolve("nexora.properties"));
    }

    public static void init(Path var0) {
        Properties var2 = new Properties();
        if (Files.isRegularFile(var0)) {
            try (BufferedReader var3 = Files.newBufferedReader(var0, StandardCharsets.UTF_8)) {
                var2.load(var3);
            } catch (IOException | IllegalArgumentException var8) {
                LOGGER.warn("Could not read {}", var0, var8);
            }
        }

        String var1;
        discordAppId = (var1 = var2.getProperty("discordAppId", "").trim()).isEmpty() ? "" : var1;
        var2.setProperty("discordAppId", discordAppId);
        save(var0, var2);
    }

    private static void save(Path var0, Properties var1) {
        try {
            Path var2 = var0.toAbsolutePath().getParent();
            Files.createDirectories(var2);
            Path var3 = Files.createTempFile(var2, "nexora.properties", ".tmp");

            try {
                try (BufferedWriter var4 = Files.newBufferedWriter(var3, StandardCharsets.UTF_8)) {
                    var1.store(var4, "Nexora configuration");
                }

                try {
                    Files.move(var3, var0, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException var14) {
                    Files.move(var3, var0, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(var3);
            }
        } catch (IOException var17) {
            LOGGER.warn("Could not write {}", var0, var17);
        }
    }
}
