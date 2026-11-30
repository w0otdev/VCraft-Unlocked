package com.vcraft.reborn.client.performance;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.vcraft.reborn.VCraftReborn;
import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    public static final String FILE_NAME = "nexora-performance.json";
    public static final float MIN_PARTICLE_MULTIPLIER = 0.05F;
    public static final float MAX_PARTICLE_MULTIPLIER = 1.0F;
    static final List<String> LOW_PRESET_EFFECTS_V1 = List.of(
        "golden_apple_aura",
        "egg_splat",
        "parry_sweep",
        "player_landing_dust",
        "splash_potion_splat",
        "end_portal_frame_eye",
        "crit_spark",
        "animal_heart",
        "armor_protection_sparkle",
        "tnt_explosion_blast",
        "projectile_streak",
        "bubble_pop",
        "insight_card",
        "effect_ring_round",
        "caret_glide",
        "living_carried_motion",
        "living_wiggle",
        "fireflies",
        "lava_splash",
        "ender_pearl_blink",
        "player_jump_dust",
        "potion_drink_ring",
        "end_portal_activation_ray",
        "ender_chest_glow",
        "egg_snowball_impact",
        "channeling_trident",
        "item_drop_glow",
        "gui_enchanted_item_particles",
        "arrow_trail",
        "player_movement_dust",
        "jump_boost",
        "enchanting_table_glyph",
        "snowball_splat",
        "creeper_charge",
        "lunge_trail",
        "wind"
    );
    static final List<String> LOW_PRESET_EFFECTS_ADDED_V2 = List.of(
        "kill_blood",
        "block_debris",
        "plant_rustle",
        "falling_block_dust",
        "item_sparks",
        "fire_embers",
        "bucket_splash",
        "ambient_fluid",
        "item_use_debris",
        "mace_slam",
        "death_puff",
        "mob_ambience",
        "block_ambience",
        "dragon_breath",
        "water_splash",
        "water_circle_vector",
        "rain_water_circle",
        "projectile_splats",
        "burning_fire_dust",
        "respawn_anchor_charge",
        "wind_charge_gust",
        "slime_blobs",
        "charged_creeper_sparks",
        "soul_particles",
        "mob_hit_particles",
        "biome_rain_color",
        "biome_bubble_color"
    );
    static final List<String> LOW_PRESET_EFFECTS_ADDED_V3 = List.of("eating_crumbs", "food_effect_bursts");
    static final List<String> LOW_PRESET_DEFAULT_EFFECTS = Stream.of(LOW_PRESET_EFFECTS_V1, LOW_PRESET_EFFECTS_ADDED_V2, LOW_PRESET_EFFECTS_ADDED_V3)
        .flatMap(Collection::stream)
        .toList();
    static final int PRESET_VERSION = 3;
    private static final List<String> LOW_MODE_FALLBACK_KEYS = List.of(
        "disableCustomMenuBackground",
        "disableBlockPlacementAnimation",
        "disableItemPhysics",
        "disableProjectilePhysics",
        "disableContainerOpenAnimation",
        "disableRecipeBookAnimation",
        "disableHotbarSelectorAnimation",
        "disableHotbarTooltipAnimation",
        "disableBurningEntityColorAnimation",
        "disableHitColorAnimation"
    );
    private static final Set<String> RETIRED_KEYS = Set.of("lowPresetDisableHotbarSlotAnimation");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final DateTimeFormatter BACKUP_STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    private static volatile Config instance;
    public boolean lowMode = false;
    public boolean disableParticleInteractions = false;
    public boolean disableWorldScans = false;
    public boolean disableCustomCursor = false;
    public boolean disableCustomMenuBackground = false;
    public boolean disableHotbarText = false;
    public boolean disableHeldItemInfo = false;
    public float heldItemInfoScale = 1.0F;
    public int heldItemInfoRaise = 0;
    public float heldItemInfoBackground = 0.8F;
    public boolean disableBlockPlacementAnimation = false;
    public boolean disableItemPhysics = false;
    public boolean disableProjectilePhysics = false;
    public boolean disableContainerOpenAnimation = false;
    public boolean disableRecipeBookAnimation = false;
    public boolean disableHotbarSelectorAnimation = false;
    public boolean disableHotbarSlotAnimation = true;
    public boolean disableHotbarTooltipAnimation = false;
    public boolean disableBurningEntityColorAnimation = false;
    public boolean disableHitColorAnimation = false;
    public boolean reduceParticleCaps = false;
    public volatile Set<String> disabledParticleEffects = new HashSet<>();
    public volatile Set<String> enabledOptInParticleEffects = new HashSet<>();
    public float lowParticleMultiplier = 1.0F;
    public boolean lowPresetDisableParticleInteractions = false;
    public boolean lowPresetDisableWorldScans = true;
    public boolean lowPresetDisableCustomCursor = false;
    public boolean lowPresetDisableCustomMenuBackground = true;
    public boolean lowPresetDisableBlockPlacementAnimation = true;
    public boolean lowPresetDisableItemPhysics = true;
    public boolean lowPresetDisableProjectilePhysics = true;
    public boolean lowPresetDisableContainerOpenAnimation = true;
    public boolean lowPresetDisableRecipeBookAnimation = true;
    public boolean lowPresetDisableHotbarSelectorAnimation = true;
    public boolean lowPresetDisableHotbarTooltipAnimation = true;
    public boolean lowPresetDisableBurningEntityColorAnimation = true;
    public boolean lowPresetDisableHitColorAnimation = true;
    public boolean lowPresetReduceParticleCaps = true;
    public Set<String> lowPresetDisabledParticleEffects = new HashSet<>(LOW_PRESET_DEFAULT_EFFECTS);
    public float lowPresetParticleMultiplier = 0.2F;
    public String openConfigKey = "key.keyboard.v";
    public boolean showJoinHint = true;
    public boolean showTitleLogo = true;
    public boolean bouncyBlockPlacement = false;
    public boolean vanillaRainSplashes = false;
    public boolean sprintHitSlowdown = false;
    public boolean hideScoreboardNumbers = true;
    public boolean raiseHotbar = true;
    public boolean showTotemCounter = true;
    public String lastConfigCategory = "QUICK";
    public int lastConfigScrollOffset = 0;
    private final Map<String, JsonElement> unknownKeys = new LinkedHashMap<>();
    private Path file;
    private boolean upgradedOnLoad;

    Config() {
    }

    public static Config get() {
        Config var0 = instance;
        if (var0 != null) {
            return var0;
        }

        Class<Config> var2 = Config.class;
        Class<Config> var3 = Config.class;
        synchronized (Config.class) {
            var0 = instance;
            if (var0 != null) {
                return var0;
            }

            instance = var0 = load(configPath());
            return var0;
        }
    }

    public static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("nexora-performance.json");
    }

    public static Config load(Path var0) {
        Config var1 = new Config();
        var1.file = var0;
        if (!Files.exists(var0)) {
            var1.save();
            return var1;
        }

        try {
            JsonObject var2 = JsonParser.parseString(Files.readString(var0, StandardCharsets.UTF_8)).getAsJsonObject();
            Config var3 = new Config();
            var3.file = var0;
            var3.apply(var2);
            if (var3.upgradedOnLoad) {
                var3.save();
            }

            return var3;
        } catch (RuntimeException | CharacterCodingException var4) {
            VCraftReborn.LOGGER.warn("Could not read Nexora settings at {}; using defaults", var0, var4);
            moveAside(var0);
            var1.save();
            return var1;
        } catch (IOException var5) {
            VCraftReborn.LOGGER.warn("Could not open Nexora settings at {}; using defaults until restart", var0, var5);
            var1.file = null;
            return var1;
        }
    }

    private static void moveAside(Path var0) {
        Path var1 = var0.resolveSibling(var0.getFileName() + ".broken-" + LocalDateTime.now().format(BACKUP_STAMP));

        try {
            Files.move(var0, var1, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException var3) {
            VCraftReborn.LOGGER.warn("Could not back up broken Nexora settings file {}", var0, var3);
        }
    }

    public synchronized void save() {
        if (this.file != null) {
            try {
                Path var1 = this.file.toAbsolutePath().getParent();
                Files.createDirectories(var1);
                Path var2 = Files.createTempFile(var1, "nexora-performance.json", ".tmp");

                try {
                    Files.writeString(var2, GSON.toJson(this.toJson()), StandardCharsets.UTF_8);

                    try {
                        Files.move(var2, this.file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                    } catch (AtomicMoveNotSupportedException var8) {
                        Files.move(var2, this.file, StandardCopyOption.REPLACE_EXISTING);
                    }
                } finally {
                    Files.deleteIfExists(var2);
                }
            } catch (IOException var10) {
                VCraftReborn.LOGGER.warn("Could not save Nexora settings to {}", this.file, var10);
            }
        }
    }

    private void apply(JsonObject var1) {
        this.lowMode = bool(var1, "lowMode", this.lowMode);
        this.disableParticleInteractions = bool(var1, "disableParticleInteractions", this.disableParticleInteractions);
        this.disableWorldScans = bool(var1, "disableWorldScans", this.disableWorldScans);
        this.disableHotbarText = bool(var1, "disableHotbarText", this.disableHotbarText);
        this.disableHeldItemInfo = bool(var1, "disableHeldItemInfo", this.disableHeldItemInfo);
        this.heldItemInfoScale = clampUnit(number(var1, "heldItemInfoScale", this.heldItemInfoScale, JsonElement::getAsFloat), 0.5F, this.heldItemInfoScale);
        this.heldItemInfoRaise = Math.max(0, Math.min(80, number(var1, "heldItemInfoRaise", this.heldItemInfoRaise, JsonElement::getAsInt)));
        this.heldItemInfoBackground = clampUnit(
            number(var1, "heldItemInfoBackground", this.heldItemInfoBackground, JsonElement::getAsFloat), 0.0F, this.heldItemInfoBackground
        );
        this.reduceParticleCaps = bool(var1, "reduceParticleCaps", this.reduceParticleCaps);
        this.disableHotbarSlotAnimation = bool(var1, "disableHotbarSlotAnimation", this.disableHotbarSlotAnimation);

        for (String var3 : LOW_MODE_FALLBACK_KEYS) {
            this.setFlag(var3, bool(var1, var3, this.lowMode));
        }

        this.disabledParticleEffects = var1.has("disabledParticleEffects")
            ? stringSet(var1.get("disabledParticleEffects"))
            : (this.lowMode ? new HashSet<>(ParticleEffect.allIds()) : new HashSet<>());
        this.enabledOptInParticleEffects = var1.has("enabledOptInParticleEffects") ? stringSet(var1.get("enabledOptInParticleEffects")) : new HashSet<>();
        this.lowParticleMultiplier = clampMultiplier(number(var1, "lowParticleMultiplier", this.lowParticleMultiplier, JsonElement::getAsFloat));

        for (Config.Tracked var5 : Config.Tracked.values()) {
            boolean var6 = this.lowMode ? this.flag(var5.liveKey) : this.flag(var5.twinKey);
            this.setFlag(var5.twinKey, bool(var1, var5.twinKey, var6));
        }

        if (var1.has("lowPresetDisabledParticleEffects")) {
            this.lowPresetDisabledParticleEffects = stringSet(var1.get("lowPresetDisabledParticleEffects"));
        } else if (this.lowMode) {
            this.lowPresetDisabledParticleEffects = new HashSet<>(this.disabledParticleEffects);
        }

        float var8 = this.lowMode ? this.lowParticleMultiplier : this.lowPresetParticleMultiplier;
        this.lowPresetParticleMultiplier = clampMultiplier(number(var1, "lowPresetParticleMultiplier", var8, JsonElement::getAsFloat));
        int var10 = number(var1, "presetVersion", 1, JsonElement::getAsInt);
        if (var10 < 2) {
            this.upgradePresetsFromV1();
        }

        if (var10 < 3) {
            this.upgradePresetsFromV2();
        }

        this.openConfigKey = string(var1, "openConfigKey", this.openConfigKey);
        this.showJoinHint = bool(var1, "showJoinHint", this.showJoinHint);
        this.showTitleLogo = bool(var1, "showTitleLogo", this.showTitleLogo);
        this.bouncyBlockPlacement = bool(var1, "bouncyBlockPlacement", this.bouncyBlockPlacement);
        this.vanillaRainSplashes = bool(var1, "vanillaRainSplashes", this.vanillaRainSplashes);
        this.sprintHitSlowdown = bool(var1, "sprintHitSlowdown", this.sprintHitSlowdown);
        this.hideScoreboardNumbers = bool(var1, "hideScoreboardNumbers", this.hideScoreboardNumbers);
        this.raiseHotbar = bool(var1, "raiseHotbar", this.raiseHotbar);
        this.showTotemCounter = bool(var1, "showTotemCounter", this.showTotemCounter);
        this.lastConfigCategory = string(var1, "lastConfigCategory", this.lastConfigCategory);
        this.lastConfigScrollOffset = Math.max(0, number(var1, "lastConfigScrollOffset", this.lastConfigScrollOffset, JsonElement::getAsInt));
        JsonObject var11 = this.toJson();

        for (Entry var13 : var1.entrySet()) {
            if (!var11.has((String)var13.getKey()) && !RETIRED_KEYS.contains(var13.getKey())) {
                this.unknownKeys.put((String)var13.getKey(), (JsonElement)var13.getValue());
            }
        }
    }

    JsonObject toJson() {
        JsonObject var1 = new JsonObject();
        var1.addProperty("lowMode", this.lowMode);
        var1.addProperty("disableParticleInteractions", this.disableParticleInteractions);
        var1.addProperty("disableWorldScans", this.disableWorldScans);
        var1.addProperty("disableCustomCursor", this.disableCustomCursor);
        var1.addProperty("disableCustomMenuBackground", this.disableCustomMenuBackground);
        var1.addProperty("disableHotbarText", this.disableHotbarText);
        var1.addProperty("disableHeldItemInfo", this.disableHeldItemInfo);
        var1.addProperty("heldItemInfoScale", this.heldItemInfoScale);
        var1.addProperty("heldItemInfoRaise", this.heldItemInfoRaise);
        var1.addProperty("heldItemInfoBackground", this.heldItemInfoBackground);
        var1.addProperty("disableBlockPlacementAnimation", this.disableBlockPlacementAnimation);
        var1.addProperty("disableItemPhysics", this.disableItemPhysics);
        var1.addProperty("disableProjectilePhysics", this.disableProjectilePhysics);
        var1.addProperty("disableContainerOpenAnimation", this.disableContainerOpenAnimation);
        var1.addProperty("disableRecipeBookAnimation", this.disableRecipeBookAnimation);
        var1.addProperty("disableHotbarSelectorAnimation", this.disableHotbarSelectorAnimation);
        var1.addProperty("disableHotbarSlotAnimation", this.disableHotbarSlotAnimation);
        var1.addProperty("disableHotbarTooltipAnimation", this.disableHotbarTooltipAnimation);
        var1.addProperty("disableBurningEntityColorAnimation", this.disableBurningEntityColorAnimation);
        var1.addProperty("disableHitColorAnimation", this.disableHitColorAnimation);
        var1.addProperty("reduceParticleCaps", this.reduceParticleCaps);
        var1.add("disabledParticleEffects", array(this.disabledParticleEffects));
        var1.add("enabledOptInParticleEffects", array(this.enabledOptInParticleEffects));
        var1.addProperty("lowParticleMultiplier", this.lowParticleMultiplier);

        for (Config.Tracked var5 : Config.Tracked.values()) {
            var1.addProperty(var5.twinKey, this.flag(var5.twinKey));
        }

        var1.add("lowPresetDisabledParticleEffects", array(this.lowPresetDisabledParticleEffects));
        var1.addProperty("lowPresetParticleMultiplier", this.lowPresetParticleMultiplier);
        var1.addProperty("presetVersion", 3);
        var1.addProperty("openConfigKey", this.openConfigKey);
        var1.addProperty("showJoinHint", this.showJoinHint);
        var1.addProperty("showTitleLogo", this.showTitleLogo);
        var1.addProperty("bouncyBlockPlacement", this.bouncyBlockPlacement);
        var1.addProperty("vanillaRainSplashes", this.vanillaRainSplashes);
        var1.addProperty("sprintHitSlowdown", this.sprintHitSlowdown);
        var1.addProperty("hideScoreboardNumbers", this.hideScoreboardNumbers);
        var1.addProperty("raiseHotbar", this.raiseHotbar);
        var1.addProperty("showTotemCounter", this.showTotemCounter);
        var1.addProperty("lastConfigCategory", this.lastConfigCategory);
        var1.addProperty("lastConfigScrollOffset", this.lastConfigScrollOffset);
        this.unknownKeys.forEach((var1x, var2) -> {
            if (!var1.has(var1x)) {
                var1.add(var1x, var2);
            }
        });
        return var1;
    }

    private static boolean bool(JsonObject var0, String var1, boolean var2) {
        return var0.has(var1) ? var0.get(var1).getAsBoolean() : var2;
    }

    private static String string(JsonObject var0, String var1, String var2) {
        return var0.has(var1) ? var0.get(var1).getAsString() : var2;
    }

    private static <T> T number(JsonObject var0, String var1, T var2, Function<JsonElement, T> var3) {
        return (T)(var0.has(var1) ? var3.apply(var0.get(var1)) : var2);
    }

    private static Set<String> stringSet(JsonElement var0) {
        HashSet var1 = new HashSet();
        if (var0 != null && var0.isJsonArray()) {
            for (JsonElement var3 : var0.getAsJsonArray()) {
                if (var3.isJsonPrimitive() && var3.getAsJsonPrimitive().isString()) {
                    var1.add(var3.getAsString());
                }
            }
        }

        return var1;
    }

    private static JsonArray array(Set<String> var0) {
        JsonArray var1 = new JsonArray();
        var0.forEach(var1x -> var1.add(var1x));
        return var1;
    }

    private static float clampUnit(float var0, float var1, float var2) {
        return Float.isNaN(var0) ? var2 : Math.max(var1, Math.min(1.0F, var0));
    }

    private static float clampMultiplier(float var0) {
        return Float.isNaN(var0) ? 1.0F : Math.max(0.05F, Math.min(1.0F, var0));
    }

    private boolean flag(String var1) {
        return switch (var1) {
            case "disableParticleInteractions" -> this.disableParticleInteractions;
            case "disableWorldScans" -> this.disableWorldScans;
            case "disableCustomCursor" -> this.disableCustomCursor;
            case "disableCustomMenuBackground" -> this.disableCustomMenuBackground;
            case "disableBlockPlacementAnimation" -> this.disableBlockPlacementAnimation;
            case "disableItemPhysics" -> this.disableItemPhysics;
            case "disableProjectilePhysics" -> this.disableProjectilePhysics;
            case "disableContainerOpenAnimation" -> this.disableContainerOpenAnimation;
            case "disableRecipeBookAnimation" -> this.disableRecipeBookAnimation;
            case "disableHotbarSelectorAnimation" -> this.disableHotbarSelectorAnimation;
            case "disableHotbarTooltipAnimation" -> this.disableHotbarTooltipAnimation;
            case "disableBurningEntityColorAnimation" -> this.disableBurningEntityColorAnimation;
            case "disableHitColorAnimation" -> this.disableHitColorAnimation;
            case "reduceParticleCaps" -> this.reduceParticleCaps;
            case "lowPresetDisableParticleInteractions" -> this.lowPresetDisableParticleInteractions;
            case "lowPresetDisableWorldScans" -> this.lowPresetDisableWorldScans;
            case "lowPresetDisableCustomCursor" -> this.lowPresetDisableCustomCursor;
            case "lowPresetDisableCustomMenuBackground" -> this.lowPresetDisableCustomMenuBackground;
            case "lowPresetDisableBlockPlacementAnimation" -> this.lowPresetDisableBlockPlacementAnimation;
            case "lowPresetDisableItemPhysics" -> this.lowPresetDisableItemPhysics;
            case "lowPresetDisableProjectilePhysics" -> this.lowPresetDisableProjectilePhysics;
            case "lowPresetDisableContainerOpenAnimation" -> this.lowPresetDisableContainerOpenAnimation;
            case "lowPresetDisableRecipeBookAnimation" -> this.lowPresetDisableRecipeBookAnimation;
            case "lowPresetDisableHotbarSelectorAnimation" -> this.lowPresetDisableHotbarSelectorAnimation;
            case "lowPresetDisableHotbarTooltipAnimation" -> this.lowPresetDisableHotbarTooltipAnimation;
            case "lowPresetDisableBurningEntityColorAnimation" -> this.lowPresetDisableBurningEntityColorAnimation;
            case "lowPresetDisableHitColorAnimation" -> this.lowPresetDisableHitColorAnimation;
            case "lowPresetReduceParticleCaps" -> this.lowPresetReduceParticleCaps;
            default -> throw new IllegalArgumentException(var1);
        };
    }

    private void setFlag(String var1, boolean var2) {
        switch (var1) {
            case "disableParticleInteractions":
                this.disableParticleInteractions = var2;
                break;
            case "disableWorldScans":
                this.disableWorldScans = var2;
                break;
            case "disableCustomCursor":
                this.disableCustomCursor = var2;
                break;
            case "disableCustomMenuBackground":
                this.disableCustomMenuBackground = var2;
                break;
            case "disableBlockPlacementAnimation":
                this.disableBlockPlacementAnimation = var2;
                break;
            case "disableItemPhysics":
                this.disableItemPhysics = var2;
                break;
            case "disableProjectilePhysics":
                this.disableProjectilePhysics = var2;
                break;
            case "disableContainerOpenAnimation":
                this.disableContainerOpenAnimation = var2;
                break;
            case "disableRecipeBookAnimation":
                this.disableRecipeBookAnimation = var2;
                break;
            case "disableHotbarSelectorAnimation":
                this.disableHotbarSelectorAnimation = var2;
                break;
            case "disableHotbarTooltipAnimation":
                this.disableHotbarTooltipAnimation = var2;
                break;
            case "disableBurningEntityColorAnimation":
                this.disableBurningEntityColorAnimation = var2;
                break;
            case "disableHitColorAnimation":
                this.disableHitColorAnimation = var2;
                break;
            case "reduceParticleCaps":
                this.reduceParticleCaps = var2;
                break;
            case "lowPresetDisableParticleInteractions":
                this.lowPresetDisableParticleInteractions = var2;
                break;
            case "lowPresetDisableWorldScans":
                this.lowPresetDisableWorldScans = var2;
                break;
            case "lowPresetDisableCustomCursor":
                this.lowPresetDisableCustomCursor = var2;
                break;
            case "lowPresetDisableCustomMenuBackground":
                this.lowPresetDisableCustomMenuBackground = var2;
                break;
            case "lowPresetDisableBlockPlacementAnimation":
                this.lowPresetDisableBlockPlacementAnimation = var2;
                break;
            case "lowPresetDisableItemPhysics":
                this.lowPresetDisableItemPhysics = var2;
                break;
            case "lowPresetDisableProjectilePhysics":
                this.lowPresetDisableProjectilePhysics = var2;
                break;
            case "lowPresetDisableContainerOpenAnimation":
                this.lowPresetDisableContainerOpenAnimation = var2;
                break;
            case "lowPresetDisableRecipeBookAnimation":
                this.lowPresetDisableRecipeBookAnimation = var2;
                break;
            case "lowPresetDisableHotbarSelectorAnimation":
                this.lowPresetDisableHotbarSelectorAnimation = var2;
                break;
            case "lowPresetDisableHotbarTooltipAnimation":
                this.lowPresetDisableHotbarTooltipAnimation = var2;
                break;
            case "lowPresetDisableBurningEntityColorAnimation":
                this.lowPresetDisableBurningEntityColorAnimation = var2;
                break;
            case "lowPresetDisableHitColorAnimation":
                this.lowPresetDisableHitColorAnimation = var2;
                break;
            case "lowPresetReduceParticleCaps":
                this.lowPresetReduceParticleCaps = var2;
                break;
            default:
                throw new IllegalArgumentException(var1);
        }
    }

    private void upgradePresetsFromV1() {
        if (this.isLowPreset()) {
            this.reduceParticleCaps = true;
            this.lowPresetReduceParticleCaps = true;
            HashSet var1 = new HashSet<>(this.disabledParticleEffects);
            var1.addAll(LOW_PRESET_EFFECTS_ADDED_V2);
            this.disabledParticleEffects = var1;
            HashSet var2 = new HashSet<>(this.lowPresetDisabledParticleEffects);
            var2.addAll(LOW_PRESET_EFFECTS_ADDED_V2);
            this.lowPresetDisabledParticleEffects = var2;
        } else if (!this.lowMode && this.lowPresetIsV1Default()) {
            this.lowPresetReduceParticleCaps = true;
            this.lowPresetDisabledParticleEffects = new HashSet<>(LOW_PRESET_DEFAULT_EFFECTS);
        }

        this.upgradedOnLoad = true;
    }

    private void upgradePresetsFromV2() {
        if (this.isLowPreset()) {
            HashSet var1 = new HashSet<>(this.disabledParticleEffects);
            var1.addAll(LOW_PRESET_EFFECTS_ADDED_V3);
            this.disabledParticleEffects = var1;
            HashSet var2 = new HashSet<>(this.lowPresetDisabledParticleEffects);
            var2.addAll(LOW_PRESET_EFFECTS_ADDED_V3);
            this.lowPresetDisabledParticleEffects = var2;
        } else if (!this.lowMode && this.lowPresetIsDefault(true, Stream.concat(LOW_PRESET_EFFECTS_V1.stream(), LOW_PRESET_EFFECTS_ADDED_V2.stream()).toList())
            )
         {
            this.lowPresetDisabledParticleEffects = new HashSet<>(LOW_PRESET_DEFAULT_EFFECTS);
        }

        this.upgradedOnLoad = true;
    }

    private boolean lowPresetIsV1Default() {
        return this.lowPresetIsDefault(false, LOW_PRESET_EFFECTS_V1);
    }

    private boolean lowPresetIsDefault(boolean var1, List<String> var2) {
        Config var3 = new Config();

        for (Config.Tracked var7 : Config.Tracked.values()) {
            boolean var8 = var7 == Config.Tracked.REDUCE_CAPS ? var1 : var3.flag(var7.twinKey);
            if (this.flag(var7.twinKey) != var8) {
                return false;
            }
        }

        return this.lowPresetDisabledParticleEffects.equals(Set.copyOf(var2))
            && Math.abs(this.lowPresetParticleMultiplier - var3.lowPresetParticleMultiplier) < 0.001F;
    }

    public void applyLowPreset() {
        this.lowMode = true;

        for (Config.Tracked var4 : Config.Tracked.values()) {
            this.setFlag(var4.liveKey, this.flag(var4.twinKey));
        }

        this.disabledParticleEffects = new HashSet<>(this.lowPresetDisabledParticleEffects);
        this.lowParticleMultiplier = this.lowPresetParticleMultiplier;
    }

    public void applyFullPreset() {
        if (this.lowMode) {
            for (Config.Tracked var4 : Config.Tracked.values()) {
                this.setFlag(var4.twinKey, this.flag(var4.liveKey));
            }

            this.lowPresetDisabledParticleEffects = new HashSet<>(this.disabledParticleEffects);
            this.lowPresetParticleMultiplier = this.lowParticleMultiplier;
        }

        this.lowMode = false;

        for (Config.Tracked var8 : Config.Tracked.values()) {
            this.setFlag(var8.liveKey, false);
        }

        this.disabledParticleEffects = new HashSet<>();
        this.lowParticleMultiplier = 1.0F;
    }

    public boolean isLowPreset() {
        if (!this.lowMode) {
            return false;
        }

        for (Config.Tracked var4 : Config.Tracked.values()) {
            if (this.flag(var4.liveKey) != this.flag(var4.twinKey)) {
                return false;
            }
        }

        return this.disabledParticleEffects.equals(this.lowPresetDisabledParticleEffects)
            && Math.abs(this.lowParticleMultiplier - this.lowPresetParticleMultiplier) < 0.001F;
    }

    public boolean isFullPreset() {
        if (this.lowMode) {
            return false;
        }

        for (Config.Tracked var4 : Config.Tracked.values()) {
            if (this.flag(var4.liveKey)) {
                return false;
            }
        }

        return this.disabledParticleEffects.isEmpty() && this.lowParticleMultiplier > 0.999F;
    }

    private void setTracked(Config.Tracked var1, boolean var2) {
        this.setFlag(var1.liveKey, var2);
        if (this.lowMode) {
            this.setFlag(var1.twinKey, var2);
        }
    }

    public void setDisableParticleInteractions(boolean var1) {
        this.setTracked(Config.Tracked.PARTICLE_INTERACTIONS, var1);
    }

    public void setDisableWorldScans(boolean var1) {
        this.setTracked(Config.Tracked.WORLD_SCANS, var1);
    }

    public void setDisableCustomCursor(boolean var1) {
        this.setTracked(Config.Tracked.CUSTOM_CURSOR, var1);
    }

    public void setDisableCustomMenuBackground(boolean var1) {
        this.setTracked(Config.Tracked.MENU_BACKGROUND, var1);
    }

    public void setDisableBlockPlacementAnimation(boolean var1) {
        this.setTracked(Config.Tracked.BLOCK_PLACEMENT, var1);
    }

    public void setDisableItemPhysics(boolean var1) {
        this.setTracked(Config.Tracked.ITEM_PHYSICS, var1);
    }

    public void setDisableProjectilePhysics(boolean var1) {
        this.setTracked(Config.Tracked.PROJECTILE_PHYSICS, var1);
    }

    public void setDisableContainerOpenAnimation(boolean var1) {
        this.setTracked(Config.Tracked.CONTAINER_OPEN, var1);
    }

    public void setDisableRecipeBookAnimation(boolean var1) {
        this.setTracked(Config.Tracked.RECIPE_BOOK, var1);
    }

    public void setDisableHotbarSelectorAnimation(boolean var1) {
        this.setTracked(Config.Tracked.HOTBAR_SELECTOR, var1);
    }

    public void setDisableHotbarSlotAnimation(boolean var1) {
        this.disableHotbarSlotAnimation = var1;
    }

    public void setDisableHotbarTooltipAnimation(boolean var1) {
        this.setTracked(Config.Tracked.HOTBAR_TOOLTIP, var1);
    }

    public void setDisableBurningEntityColorAnimation(boolean var1) {
        this.setTracked(Config.Tracked.BURNING_COLOR, var1);
    }

    public void setDisableHitColorAnimation(boolean var1) {
        this.setTracked(Config.Tracked.HIT_COLOR, var1);
    }

    public void setReduceParticleCaps(boolean var1) {
        this.setTracked(Config.Tracked.REDUCE_CAPS, var1);
    }

    public void setParticleEffectDisabled(String var1, boolean var2) {
        if (ParticleEffect.OPT_IN.contains(var1)) {
            HashSet var4 = new HashSet<>(this.enabledOptInParticleEffects);
            if (var2) {
                var4.remove(var1);
            } else {
                var4.add(var1);
            }

            this.enabledOptInParticleEffects = var4;
        } else {
            HashSet var3 = new HashSet<>(this.disabledParticleEffects);
            if (var2) {
                var3.add(var1);
            } else {
                var3.remove(var1);
            }

            this.disabledParticleEffects = var3;
            if (this.lowMode) {
                this.lowPresetDisabledParticleEffects = new HashSet<>(var3);
            }
        }
    }

    public void setLowParticleMultiplier(float var1) {
        this.lowParticleMultiplier = clampMultiplier(var1);
        if (this.lowMode) {
            this.lowPresetParticleMultiplier = this.lowParticleMultiplier;
        }
    }

    public void setDisableHotbarText(boolean var1) {
        this.disableHotbarText = var1;
    }

    public void setDisableHeldItemInfo(boolean var1) {
        this.disableHeldItemInfo = var1;
    }

    public void setHeldItemInfoScale(float var1) {
        this.heldItemInfoScale = clampUnit(var1, 0.5F, 1.0F);
    }

    public void setHeldItemInfoRaise(int var1) {
        this.heldItemInfoRaise = Math.max(0, Math.min(80, var1));
    }

    public void setHeldItemInfoBackground(float var1) {
        this.heldItemInfoBackground = clampUnit(var1, 0.0F, 0.8F);
    }

    public void setShowJoinHint(boolean var1) {
        this.showJoinHint = var1;
    }

    public void setShowTitleLogo(boolean var1) {
        this.showTitleLogo = var1;
    }

    public void setBouncyBlockPlacement(boolean var1) {
        this.bouncyBlockPlacement = var1;
    }

    public void setVanillaRainSplashes(boolean var1) {
        this.vanillaRainSplashes = var1;
    }

    public void setSprintHitSlowdown(boolean var1) {
        this.sprintHitSlowdown = var1;
    }

    public void setHideScoreboardNumbers(boolean var1) {
        this.hideScoreboardNumbers = var1;
    }

    public void setShowTotemCounter(boolean var1) {
        this.showTotemCounter = var1;
    }

    public void setRaiseHotbar(boolean var1) {
        this.raiseHotbar = var1;
    }

    public static boolean particleInteractionsEnabled() {
        return !get().disableParticleInteractions;
    }

    public static boolean particleEffectEnabled(String var0) {
        return get().effectEnabled(var0);
    }

    public boolean effectEnabled(String var1) {
        return ParticleEffect.OPT_IN.contains(var1) ? this.enabledOptInParticleEffects.contains(var1) : !this.disabledParticleEffects.contains(var1);
    }

    public static boolean worldScansEnabled() {
        return !get().disableWorldScans;
    }

    public static boolean hotbarTextEnabled() {
        return !get().disableHotbarText;
    }

    public static boolean heldItemInfoEnabled() {
        return !get().disableHeldItemInfo;
    }

    public static boolean blockPlacementAnimationEnabled() {
        return !get().disableBlockPlacementAnimation;
    }

    public static boolean itemPhysicsEnabled() {
        return !get().disableItemPhysics;
    }

    public static boolean projectilePhysicsEnabled() {
        return !get().disableProjectilePhysics;
    }

    public static boolean containerOpenAnimationEnabled() {
        return !get().disableContainerOpenAnimation;
    }

    public static boolean recipeBookAnimationEnabled() {
        return !get().disableRecipeBookAnimation;
    }

    public static boolean hotbarSelectorAnimationEnabled() {
        return !get().disableHotbarSelectorAnimation;
    }

    public static boolean hotbarSlotAnimationEnabled() {
        return !get().disableHotbarSlotAnimation;
    }

    public static boolean hotbarTooltipAnimationEnabled() {
        return !get().disableHotbarTooltipAnimation;
    }

    public static boolean burningEntityColorAnimationEnabled() {
        return !get().disableBurningEntityColorAnimation;
    }

    public static boolean hitColorAnimationEnabled() {
        return !get().disableHitColorAnimation;
    }

    public static boolean customCursorEnabled() {
        return false;
    }

    public static boolean customMenuBackgroundEnabled() {
        return !get().disableCustomMenuBackground;
    }

    public static boolean joinHintEnabled() {
        return get().showJoinHint;
    }

    public static boolean titleLogoEnabled() {
        return get().showTitleLogo;
    }

    public static boolean bouncyBlockPlacement() {
        return get().bouncyBlockPlacement;
    }

    public static boolean vanillaRainSplashesEnabled() {
        return get().vanillaRainSplashes;
    }

    public static boolean sprintHitSlowdownEnabled() {
        return get().sprintHitSlowdown;
    }

    public static boolean scoreboardNumbersHidden() {
        return get().hideScoreboardNumbers;
    }

    public static boolean hotbarRaised() {
        return get().raiseHotbar;
    }

    public static boolean totemCounterShown() {
        return get().showTotemCounter;
    }

    public static float heldItemInfoScale() {
        return get().heldItemInfoScale;
    }

    public static int heldItemInfoRaise() {
        return get().heldItemInfoRaise;
    }

    public static float heldItemInfoBackground() {
        return get().heldItemInfoBackground;
    }

    public static int particleLimit(int var0, int var1) {
        Config var2 = get();
        if (!var2.reduceParticleCaps) {
            return var0;
        }

        float var3 = clampMultiplier(var2.lowParticleMultiplier);
        int var4 = Math.max(1, Math.round(var0 * var3));
        return Math.min(var0, Math.max(var1, var4));
    }

    private enum Tracked {
        PARTICLE_INTERACTIONS("disableParticleInteractions", "lowPresetDisableParticleInteractions"),
        WORLD_SCANS("disableWorldScans", "lowPresetDisableWorldScans"),
        CUSTOM_CURSOR("disableCustomCursor", "lowPresetDisableCustomCursor"),
        MENU_BACKGROUND("disableCustomMenuBackground", "lowPresetDisableCustomMenuBackground"),
        BLOCK_PLACEMENT("disableBlockPlacementAnimation", "lowPresetDisableBlockPlacementAnimation"),
        ITEM_PHYSICS("disableItemPhysics", "lowPresetDisableItemPhysics"),
        PROJECTILE_PHYSICS("disableProjectilePhysics", "lowPresetDisableProjectilePhysics"),
        CONTAINER_OPEN("disableContainerOpenAnimation", "lowPresetDisableContainerOpenAnimation"),
        RECIPE_BOOK("disableRecipeBookAnimation", "lowPresetDisableRecipeBookAnimation"),
        HOTBAR_SELECTOR("disableHotbarSelectorAnimation", "lowPresetDisableHotbarSelectorAnimation"),
        HOTBAR_TOOLTIP("disableHotbarTooltipAnimation", "lowPresetDisableHotbarTooltipAnimation"),
        BURNING_COLOR("disableBurningEntityColorAnimation", "lowPresetDisableBurningEntityColorAnimation"),
        HIT_COLOR("disableHitColorAnimation", "lowPresetDisableHitColorAnimation"),
        REDUCE_CAPS("reduceParticleCaps", "lowPresetReduceParticleCaps");

        final String liveKey;
        final String twinKey;

        Tracked(String nullxx, String nullxxx) {
            this.liveKey = nullxx;
            this.twinKey = nullxxx;
        }
    }
}
