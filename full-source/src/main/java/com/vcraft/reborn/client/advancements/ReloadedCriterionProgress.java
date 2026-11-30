package com.vcraft.reborn.client.advancements;

import com.google.common.collect.Lists;
import com.vcraft.reborn.client.advancements.config.Configuration;
import com.vcraft.reborn.client.advancements.utils.Utils;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.IdentifierException;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

public class ReloadedCriterionProgress {
    private final AdvancementNode advancementNode;
    private final AdvancementProgress progress;
    private Identifier criterion;
    private boolean obtained;
    private List<String> alreadyWarnedTranslations = Lists.newArrayList();

    public ReloadedCriterionProgress(AdvancementNode var1, AdvancementProgress var2, String var3) {
        this.advancementNode = var1;
        this.progress = var2;
        this.criterion = sanitizeResourceLocationString(var3);
        this.obtained = var2.getCriterion(var3).isDone();
    }

    public AdvancementNode getAdvancementNode() {
        return this.advancementNode;
    }

    public Advancement getAdvancement() {
        return this.advancementNode.holder().value();
    }

    public Identifier getResourceLocation() {
        return this.advancementNode.holder().id();
    }

    public AdvancementProgress getProgress() {
        return this.progress;
    }

    public Component getTitle() {
        return Component.nullToEmpty(this.criterion.toString());
    }

    public int getColor() {
        return this.isObtained() ? -16711936 : -65536;
    }

    public boolean isObtained() {
        return this.obtained;
    }

    public Component getHumanCriterionName() {
        String var1 = this.getTranslationKey();
        switch (Configuration.criteriasTranslationMode) {
            case NONE:
            default:
                return Component.literal(this.criterion.getPath());
            case ONLY_COMPATIBLE:
                return Component.translatableWithFallback(var1, this.criterion.getPath());
            case TRY_TO_TRANSLATE:
                return Component.translatableWithFallback(var1, this.retrieveTranslationOnGame().getString());
        }
    }

    public String getTranslationKey() {
        String var1 = this.criterion.getPath();
        List var2 = List.of("advancements", this.getAdvancementCategory(), this.getAdvancementIdentifier(), "criteria", var1);
        return var2.stream().filter(var0 -> var0 != null && !var0.isEmpty()).collect(Collectors.joining("."));
    }

    private String getAdvancementIdentifier() {
        Identifier var1 = this.getResourceLocation();
        String var2 = var1.getPath();
        String[] var3 = var2.split("/");
        if (var3.length == 0) {
            Utils.LOGGER.warn("advancement cannot be retrieved from the path: " + var2);
            return "";
        } else {
            return var3[var3.length - 1];
        }
    }

    private String getAdvancementCategory() {
        Identifier var1 = this.getAdvancementNode().root().holder().id();
        String var2 = var1.getPath();
        if (!var2.contains("/")) {
            return "";
        }

        String[] var3 = var2.split("/");
        return var3.length >= 2 ? var3[var3.length - 2] : "";
    }

    private Component retrieveTranslationOnGame() {
        String var1 = this.criterion.getNamespace();
        String var2 = this.criterion.getPath();
        ArrayList var3 = Lists.newArrayList(var1);
        if (!var1.equals("minecraft")) {
            var3.add("minecraft");
        }

        String[] var4 = new String[]{
            "biome", "block", "color", "container", "effect", "enchantment", "entity", "instrument", "item", "jukebox_song", "painting", "stat"
        };

        for (Object var6 : var3) {
            String var7 = (String)var6;

            for (String var11 : var4) {
                String var12 = var11 + "." + var7 + "." + var2 + (var11.equals("painting") ? ".title" : "");
                MutableComponent var13 = Component.translatable(var12);
                if (!var13.getString().equals(var12)) {
                    var13.getStyle().withItalic(true).applyTo(var13.getStyle());
                    return var13;
                }
            }
        }

        if (this.alreadyWarnedTranslations.contains(var2)) {
            return Component.literal(var2);
        }

        Utils.LOGGER
            .warn(
                "Unable to translate {} to a more meaningful name, adding as is, performance may be degraded. You can add your own translation for this criterion by adding the translation key: `{}`.",
                var2,
                this.getTranslationKey()
            );
        this.alreadyWarnedTranslations.add(var2);
        return Component.literal(var2);
    }

    private static Identifier sanitizeResourceLocationString(String var0) {
        var0 = var0.toLowerCase();

        try {
            return Identifier.parse(var0);
        } catch (IdentifierException var3) {
            Utils.LOGGER.error("Failed to parse criterion name: {}, trying to initial a ghost criterion", var0);

            for (int var2 = 0; var2 < var0.length(); var2++) {
                if (!Identifier.validPathChar(var0.charAt(var2))) {
                    var0 = var0.substring(0, var2) + "_" + var0.substring(var2 + 1);
                }
            }

            Utils.LOGGER
                .warn(
                    "Criterion name sanitized to: minecraft:{}. If you are the developer, please follow the minecraft naming convention (Non [a-z0-9/._-] character in path of location).",
                    var0
                );
            return Identifier.fromNamespaceAndPath("minecraft", var0);
        }
    }
}
