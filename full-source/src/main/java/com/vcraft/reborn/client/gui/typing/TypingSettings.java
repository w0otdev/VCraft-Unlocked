package com.vcraft.reborn.client.gui.typing;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class TypingSettings {
    public static volatile boolean enabled = true;
    public static volatile boolean signs = true;
    public static volatile boolean caretGlide = true;

    private TypingSettings() {
    }
}
