package com.vcraft.reborn.client.tweak;

import com.mojang.blaze3d.platform.NativeImage;
import com.vcraft.reborn.client.resource.BundledResources;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ServerBackgroundManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("vcraft-reborn");
    private static final String NAMESPACE = "vcraft-reborn";
    private static final String FOLDER = "background";
    private static final String REMOTE_PREFIX = "assets/vcraft-reborn/background/";
    private static final Pattern IMAGE_NAME = Pattern.compile("[A-Za-z0-9._-]+\\.(png|jpe?g|webp)", 2);
    private static final Pattern LEADING_NUMBER = Pattern.compile("^(\\d+)\\.");
    private static final AtomicBoolean LOADING = new AtomicBoolean();
    private static final AtomicBoolean RELOAD_REQUESTED = new AtomicBoolean();
    private static volatile List<ServerBackgroundManager.BackgroundEntry> backgrounds = List.of();

    private ServerBackgroundManager() {
    }

    public static void initialize(Path var0) {
        refreshAsync();
    }

    public static void refreshAsync() {
        RELOAD_REQUESTED.set(true);
        if (LOADING.compareAndSet(false, true)) {
            Thread var0 = new Thread(ServerBackgroundManager::loadLoop, "Nexora-Background-Loader");
            var0.setDaemon(true);
            var0.start();
        }
    }

    public static void refreshAsync(String var0, String var1) {
        refreshAsync();
    }

    public static List<ServerBackgroundManager.BackgroundEntry> getBackgrounds() {
        return backgrounds;
    }

    public static Identifier getOrRegisterTexture(ServerBackgroundManager.BackgroundEntry var0) {
        synchronized (var0) {
            if (var0.texture == null && !var0.failed) {
                byte[] var3 = var0.bytes;

                try {
                    NativeImage var4 = NativeImage.read(var3);
                    Identifier var5 = Identifier.fromNamespaceAndPath(
                        "vcraft", "server_backgrounds/" + sanitize(var0.sourceName) + "_" + Long.toUnsignedString(var0.contentHash, 16)
                    );
                    Minecraft.getInstance().getTextureManager().register(var5, new DynamicTexture(() -> var5.toString(), var4));
                    var0.texture = var5;
                    var0.bytes = null;
                } catch (Exception var7) {
                    LOGGER.warn("Could not decode background {}", var0.sourceName, var7);
                    var0.failed = true;
                    var0.bytes = null;
                }

                return var0.texture;
            } else {
                return var0.texture;
            }
        }
    }

    private static void loadLoop() {
        try {
            while (RELOAD_REQUESTED.getAndSet(false)) {
                try {
                    backgrounds = List.copyOf(load());
                } catch (Exception var4) {
                    LOGGER.warn("Could not load title screen backgrounds", var4);
                }
            }
        } finally {
            LOADING.set(false);
            if (RELOAD_REQUESTED.get()) {
                refreshAsync();
            }
        }
    }

    private static List<ServerBackgroundManager.BackgroundEntry> load() {
        TreeMap var0 = new TreeMap();
        readFromResourceManager(var0);
        if (var0.isEmpty() && BundledResources.isReady()) {
            for (String var2 : BundledResources.listResourcePaths("assets/vcraft-reborn/background/")) {
                String var3 = var2.substring("assets/vcraft-reborn/background/".length());
                if (isBackgroundName(var3)) {
                    BundledResources.resourceBytes(var2).ifPresent(var2x -> lambda$load$0((Map)var0, var3, var2x));
                }
            }
        }

        ArrayList var5 = new ArrayList();

        for (Entry var7 : var0.entrySet()) {
            float var4 = aspectRatio((byte[])var7.getValue());
            if (var4 > 0.0F) {
                var5.add(new ServerBackgroundManager.BackgroundEntry((String)var7.getKey(), (byte[])var7.getValue(), var4));
            }
        }

        var5.sort(Comparator.comparing(ServerBackgroundManager.BackgroundEntry::sourceName, ServerBackgroundManager::compareNames));
        return var5;
    }

    private static void readFromResourceManager(Map<String, byte[]> var0) {
        Minecraft var2 = Minecraft.getInstance();
        ResourceManager var1 = var2 == null ? null : var2.getResourceManager();
        if (var1 != null) {
            TreeMap var4 = new TreeMap<>(var1.listResources("background", var0x -> var0x.getNamespace().equals("vcraft-reborn")));

            for (Entry var6 : var4.entrySet()) {
                String var7 = ((Identifier)var6.getKey()).getPath().substring("background".length() + 1);
                if (isBackgroundName(var7)) {
                    try {
                        InputStream var8 = ((Resource)var6.getValue()).open();

                        try {
                            var0.put(var7, var8.readAllBytes());
                        } finally {
                            if (var8 != null) {
                                var8.close();
                            }
                            continue;
                        }
                    } catch (Exception var13) {
                        LOGGER.warn("Could not read background {}", var6.getKey(), var13);
                    }
                }
            }
        }
    }

    static boolean isBackgroundName(String var0) {
        return var0.indexOf(47) < 0 && IMAGE_NAME.matcher(var0).matches() && !var0.equalsIgnoreCase("title.png");
    }

    private static float aspectRatio(byte[] var0) {
        try (NativeImage var1 = NativeImage.read(var0)) {
            return var1.getWidth() > 0 && var1.getHeight() > 0 ? (float)var1.getWidth() / var1.getHeight() : 0.0F;
        } catch (Exception var6) {
            return 0.0F;
        }
    }

    static int compareNames(String var0, String var1) {
        Optional var3 = leadingNumber(var0);
        Optional var4 = leadingNumber(var1);
        int var2;
        return (var3.isPresent() || var4.isPresent()) && (var2 = Long.compare(var3.orElse(Long.MAX_VALUE), var4.orElse(Long.MAX_VALUE))) != 0
            ? var2
            : String.CASE_INSENSITIVE_ORDER.compare(var0, var1);
    }

    private static Optional<Long> leadingNumber(String var0) {
        Matcher var1 = LEADING_NUMBER.matcher(var0);
        if (!var1.find()) {
            return Optional.empty();
        }

        try {
            return Optional.of(Long.parseLong(var1.group(1)));
        } catch (NumberFormatException var3) {
            return Optional.empty();
        }
    }

    private static String sanitize(String var0) {
        return var0.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9/._-]", "_").replace('.', '_');
    }

    private static long hash(byte[] var0) {
        long var1 = -3750763034362895579L;

        for (byte var6 : var0) {
            var1 ^= var6 & 0xFF;
            var1 *= 1099511628211L;
        }

        return var1;
    }

    private static void lambda$load$0(Map var0, String var1, byte[] var2) {
        var0.put(var1, var2);
    }

    public static final class BackgroundEntry {
        private final String sourceName;
        private final long contentHash;
        private final float aspectRatio;
        private byte[] bytes;
        private Identifier texture;
        private boolean failed;

        BackgroundEntry(String var1, byte[] var2, float var3) {
            this.sourceName = var1;
            this.bytes = var2;
            this.aspectRatio = var3;
            this.contentHash = ServerBackgroundManager.hash(var2);
        }

        public String sourceName() {
            return this.sourceName;
        }

        public float aspectRatio() {
            return this.aspectRatio;
        }

        public String key() {
            return this.sourceName + "#" + Long.toUnsignedString(this.contentHash, 16);
        }
    }
}
