package com.vcraft.reborn.client.performance;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import com.vcraft.reborn.client.performance.ui.ConfigScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Keybindings {
    private static final Logger LOGGER = LoggerFactory.getLogger("vcraft-reborn");
    public static final Category NEXORA_CATEGORY = Category.register(Identifier.fromNamespaceAndPath("vcraft", "general"));
    private static KeyMapping openConfig;

    private Keybindings() {
    }

    public static void register() {
        if (openConfig == null) {
            openConfig = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.vcraft.performance", 25, NEXORA_CATEGORY));
            applyStoredKey();
            JoinHint.register();
            ClientTickEvents.END_CLIENT_TICK.register(Keybindings::tick);
        }
    }

    private static void applyStoredKey() {
        try {
            openConfig.setKey(InputConstants.getKey(Config.get().openConfigKey));
        } catch (RuntimeException var1) {
            LOGGER.warn("Invalid Nexora settings key {}; using V", Config.get().openConfigKey);
            openConfig.setKey(Type.KEYBOARD.getOrCreate(25));
        }

        KeyMapping.resetMapping();
    }

    private static void tick(Minecraft var0) {
        while (openConfig.consumeClick()) {
            if (var0.gui.screen() == null) {
                JoinHint.markConfigOpened();
                var0.gui.setScreen(ConfigScreen.createScreen(null));
            }
        }
    }

    public static Component openConfigKeyLabel() {
        return openConfig == null ? Component.literal("V") : openConfig.getTranslatedKeyMessage();
    }

    public static void setOpenConfigKey(Key var0) {
        if (openConfig != null) {
            openConfig.setKey(var0);
            KeyMapping.resetMapping();
            Config var1 = Config.get();
            var1.openConfigKey = openConfig.saveString();
            var1.save();
            Minecraft.getInstance().options.save();
        }
    }
}
