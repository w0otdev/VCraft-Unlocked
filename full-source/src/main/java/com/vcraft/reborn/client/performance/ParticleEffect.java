package com.vcraft.reborn.client.performance;

import com.vcraft.reborn.client.performance.config.Category;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record ParticleEffect(String id, String title, String summary, Category category) {
    public static final String BURNING_FIRE_DUST = "burning_fire_dust";
    public static final String RESPAWN_ANCHOR_CHARGE = "respawn_anchor_charge";
    public static final String WIND_CHARGE_GUST = "wind_charge_gust";
    public static final String DRAGON_BREATH = "dragon_breath";
    public static final String EFFECT_PARTICLE_TWEAKS = "effect_particle_tweaks";
    public static final String SPRINT_PARTICLE_TWEAKS = "sprint_particle_tweaks";
    public static final String WIND = "wind";
    public static final String DAMAGE_VIGNETTE = "damage_vignette";
    public static final String FIRE_OVERLAY = "fire_overlay";
    public static final String HEART_DAMAGE_BURST = "heart_damage_burst";
    public static final String HEART_DAMAGE_POP = "heart_damage_pop";
    public static final String GOLDEN_HEART_GAIN = "golden_heart_gain";
    public static final String XP_GAIN = "xp_gain";
    public static final String HOTBAR_SLOT_GAIN = "hotbar_slot_gain";
    public static final String WATER_SPLASH = "water_splash";
    public static final String WATER_CIRCLE_VECTOR = "water_circle_vector";
    public static final String RAIN_WATER_CIRCLE = "rain_water_circle";
    public static final String POTION_DRINK_RING = "potion_drink_ring";
    public static final String LAVA_SPLASH = "lava_splash";
    public static final String ENDER_CHEST_GLOW = "ender_chest_glow";
    public static final String ENCHANTING_TABLE_GLYPH = "enchanting_table_glyph";
    public static final String ARROW_TRAIL = "arrow_trail";
    public static final String CHANNELING_TRIDENT = "channeling_trident";
    public static final String ENDER_PEARL_BLINK = "ender_pearl_blink";
    public static final String SPLASH_POTION_SPLAT = "splash_potion_splat";
    public static final String PLAYER_JUMP_DUST = "player_jump_dust";
    public static final String PLAYER_LANDING_DUST = "player_landing_dust";
    public static final String PLAYER_MOVEMENT_DUST = "player_movement_dust";
    public static final String ENCHANTED_OUTLINE = "enchanted_outline";
    public static final String GUI_ENCHANTED_ITEM_PARTICLES = "gui_enchanted_item_particles";
    public static final String ITEM_DROP_GLOW = "item_drop_glow";
    public static final String ANIMAL_HEART = "animal_heart";
    public static final String CREEPER_CHARGE = "creeper_charge";
    public static final String GOLDEN_APPLE_AURA = "golden_apple_aura";
    public static final String EATING_CRUMBS = "eating_crumbs";
    public static final String FOOD_EFFECT_BURSTS = "food_effect_bursts";
    public static final String JUMP_BOOST = "jump_boost";
    public static final String ARMOR_PROTECTION_SPARKLE = "armor_protection_sparkle";
    public static final String END_PORTAL_ACTIVATION_RAY = "end_portal_activation_ray";
    public static final String END_PORTAL_FRAME_EYE = "end_portal_frame_eye";
    public static final String CRIT_SPARK = "crit_spark";
    public static final String SWORD_HIT_PUFFS = "sword_hit_puffs";
    public static final String LUNGE_TRAIL = "lunge_trail";
    public static final String PARRY_SWEEP = "parry_sweep";
    public static final String TNT_EXPLOSION_BLAST = "tnt_explosion_blast";
    public static final String KILL_BLOOD = "kill_blood";
    public static final String BLOCK_DEBRIS = "block_debris";
    public static final String PLANT_RUSTLE = "plant_rustle";
    public static final String FALLING_BLOCK_DUST = "falling_block_dust";
    public static final String ITEM_SPARKS = "item_sparks";
    public static final String FIRE_EMBERS = "fire_embers";
    public static final String BUCKET_SPLASH = "bucket_splash";
    public static final String AMBIENT_FLUID = "ambient_fluid";
    public static final String ITEM_USE_DEBRIS = "item_use_debris";
    public static final String MACE_SLAM = "mace_slam";
    public static final String TOTEM_BURST = "totem_burst";
    public static final String DEATH_PUFF = "death_puff";
    public static final String MOB_AMBIENCE = "mob_ambience";
    public static final String BLOCK_AMBIENCE = "block_ambience";
    public static final String FIREFLIES = "fireflies";
    public static final String LIVING_HOVER_ZOOM = "living_hover_zoom";
    public static final String LIVING_CARRIED_MOTION = "living_carried_motion";
    public static final String LIVING_WIGGLE = "living_wiggle";
    public static final String LIVING_RESULT_SHAKE = "living_result_shake";
    public static final String CURSED_NAMES = "cursed_names";
    public static final String TOAST_SWAY = "toast_sway";
    public static final String FLAT_ARROWS = "flat_arrows";
    public static final String FLAT_TRIDENTS = "flat_tridents";
    public static final String FLAT_FIREWORKS = "flat_fireworks";
    public static final String PROJECTILE_STREAK = "projectile_streak";
    public static final String BUBBLE_POP = "bubble_pop";
    public static final String EFFECT_RINGS = "effect_rings";
    public static final String EFFECT_RING_ROUND = "effect_ring_round";
    public static final String SMOOTH_SCROLL = "smooth_scroll";
    public static final String HOTBAR_WRAP = "hotbar_wrap";
    public static final String TYPING_FX = "typing_fx";
    public static final String TYPING_SIGNS = "typing_signs";
    public static final String CARET_GLIDE = "caret_glide";
    public static final String INSIGHT_CARD = "insight_card";
    public static final String PROJECTILE_SPLATS = "projectile_splats";
    public static final String INVENTORY_ITEM_BOUNCE = "inventory_item_bounce";
    public static final String SLIME_BLOBS = "slime_blobs";
    public static final String CHARGED_CREEPER_SPARKS = "charged_creeper_sparks";
    public static final String SOUL_PARTICLES = "soul_particles";
    public static final String MOB_HIT_PARTICLES = "mob_hit_particles";
    public static final String BIOME_RAIN_COLOR = "biome_rain_color";
    public static final String BIOME_BUBBLE_COLOR = "biome_bubble_color";
    private static final Map<String, ParticleEffect> BY_ID = new LinkedHashMap<>();
    private static final List<ParticleEffect> ALL = List.copyOf(BY_ID.values());
    public static final Set<String> OPT_IN = Set.of("sword_hit_puffs", "heart_damage_burst");

    public ParticleEffect(String var1, String var2, String var3) {
        this(var1, var2, var3, Category.PARTICLES);
    }

    private static void add(String var0, String var1, String var2) {
        add(var0, var1, var2, Category.PARTICLES);
    }

    private static void add(String var0, String var1, String var2, Category var3) {
        if (BY_ID.put(var0, new ParticleEffect(var0, var1, var2, var3)) != null) {
            throw new IllegalStateException("Duplicate effect id " + var0);
        }
    }

    public static List<ParticleEffect> all() {
        return ALL;
    }

    public static List<ParticleEffect> allForCategory(Category var0) {
        ArrayList var1 = new ArrayList();

        for (ParticleEffect var3 : ALL) {
            if (var3.category == var0) {
                var1.add(var3);
            }
        }

        return Collections.unmodifiableList(var1);
    }

    public static ParticleEffect byId(String var0) {
        ParticleEffect var1 = BY_ID.get(var0);
        if (var1 == null) {
            throw new IllegalArgumentException("Unknown performance particle effect: " + var0);
        } else {
            return var1;
        }
    }

    public static Set<String> allIds() {
        return new LinkedHashSet<>(BY_ID.keySet());
    }

    static {
        add("burning_fire_dust", "Burning entity embers", "Embers rising from burning mobs.");
        add("respawn_anchor_charge", "Respawn Anchor charge", "Purple particles rise when charging a Respawn Anchor with Glowstone.");
        add("wind_charge_gust", "Wind Charge gust", "A swirling gust ring when a Wind Charge hits or bursts.");
        add("wind", "Speed lines", "Wind streaks around the screen when you move very fast.", Category.OVERLAY);
        add("damage_vignette", "Damage vignette", "A colored flash at the screen edges when you take damage or receive special effects.", Category.OVERLAY);
        add("fire_overlay", "Screen fire", "Nexora's custom fire effect along the bottom of the screen while you are burning.", Category.OVERLAY);
        add(
            "heart_damage_burst",
            "Heart burst on damage",
            "Broken heart particles burst around the health bar when you or your mount take damage.",
            Category.OVERLAY
        );
        add("heart_damage_pop", "Heart pop on damage", "Each heart you or your mount lose shatters with a short animation in the health bar.", Category.OVERLAY);
        add("golden_heart_gain", "Absorption hearts gain", "Golden particles around absorption hearts when you gain golden hearts.", Category.OVERLAY);
        add("xp_gain", "XP pickup", "Green particles fly into the XP bar when you pick up experience orbs.", Category.OVERLAY);
        add("hotbar_slot_gain", "Hotbar pickup", "Glowing particles fly into the hotbar slot when an item is picked up into it.", Category.OVERLAY);
        add("water_splash", "Water splash", "Water droplets splash up when a player, mob or item hits the water hard.");
        add("water_circle_vector", "Water ripples", "Ripples spreading out when a player, mob or item falls into water.");
        add("rain_water_circle", "Rain ripples", "Small ripples where raindrops hit water or blocks.");
        add("potion_drink_ring", "Potion drink ring", "A glowing ring spinning around the player while drinking a potion.");
        add("lava_splash", "Lava splash", "Lava droplets splash up when a player, mob or item hits lava.");
        add("ender_chest_glow", "Ender Chest glow", "A purple glow around an Ender Chest when it opens.");
        add("enchanting_table_glyph", "Enchanting table glyphs", "Enchanting glyphs floating around the enchanting table.");
        add("arrow_trail", "Projectile trails", "Glowing trails behind arrows, Ender Pearls, fireballs, XP orbs and similar projectiles.");
        add("channeling_trident", "Trident lightning", "Electric arcs around a trident enchanted with Channeling.");
        add("ender_pearl_blink", "Ender Pearl teleport", "A short flash where an Ender Pearl teleports the player.");
        add("splash_potion_splat", "Splash potion stains", "Colored stains on surfaces when a splash potion shatters.");
        add("player_jump_dust", "Jump dust", "Small puffs of dust under the feet when a player jumps.");
        add("player_landing_dust", "Landing dust", "Dust kicked up around the feet when a player lands.");
        add("player_movement_dust", "Movement dust", "Dust trailing behind the feet while a player moves.");
        add("enchanted_outline", "Enchanted item outline", "A glowing outline around enchanted items in the HUD or inventory.", Category.OVERLAY);
        add(
            "gui_enchanted_item_particles",
            "Enchanted item particles",
            "Sparkles around the item slot when enchanting at an enchanting table or anvil.",
            Category.OVERLAY
        );
        add("item_drop_glow", "Dropped item glow", "Light rising from items that have dropped on the ground.");
        add("animal_heart", "Hearts", "Small hearts floating up from animals in love mode.");
        add("creeper_charge", "Creeper", "Swirling energy around a creeper that is about to explode.");
        add("golden_apple_aura", "Golden apple aura", "A golden aura ring around the player after eating a golden apple.");
        add(
            "eating_crumbs",
            "Eating crumbs",
            "Crumbs in the food's own colors fall from a player's mouth while eating; potions, milk and honey spill droplets in their color instead."
        );
        add(
            "food_effect_bursts",
            "Food effect bursts",
            "After you eat or drink: small icons of the food you ate pop out of a meal, pink hearts for Regeneration, green bubbles for Poison, Hunger or Nausea, purple sparkles where a Chorus Fruit teleports you, a white puff when milk clears your effects, and a swirl in the effect's color for any other effect."
        );
        add("jump_boost", "Jump Boost ring", "A ring under the player's feet while Jump Boost is active.");
        add("armor_protection_sparkle", "Armor sparkle", "Sparkles around the armor the player is wearing.");
        add("end_portal_activation_ray", "End Portal rays", "Light rays when an End Portal is activated.");
        add("end_portal_frame_eye", "End Portal frame eye", "Glowing particles when an Eye of Ender is placed in an End Portal frame.");
        add(
            "crit_spark",
            "Sword hit sparks",
            "Sparks and a flash where a sword, axe or other melee hit lands, bigger on a critical hit; arrows and other projectiles spark where they strike."
        );
        add(
            "sword_hit_puffs",
            "3D sword hit puffs",
            "Small 3D puffs that fly off where a sword, axe or other melee hit lands. Off until you turn it on; the sparks have their own switch."
        );
        add("lunge_trail", "Lunge trail", "A motion trail behind the player when using a spear with the Lunge enchantment.");
        add("parry_sweep", "Sweep slash", "A slash trail and flash on a successful sweep attack.");
        add("tnt_explosion_blast", "Explosions", "Fireball, smoke, shockwave and a short camera shake on explosions. The style is chosen in Overview.");
        add("kill_blood", "Kill effect", "A burst of blood (or bone dust, slime, ichor) when a mob or player you hit dies.");
        add(
            "block_debris",
            "3D block break & hit particles",
            "Breaking a block shatters it into small 3D pieces in its own colors (cubes, leaves, petals, grass blades, snow or glass shards), and mining chips bits off the block you hit."
        );
        add("plant_rustle", "Plant rustle", "Leaves, petals and grass fly up when players walk through plants or snow.");
        add("falling_block_dust", "Falling block dust", "Sand, gravel and other falling blocks leave a trail and puff when they land.");
        add("item_sparks", "Sparks", "Sparks from flint and steel, anvils, grindstones, broken shields, lightning, metal blocks and fast minecarts.");
        add("fire_embers", "Fire embers", "Glowing embers and sparks rising from fire, campfires, furnaces and blazes.");
        add("bucket_splash", "Bucket splash", "Water droplets or lava blobs jump out when you empty a bucket.");
        add("ambient_fluid", "Lava pops and bubbles", "Lava surfaces pop now and then; seagrass releases thin bubble columns.");
        add(
            "item_use_debris",
            "Tool and item bits",
            "Clods from hoes and shovels, brush dust, honey drops, item frames, redstone motes, cauldrons, composters, stripped logs and carved pumpkins."
        );
        add("mace_slam", "Mace slam", "Shockwave rings, a flash and flying ground when a mace smash lands.");
        add("totem_burst", "Totem burst", "Golden and green halos and a rising spiral of sparks when a Totem of Undying saves someone.");
        add("death_puff", "Death puff", "Soft white puffs rising where a player dies.");
        add(
            "mob_ambience",
            "Mob details",
            "Allay and vex glimmers, TNT fuse sparks, end crystal glints, slime splats, feathers, wool and golem chips, wolves shaking off water."
        );
        add(
            "block_ambience",
            "Block ambience",
            "Amethyst glints, sculk specks, charged respawn anchors weeping, end portal specks, azalea petals and beacon motes."
        );
        add("fireflies", "Fireflies", "Blinking fireflies over grass and flowers on warm nights, more in swamps.");
        add("living_hover_zoom", "Hover zoom", "The item under the mouse grows a little in container screens.", Category.ANIMATIONS);
        add("living_carried_motion", "Carried item motion", "The held stack trails the mouse and glides in and out of slots.", Category.ANIMATIONS);
        add("living_wiggle", "Matching item wiggle", "Slots holding the same item as your held stack wiggle.", Category.ANIMATIONS);
        add("living_result_shake", "Anvil and smithing shake", "Taking an anvil or smithing result knocks the screen.", Category.ANIMATIONS);
        add("cursed_names", "Cursed names", "Curse enchantment names look corrupted in tooltips.", Category.OVERLAY);
        add("toast_sway", "Toast icon sway", "Advancement toast icons sway gently.", Category.OVERLAY);
        add("flat_arrows", "Flat arrows", "Arrows, including ones stuck in mobs and players, are drawn as flat 2D sprites.", Category.ANIMATIONS);
        add("flat_tridents", "Flat tridents", "Thrown tridents are drawn as flat 2D sprites.", Category.ANIMATIONS);
        add("flat_fireworks", "Flat fireworks", "Firework rockets fly as flat sprites pointing along their path.", Category.ANIMATIONS);
        add("projectile_streak", "Projectile streak", "A faint speed streak behind fast flat arrows and tridents.", Category.ANIMATIONS);
        add(
            "bubble_pop",
            "Bubble pop",
            "Bubbles rise to the surface and burst with a ripple and droplets; chests, barrels and explosions under water release bubbles."
        );
        add("effect_rings", "Effect duration rings", "A shrinking ring around effect icons that blinks when the effect is about to run out.", Category.OVERLAY);
        add("effect_ring_round", "Round effect rings", "Effect time is a ring around the icon. Turn off for a thin bar under the icon.", Category.OVERLAY);
        add(
            "smooth_scroll",
            "Smooth scrolling",
            "Chat, lists, the creative grid, text fields and the hotbar selector glide instead of jumping.",
            Category.ANIMATIONS
        );
        add("hotbar_wrap", "Hotbar wrap-around", "Scrolling past the last hotbar slot slides the selector round to the first one.", Category.ANIMATIONS);
        add("typing_fx", "Typing animation", "Letters grow in when typed and shrink away when deleted in text fields.", Category.ANIMATIONS);
        add("typing_signs", "Sign typing animation", "The typing animation also plays in the sign editor.", Category.ANIMATIONS);
        add("caret_glide", "Caret glide", "The text cursor slides to its new position instead of jumping.", Category.ANIMATIONS);
        add(
            "insight_card",
            "Item insight card",
            "The held item info shows on a dark card with a rarity-coloured edge instead of the vanilla tooltip backdrop.",
            Category.OVERLAY
        );
        add("dragon_breath", "Dragon breath", "The Ender Dragon's breath becomes animated purple puffs with rising violet motes.");
        add("effect_particle_tweaks", "Effect particle tweaks", "Hides your own potion effect swirls in first person so they do not cloud the view.");
        add("sprint_particle_tweaks", "Sprint particle tweaks", "Players kick up Nexora movement dust instead of the vanilla block-crack sprint particles.");
        add("projectile_splats", "Egg and snowball splats", "Eggs and snowballs burst into flakes and leave a short-lived splat where they land.");
        add(
            "inventory_item_bounce",
            "Inventory item bounce",
            "Items in container slots pop and bounce when they are picked up, placed or change.",
            Category.ANIMATIONS
        );
        add("slime_blobs", "Slime blobs", "Slimes splash colored blobs instead of the plain slime particles when they land.");
        add("charged_creeper_sparks", "Charged creeper sparks", "Electric sparks crackle around creepers charged by lightning.");
        add("soul_particles", "Soul particles", "Souls drift up from soul sand and soul soil, and when you sprint across them.");
        add("mob_hit_particles", "Mob hit particles", "Bones, feathers, emeralds, gold and similar bits fly off mobs when you hit them.");
        add("biome_rain_color", "Biome-colored rain", "Rain takes the water color of the biome it falls in.");
        add("biome_bubble_color", "Biome-colored bubbles", "Bubbles and splashes take the water color of the biome they are in.");
    }
}
