package com.vcraft.reborn.client.motion.slot;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.OminousBottleAmplifier;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.item.component.SuspiciousStewEffects.Entry;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public final class PotionOverlayIcons {
    private static final String NAMESPACE = "vcraft-reborn";
    private static final String FOLDER = "textures/overlay/effect_item/";
    private static final String POTION_FAMILY = "potion_particle_";
    private static final String ARROW_FAMILY = "tipped_arrow_particle_";
    private static final Set<String> BASE_POTIONS = Set.of(
        "fire_resistance",
        "harming",
        "healing",
        "invisibility",
        "leaping",
        "luck",
        "night_vision",
        "poison",
        "regeneration",
        "slowness",
        "slow_falling",
        "strength",
        "swiftness",
        "turtle_master",
        "water_breathing",
        "weakness",
        "wind_charged",
        "weaving",
        "oozing",
        "infested"
    );
    private static final Map<String, String> RENAMED_EFFECTS = Map.of(
        "wither", "decay", "instant_damage", "harming", "instant_health", "healing", "jump_boost", "leaping", "speed", "swiftness"
    );
    private static final Set<String> SAME_NAME_EFFECTS = Set.of(
        "fire_resistance",
        "infested",
        "invisibility",
        "luck",
        "night_vision",
        "oozing",
        "poison",
        "regeneration",
        "slow_falling",
        "slowness",
        "strength",
        "water_breathing",
        "weakness",
        "weaving",
        "wind_charged"
    );
    private static final Map<String, Identifier> TEXTURES = new HashMap<>();
    private static final Identifier[] OMINOUS = new Identifier[4];
    private static final Identifier ARROW_SPLASHING = texture("tipped_arrow_particle_splashing");

    private PotionOverlayIcons() {
    }

    private static Identifier texture(String var0) {
        return TEXTURES.computeIfAbsent(var0, var0x -> Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/overlay/effect_item/" + var0x + ".png"));
    }

    public static boolean hasOverlay(ItemStack var0) {
        return iconFor(var0) != null;
    }

    public static void draw(GuiGraphicsExtractor var0, ItemStack var1, int var2, int var3) {
        Identifier var4 = iconFor(var1);
        if (var4 != null) {
            var0.blit(RenderPipelines.GUI_TEXTURED, var4, var2, var3, 0.0F, 0.0F, 16, 16, 16, 16);
        }
    }

    @Nullable
    private static Identifier iconFor(ItemStack var0) {
        if (var0.isEmpty()) {
            return null;
        }

        if (var0.is(Items.OMINOUS_BOTTLE)) {
            OminousBottleAmplifier var6 = var0.get(DataComponents.OMINOUS_BOTTLE_AMPLIFIER);
            int var8 = var6 == null ? 0 : Math.clamp(var6.value(), 0, OMINOUS.length - 1);
            return OMINOUS[var8];
        }

        if (var0.is(Items.SUSPICIOUS_STEW)) {
            SuspiciousStewEffects var5 = var0.get(DataComponents.SUSPICIOUS_STEW_EFFECTS);
            if (var5 != null) {
                for (Entry var9 : var5.effects()) {
                    String var10 = effectIcon(var9.effect());
                    if (var10 != null) {
                        return texture("potion_particle_" + var10);
                    }
                }
            }

            return null;
        } else {
            boolean var1 = var0.is(Items.TIPPED_ARROW);
            if (!var1 && !var0.is(Items.POTION) && !var0.is(Items.SPLASH_POTION) && !var0.is(Items.LINGERING_POTION)) {
                return null;
            }

            PotionContents var2 = var0.get(DataComponents.POTION_CONTENTS);
            if (var2 == null) {
                return var1 ? ARROW_SPLASHING : null;
            }

            String var3 = var2.potion().map(PotionOverlayIcons::basePotionIcon).orElse(null);
            if (var3 == null) {
                Iterator var4 = var2.getAllEffects().iterator();

                while (var4.hasNext() && (var3 = effectIcon(((MobEffectInstance)var4.next()).getEffect())) == null) {
                }
            }

            if (var3 != null) {
                return texture((var1 ? "tipped_arrow_particle_" : "potion_particle_") + var3);
            } else {
                return var1 && !var2.hasEffects() ? ARROW_SPLASHING : null;
            }
        }
    }

    @Nullable
    private static String basePotionIcon(Holder<Potion> var0) {
        String var1 = vanillaPath(var0.unwrapKey());
        if (var1 == null) {
            return null;
        }

        if (var1.startsWith("long_")) {
            var1 = var1.substring("long_".length());
        } else if (var1.startsWith("strong_")) {
            var1 = var1.substring("strong_".length());
        }

        return BASE_POTIONS.contains(var1) ? var1 : null;
    }

    @Nullable
    private static String effectIcon(Holder<MobEffect> var0) {
        String var1 = vanillaPath(var0.unwrapKey());
        if (var1 == null) {
            return null;
        } else {
            String var2 = RENAMED_EFFECTS.get(var1);
            if (var2 != null) {
                return var2;
            } else {
                return SAME_NAME_EFFECTS.contains(var1) ? var1 : null;
            }
        }
    }

    @Nullable
    private static <T> String vanillaPath(Optional<ResourceKey<T>> var0) {
        if (var0.isEmpty()) {
            return null;
        }

        Identifier var1 = ((ResourceKey)var0.get()).identifier();
        return "minecraft".equals(var1.getNamespace()) ? var1.getPath() : null;
    }

    static {
        for (int var0 = 0; var0 < OMINOUS.length; var0++) {
            OMINOUS[var0] = texture("ominous_bottle_particle_" + (var0 + 1));
        }
    }
}
