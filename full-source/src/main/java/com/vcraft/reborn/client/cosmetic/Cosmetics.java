package com.vcraft.reborn.client.cosmetic;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class Cosmetics {
    private static final Logger LOGGER = LoggerFactory.getLogger("vcraft-reborn");
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nexora-cosmetics.json");
    private static ExplosionStyle explosionStyle = ExplosionStyle.CLASSIC;
    private static BlockHighlight blockHighlight = BlockHighlight.AQUA;

    private Cosmetics() {
    }

    public static void initialize() {
        load();
        ClientCommandRegistrationCallback.EVENT
            .register((var0, var1) -> var0.register(ClientCommands.literal("nexora").then(ClientCommands.literal("cosmetic").executes(var0x -> {
                var0x.getSource().sendFeedback(Component.literal("[Nexora] explosion = " + explosionStyle.id() + "  (options: " + styleIds() + ")"));
                return 1;
            }).then(ClientCommands.literal("explosion").then(ClientCommands.argument("style", StringArgumentType.greedyString()).suggests((var0x, var1x) -> {
                for (ExplosionStyle var5 : ExplosionStyle.values()) {
                    var1x.suggest(var5.id());
                }

                return var1x.buildFuture();
            }).executes(var0x -> {
                String var1x = StringArgumentType.getString(var0x, "style").replaceAll("[^A-Za-z]", "");
                ExplosionStyle var2 = ExplosionStyle.byId(var1x);
                if (var2 == null) {
                    var0x.getSource().sendError(Component.literal("[Nexora] Unknown explosion style '" + var1x + "'. Options: " + styleIds()));
                    return 0;
                } else {
                    setExplosionStyle(var2);
                    var0x.getSource().sendFeedback(Component.literal("[Nexora] Explosion style set to " + var2.id()));
                    return 1;
                }
            }))))));
    }

    public static ExplosionStyle explosionStyle() {
        return explosionStyle;
    }

    public static void setExplosionStyle(ExplosionStyle var0) {
        explosionStyle = var0;
        save();
    }

    public static void cycleExplosionStyle() {
        ExplosionStyle[] var0 = ExplosionStyle.values();
        setExplosionStyle(var0[(explosionStyle.ordinal() + 1) % var0.length]);
    }

    public static String explosionStyleName() {
        String var0 = explosionStyle.id();
        return Character.toUpperCase(var0.charAt(0)) + var0.substring(1);
    }

    public static BlockHighlight blockHighlight() {
        return blockHighlight;
    }

    public static void cycleBlockHighlight() {
        BlockHighlight[] var0 = BlockHighlight.values();
        blockHighlight = var0[(blockHighlight.ordinal() + 1) % var0.length];
        save();
    }

    private static String styleIds() {
        return Arrays.stream(ExplosionStyle.values()).map(ExplosionStyle::id).collect(Collectors.joining(", "));
    }

    private static void load() {
        if (Files.exists(FILE)) {
            try {
                JsonObject var1 = JsonParser.parseString(Files.readString(FILE, StandardCharsets.UTF_8)).getAsJsonObject();
                ExplosionStyle var0;
                if (var1.has("explosion") && (var0 = ExplosionStyle.byId(var1.get("explosion").getAsString())) != null) {
                    explosionStyle = var0;
                }

                BlockHighlight var3;
                if (var1.has("blockHighlight") && (var3 = BlockHighlight.byId(var1.get("blockHighlight").getAsString())) != null) {
                    blockHighlight = var3;
                }
            } catch (Exception var2) {
                LOGGER.warn("Could not read {}, using default cosmetics", FILE, var2);
            }
        }
    }

    private static void save() {
        JsonObject var0 = new JsonObject();
        var0.addProperty("explosion", explosionStyle.id());
        var0.addProperty("blockHighlight", blockHighlight().id());

        try {
            Path var1 = Files.createTempFile(FILE.toAbsolutePath().getParent(), "nexora-cosmetics", ".tmp");

            try {
                Files.writeString(var1, var0.toString(), StandardCharsets.UTF_8);

                try {
                    Files.move(var1, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException var7) {
                    Files.move(var1, FILE, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(var1);
            }
        } catch (IOException var9) {
            LOGGER.warn("Could not save {}", FILE, var9);
        }
    }
}
