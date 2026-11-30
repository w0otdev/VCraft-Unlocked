package com.vcraft.reborn.client.hud.manager;

import com.mojang.blaze3d.platform.InputConstants.Key;
import com.vcraft.reborn.client.performance.Keybindings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public final class HudKeybindings {
    private static KeyMapping openEditor;

    private HudKeybindings() {
    }

    public static void register() {
        if (openEditor == null) {
            openEditor = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.vcraft.hud.editor", 72, Keybindings.NEXORA_CATEGORY));
            ClientTickEvents.END_CLIENT_TICK.register(HudKeybindings::tick);
        }
    }

    private static void tick(Minecraft var0) {
        while (openEditor != null && openEditor.consumeClick()) {
            if (var0.gui.screen() == null) {
                var0.gui.setScreen(new HudEditorScreen());
            }
        }
    }

    public static Component openEditorKeyLabel() {
        return openEditor == null ? Component.literal("H") : openEditor.getTranslatedKeyMessage();
    }

    public static void setOpenEditorKey(Key var0) {
        if (openEditor != null) {
            openEditor.setKey(var0);
            KeyMapping.resetMapping();
            Minecraft var1 = Minecraft.getInstance();
            if (var1 != null && var1.options != null) {
                var1.options.save();
            }
        }
    }
}
