package com.vcraft.reborn.client.hud.manager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HudConfig {
    public static final String FILE_NAME = "nexora-hud.json";
    public static final String BUNDLED_RESOURCE = "/assets/vcraft-reborn/config/vcraft-hud.json";
    private static final Logger LOGGER = LoggerFactory.getLogger("vcraft-reborn");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type STRING_LIST = (new TypeToken<List<String>>() {}).getType();
    private static final DateTimeFormatter BACKUP_STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    static final List<String> ROOT_KEYS = List.of(
        "hudEnabled", "scaleWithGuiScale", "editorSidebarOpen", "editorSidebarOnLeft", "editorExpandedWidgets", "widgets"
    );
    static final List<String> WIDGET_KEYS = List.of(
        "enabled",
        "posX",
        "posY",
        "scale",
        "serverLogoScale",
        "showBackground",
        "backgroundColor",
        "textColor",
        "coordinatesLayout",
        "keystrokesRainbow",
        "keystrokesRainbowSpeed",
        "keystrokesRainbowScale",
        "pickupStackDirection",
        "pickupSlideDirection",
        "pickupDrawSprite",
        "pickupDisplayItemName",
        "heldItemDisplayName",
        "heldItemDisplayEnchantments",
        "effectIconStyle",
        "effectIconDisplayName",
        "pickupDisplayAmount",
        "pickupInventoryCount",
        "pickupDisplaySingleCount",
        "armorDurabilityDisplay",
        "autoSprintText",
        "resourceCounterItems"
    );
    private static HudConfig instance;
    public boolean hudEnabled = true;
    public boolean scaleWithGuiScale = true;
    public boolean editorSidebarOpen = false;
    public boolean editorSidebarOnLeft = false;
    public Set<String> editorExpandedWidgets = new LinkedHashSet<>();
    public final Map<String, HudConfig.WidgetConfig> widgets = new LinkedHashMap<>();
    private final Map<String, JsonElement> extraRootKeys = new LinkedHashMap<>();
    private Path file;
    private String bundledText;
    private String lastWritten;
    private Path brokenBackup;

    private HudConfig() {
    }

    public static synchronized HudConfig get() {
        if (instance == null) {
            Path var0 = FabricLoader.getInstance().getConfigDir();
            instance = load(readBundledResource(), var0.resolve("nexora-hud.json"));
        }

        return instance;
    }

    public static HudConfig load(String var0, Path var1) {
        HudConfig var2 = fromBundled(var0);
        var2.file = var1;
        var2.bundledText = var0;
        if (var1 != null && Files.isRegularFile(var1)) {
            try {
                String var3 = Files.readString(var1, StandardCharsets.UTF_8);
                HudConfig var4 = fromBundled(var0);
                var4.apply(parseObject(var3));
                var2 = var4;
                var2.file = var1;
                var2.bundledText = var0;
            } catch (Exception var5) {
                LOGGER.warn("Failed to load Nexora HUD config at {}; using bundled defaults", var1, var5);
                var2.brokenBackup = moveAside(var1);
            }
        }

        var2.lastWritten = var2.toJson();
        return var2;
    }

    private static HudConfig fromBundled(String var0) {
        HudConfig var1 = new HudConfig();
        if (var0 != null) {
            try {
                var1.apply(parseObject(var0));
            } catch (Exception var3) {
                LOGGER.warn("Failed to load bundled Nexora HUD defaults", var3);
                var1 = new HudConfig();
            }
        }

        return var1;
    }

    static String readBundledResource() {
        try (InputStream var0 = HudConfig.class.getResourceAsStream("/assets/vcraft-reborn/config/vcraft-hud.json")) {
            if (var0 == null) {
                Object var8 = null;
                return null;
            } else {
                return new String(var0.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (IOException var7) {
            LOGGER.warn("Failed to load bundled Nexora HUD defaults", var7);
            return null;
        }
    }

    private static JsonObject parseObject(String var0) {
        String var1 = var0.startsWith("\ufeff") ? var0.substring(1) : var0;
        return JsonParser.parseString(var1).getAsJsonObject();
    }

    private static Path moveAside(Path var0) {
        String var1 = LocalDateTime.now().format(BACKUP_STAMP);
        Path var2 = var0.resolveSibling(var0.getFileName() + ".broken-" + var1);

        for (int var3 = 1; Files.exists(var2); var3++) {
            var2 = var0.resolveSibling(var0.getFileName() + ".broken-" + var1 + "-" + var3);
        }

        try {
            Files.move(var0, var2);
            LOGGER.warn("Kept the unreadable Nexora HUD config as {}", var2);
            return var2;
        } catch (IOException var5) {
            LOGGER.warn("Could not move the unreadable Nexora HUD config aside", var5);
            return null;
        }
    }

    private void apply(JsonObject var1) {
        if (var1.has("hudEnabled")) {
            this.hudEnabled = var1.get("hudEnabled").getAsBoolean();
        }

        if (var1.has("scaleWithGuiScale")) {
            this.scaleWithGuiScale = var1.get("scaleWithGuiScale").getAsBoolean();
        }

        if (var1.has("editorSidebarOpen")) {
            this.editorSidebarOpen = var1.get("editorSidebarOpen").getAsBoolean();
        }

        if (var1.has("editorSidebarOnLeft")) {
            this.editorSidebarOnLeft = var1.get("editorSidebarOnLeft").getAsBoolean();
        }

        if (var1.has("editorExpandedWidgets")) {
            List var2 = GSON.fromJson(var1.get("editorExpandedWidgets"), STRING_LIST);
            this.editorExpandedWidgets = new LinkedHashSet<>();
            if (var2 != null) {
                for (Object var4 : var2) {
                    if (var4 != null) {
                        this.editorExpandedWidgets.add(String.valueOf(var4));
                    }
                }
            }
        }

        if (var1.has("widgets")) {
            for (Entry var7 : var1.get("widgets").getAsJsonObject().entrySet()) {
                this.widgets.put((String)var7.getKey(), readWidget((JsonElement)var7.getValue()));
            }
        }

        for (Entry var8 : var1.entrySet()) {
            if (!ROOT_KEYS.contains(var8.getKey())) {
                this.extraRootKeys.put((String)var8.getKey(), var8.getValue() == null ? JsonNull.INSTANCE : ((JsonElement)var8.getValue()).deepCopy());
            }
        }
    }

    private static HudConfig.WidgetConfig readWidget(JsonElement var0) {
        if (var0 != null && !var0.isJsonNull()) {
            HudConfig.WidgetConfig var1 = GSON.fromJson(var0.toString(), HudConfig.WidgetConfig.class);
            if (var1 == null) {
                var1 = new HudConfig.WidgetConfig();
            }

            if (var0.isJsonObject()) {
                for (Entry var3 : var0.getAsJsonObject().entrySet()) {
                    if (!WIDGET_KEYS.contains(var3.getKey())) {
                        var1.extraKeys.put((String)var3.getKey(), ((JsonElement)var3.getValue()).deepCopy());
                    }
                }
            }

            var1.sanitize();
            return var1;
        } else {
            return new HudConfig.WidgetConfig();
        }
    }

    public synchronized HudConfig.WidgetConfig getWidget(String var1) {
        return this.widgets.computeIfAbsent(var1, var0 -> new HudConfig.WidgetConfig());
    }

    public synchronized boolean hasWidget(String var1) {
        return this.widgets.containsKey(var1);
    }

    public synchronized void resetWidgetToDefault(String var1) {
        HudConfig.WidgetConfig var2 = null;
        String var3 = this.bundledText;
        if (var3 != null) {
            try {
                JsonObject var5 = parseObject(var3);
                JsonObject var4;
                if (var5.has("widgets") && (var4 = var5.get("widgets").getAsJsonObject()).has(var1)) {
                    var2 = readWidget(var4.get(var1));
                }
            } catch (Exception var6) {
                LOGGER.warn("Failed to load bundled Nexora HUD defaults", var6);
            }
        }

        this.widgets.put(var1, var2 != null ? var2 : new HudConfig.WidgetConfig());
    }

    public Path path() {
        return this.file;
    }

    public Path brokenBackup() {
        return this.brokenBackup;
    }

    public synchronized void save() {
        if (this.file != null) {
            String var1 = this.toJson();
            if (!var1.equals(this.lastWritten)) {
                try {
                    Path var2 = this.file.toAbsolutePath().getParent();
                    if (var2 != null) {
                        Files.createDirectories(var2);
                    }

                    Path var3 = this.file.resolveSibling(this.file.getFileName() + ".tmp");
                    Files.writeString(var3, var1, StandardCharsets.UTF_8);

                    try {
                        Files.move(var3, this.file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                    } catch (AtomicMoveNotSupportedException var5) {
                        Files.move(var3, this.file, StandardCopyOption.REPLACE_EXISTING);
                    }

                    this.lastWritten = var1;
                } catch (IOException var6) {
                    LOGGER.warn("Failed to save Nexora HUD config to {}", this.file, var6);
                }
            }
        }
    }

    public synchronized String toJson() {
        JsonObject var1 = new JsonObject();
        var1.addProperty("hudEnabled", this.hudEnabled);
        var1.addProperty("scaleWithGuiScale", this.scaleWithGuiScale);
        var1.addProperty("editorSidebarOpen", false);
        var1.addProperty("editorSidebarOnLeft", this.editorSidebarOnLeft);
        var1.add("editorExpandedWidgets", GSON.toJsonTree(new ArrayList<>(this.editorExpandedWidgets), STRING_LIST));
        JsonObject var2 = new JsonObject();

        for (Entry var4 : this.widgets.entrySet()) {
            HudConfig.WidgetConfig var5 = (HudConfig.WidgetConfig)var4.getValue();
            if (var5 != null) {
                JsonObject var6 = GSON.toJsonTree(var5, HudConfig.WidgetConfig.class).getAsJsonObject();

                for (Entry var8 : var5.extraKeys.entrySet()) {
                    if (!var6.has((String)var8.getKey())) {
                        var6.add((String)var8.getKey(), ((JsonElement)var8.getValue()).deepCopy());
                    }
                }

                var2.add((String)var4.getKey(), var6);
            }
        }

        var1.add("widgets", var2);

        for (Entry var10 : this.extraRootKeys.entrySet()) {
            var1.add((String)var10.getKey(), var10.getValue() == null ? JsonNull.INSTANCE : ((JsonElement)var10.getValue()).deepCopy());
        }

        return GSON.toJson(var1);
    }

    public enum ArmorDurabilityDisplay {
        AMOUNT,
        PERCENT,
        NONE;
    }

    public enum CoordinatesLayout {
        HORIZONTAL,
        VERTICAL;
    }

    public enum EffectIconStyle {
        VCRAFT,
        VANILLA;
    }

    public enum PickupSlideDirection {
        LEFT,
        RIGHT,
        UP,
        DOWN;
    }

    public enum PickupStackDirection {
        DOWN,
        UP;
    }

    public static final class WidgetConfig {
        public static final String DEFAULT_AUTO_SPRINT_TEXT = "Sprint (Toggled)";
        public static final List<String> DEFAULT_RESOURCE_ITEMS = List.of(
            "minecraft:iron_ingot", "minecraft:gold_ingot", "minecraft:diamond", "minecraft:emerald"
        );
        public boolean enabled = true;
        public float posX = 0.5F;
        public float posY = 0.5F;
        public float scale = 1.0F;
        public float serverLogoScale = 1.0F;
        public boolean showBackground = true;
        public int backgroundColor = 1409286144;
        public int textColor = -1;
        public HudConfig.CoordinatesLayout coordinatesLayout = HudConfig.CoordinatesLayout.HORIZONTAL;
        public boolean keystrokesRainbow = false;
        public float keystrokesRainbowSpeed = 1.0F;
        public float keystrokesRainbowScale = 1.0F;
        public HudConfig.PickupStackDirection pickupStackDirection = HudConfig.PickupStackDirection.DOWN;
        public HudConfig.PickupSlideDirection pickupSlideDirection = HudConfig.PickupSlideDirection.RIGHT;
        public boolean pickupDrawSprite = true;
        public boolean pickupDisplayItemName = true;
        public boolean heldItemDisplayName = true;
        public boolean heldItemDisplayEnchantments = true;
        public HudConfig.EffectIconStyle effectIconStyle = HudConfig.EffectIconStyle.VCRAFT;
        public boolean effectIconDisplayName = false;
        public String pickupDisplayAmount = "TEXT";
        public boolean pickupInventoryCount = false;
        public boolean pickupDisplaySingleCount = true;
        public HudConfig.ArmorDurabilityDisplay armorDurabilityDisplay = HudConfig.ArmorDurabilityDisplay.AMOUNT;
        public String autoSprintText = "Sprint (Toggled)";
        public List<String> resourceCounterItems = new ArrayList<>(DEFAULT_RESOURCE_ITEMS);
        transient Map<String, JsonElement> extraKeys = new LinkedHashMap<>();

        public Map<String, JsonElement> extraKeys() {
            return Collections.unmodifiableMap(this.extraKeys);
        }

        void sanitize() {
            if (this.extraKeys == null) {
                this.extraKeys = new LinkedHashMap<>();
            }

            if (!Float.isFinite(this.posX)) {
                this.posX = 0.5F;
            }

            if (!Float.isFinite(this.posY)) {
                this.posY = 0.5F;
            }

            this.scale = positiveOr(this.scale);
            this.serverLogoScale = positiveOr(this.serverLogoScale);
            this.keystrokesRainbowSpeed = positiveOr(this.keystrokesRainbowSpeed);
            this.keystrokesRainbowScale = positiveOr(this.keystrokesRainbowScale);
        }

        private static float positiveOr(float var0) {
            return Float.isFinite(var0) && var0 > 0.0F ? var0 : 1.0F;
        }

        public HudConfig.CoordinatesLayout coordinatesLayout() {
            return this.coordinatesLayout == null ? HudConfig.CoordinatesLayout.HORIZONTAL : this.coordinatesLayout;
        }

        public HudConfig.EffectIconStyle effectIconStyle() {
            return this.effectIconStyle == null ? HudConfig.EffectIconStyle.VCRAFT : this.effectIconStyle;
        }

        public HudConfig.ArmorDurabilityDisplay armorDurabilityDisplay() {
            return this.armorDurabilityDisplay == null ? HudConfig.ArmorDurabilityDisplay.AMOUNT : this.armorDurabilityDisplay;
        }

        public String autoSprintLabel() {
            return this.autoSprintText != null && !this.autoSprintText.isBlank() ? this.autoSprintText : "Sprint (Toggled)";
        }
    }
}
