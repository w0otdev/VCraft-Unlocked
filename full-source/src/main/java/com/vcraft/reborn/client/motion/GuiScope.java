package com.vcraft.reborn.client.motion;

import java.lang.ref.WeakReference;
import java.nio.FloatBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.lwjgl.sdl.SDLMouse;

@Environment(EnvType.CLIENT)
public final class GuiScope {
    private static final String VANILLA_INVENTORY_PACKAGE = "net.minecraft.client.gui.screens.inventory.";
    private static WeakReference<Screen> lastScreen = new WeakReference<>(null);
    private static boolean lastResult;

    private GuiScope() {
    }

    public static boolean inVanillaContainerScreen() {
        Screen var0 = Minecraft.getInstance().gui.screen();
        if (var0 == null) {
            return false;
        }

        if (var0 != lastScreen.get()) {
            lastScreen = new WeakReference<>(var0);
            lastResult = var0 instanceof AbstractContainerScreen && var0.getClass().getName().startsWith("net.minecraft.client.gui.screens.inventory.");
        }

        return lastResult;
    }

    public static boolean leftMouseDown() {
        return mouseDown(SDLMouse.SDL_BUTTON_LMASK);
    }

    public static boolean anyClickMouseDown() {
        return mouseDown(SDLMouse.SDL_BUTTON_LMASK | SDLMouse.SDL_BUTTON_RMASK);
    }

    private static boolean mouseDown(int var0) {
        return (SDLMouse.SDL_GetMouseState((FloatBuffer)null, (FloatBuffer)null) & var0) != 0;
    }
}
