package com.vcraft.reborn.client.cursor;

import com.mojang.blaze3d.platform.cursor.CursorType;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.vcraft.reborn.client.performance.Config;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;

public final class VCraftCursorManager {
    private static final VCraftCursorManager INSTANCE = new VCraftCursorManager();
    private static final Map<String, VCraftCursorManager.CursorDefinition> DEFINITIONS = Map.ofEntries(
        Map.entry("default", definition("default", 0, 0, 8, 8, 8, 8, 0, 0)),
        Map.entry("pointing_hand", definition("pointing_hand", 2, 0, 8, 8, 8, 8, 0, 0)),
        Map.entry("grabbing", definition("grabbing", 3, 0, 8, 8, 8, 8, 0, 0)),
        Map.entry("ibeam", definition("ibeam", 3, 3, 8, 8, 8, 8, 0, 0)),
        Map.entry("shift", definition("shift", 3, 0, 8, 8, 8, 8, 0, 0)),
        Map.entry("busy", definition("busy", 0, 2, 9, 10, 9, 80, 10, 1)),
        Map.entry("not_allowed", definition("not_allowed", 3, 3, 8, 8, 8, 8, 0, 0)),
        Map.entry("crosshair", definition("crosshair", 4, 4, 9, 9, 9, 9, 0, 0)),
        Map.entry("resize_ew", definition("resize_ew", 4, 4, 9, 9, 9, 9, 0, 0)),
        Map.entry("resize_ns", definition("resize_ns", 4, 4, 9, 9, 9, 9, 0, 0)),
        Map.entry("resize_nwse", definition("resize_nwse", 4, 4, 9, 9, 9, 9, 0, 0)),
        Map.entry("resize_nesw", definition("resize_nesw", 4, 4, 9, 9, 9, 9, 0, 0)),
        Map.entry("resize_all", definition("resize_all", 4, 4, 9, 9, 9, 9, 0, 0))
    );
    private CursorType activeCursor = CursorType.DEFAULT;
    private boolean systemCursorHidden;

    private VCraftCursorManager() {
    }

    private static void setGlfwOrSdlCursorHidden(long var0, boolean var2) {
        try {
            Class var6 = Class.forName("org.lwjgl.glfw.GLFW");
            var6.getMethod("glfwSetInputMode", long.class, int.class, int.class).invoke(null, var0, 208897, var2 ? 212994 : 212993);
        } catch (Throwable var5) {
            try {
                Class var3 = Class.forName("org.lwjgl.sdl.SDLMouse");
                if (var2) {
                    var3.getMethod("SDL_HideCursor").invoke(null);
                } else {
                    var3.getMethod("SDL_ShowCursor").invoke(null);
                }
            } catch (Throwable var4) {
            }
        }
    }

    public static VCraftCursorManager getInstance() {
        return INSTANCE;
    }

    public CursorType resolveRequested(@Nullable CursorType var1, boolean var2) {
        if (!var2) {
            return CursorType.DEFAULT;
        }

        CursorType var3 = var1 == null ? CursorType.DEFAULT : var1;
        if (VCraftCursorTypes.isHoldType(this.activeCursor) && isLeftClickHeld()) {
            var3 = this.activeCursor;
        }

        return var3;
    }

    public CursorType toSystemCursor(@Nullable CursorType var1) {
        if (var1 == null) {
            return CursorTypes.ARROW;
        }

        if (!Config.customCursorEnabled()) {
            return toFallbackSystemCursor(var1);
        }

        if (VCraftCursorTypes.isHoldType(var1)) {
            String var2 = var1.toString();
            if ("resize_ew".equals(var2)) {
                return CursorTypes.RESIZE_EW;
            }

            if ("resize_ns".equals(var2)) {
                return CursorTypes.RESIZE_NS;
            }

            if ("resize_all".equals(var2)) {
                return CursorTypes.RESIZE_ALL;
            }
        }

        return var1 != CursorType.DEFAULT && var1 != VCraftCursorTypes.GRABBING && var1 != VCraftCursorTypes.SHIFT && var1 != VCraftCursorTypes.BUSY
            ? var1
            : CursorTypes.ARROW;
    }

    public boolean shouldForceUpdate(@Nullable CursorType var1) {
        CursorType var2 = var1 == null ? CursorType.DEFAULT : var1;
        return var2 != this.activeCursor;
    }

    public void onCursorApplied(@Nullable CursorType var1) {
        this.activeCursor = var1 == null ? CursorType.DEFAULT : var1;
    }

    public void close() {
        Minecraft var1 = Minecraft.getInstance();
        if (this.systemCursorHidden && var1 != null && var1.getWindow() != null) {
            setGlfwOrSdlCursorHidden(var1.getWindow().handle(), false);
        }

        this.activeCursor = CursorType.DEFAULT;
        this.systemCursorHidden = false;
    }

    @Nullable
    public VCraftCursorManager.RenderCursorFrame getRenderFrame() {
        if (!Config.customCursorEnabled()) {
            return null;
        }

        VCraftCursorManager.CursorDefinition var1 = DEFINITIONS.get(resolveDefinitionName(this.activeCursor));
        if (var1 == null) {
            var1 = DEFINITIONS.get("default");
        }

        if (var1 == null) {
            return null;
        }

        int var2 = var1.frameCount() <= 1 ? 0 : (int)(Util.getMillis() / animationStep(var1.frameTime()) % var1.frameCount());
        return new VCraftCursorManager.RenderCursorFrame(
            var1.texture(),
            var1.xHotspot(),
            var1.yHotspot(),
            var1.frameWidth(),
            var1.frameHeight(),
            var1.textureWidth(),
            var1.textureHeight(),
            0,
            var2 * var1.frameHeight()
        );
    }

    private static long animationStep(int var0) {
        return Math.max(1L, 50L * Math.max(1, var0));
    }

    private static CursorType toFallbackSystemCursor(CursorType var0) {
        if (VCraftCursorTypes.isHoldType(var0)) {
            String var1 = var0.toString();
            if ("resize_ew".equals(var1)) {
                return CursorTypes.RESIZE_EW;
            }

            if ("resize_ns".equals(var1)) {
                return CursorTypes.RESIZE_NS;
            }

            if ("resize_all".equals(var1)) {
                return CursorTypes.RESIZE_ALL;
            }
        }

        return var0 != VCraftCursorTypes.GRABBING && var0 != VCraftCursorTypes.SHIFT && var0 != VCraftCursorTypes.BUSY ? var0 : CursorTypes.ARROW;
    }

    private static boolean isLeftClickHeld() {
        Minecraft var0 = Minecraft.getInstance();
        return var0 != null && var0.mouseHandler != null && var0.mouseHandler.isLeftPressed();
    }

    public void setSystemCursorHidden(boolean var1) {
        this.systemCursorHidden = var1;
    }

    private static String resolveDefinitionName(@Nullable CursorType var0) {
        if (var0 == null || var0 == CursorType.DEFAULT || var0 == CursorTypes.ARROW) {
            return "default";
        }

        if (var0 == CursorTypes.POINTING_HAND) {
            return "pointing_hand";
        }

        if (var0 == CursorTypes.IBEAM) {
            return "ibeam";
        }

        if (var0 == CursorTypes.CROSSHAIR) {
            return "crosshair";
        }

        if (var0 == CursorTypes.NOT_ALLOWED) {
            return "not_allowed";
        }

        if (var0 == CursorTypes.RESIZE_ALL) {
            return "resize_all";
        }

        if (var0 == CursorTypes.RESIZE_EW) {
            return "resize_ew";
        }

        if (var0 == CursorTypes.RESIZE_NS) {
            return "resize_ns";
        }

        if ("resize_nwse".equals(var0.toString())) {
            return "resize_nwse";
        }

        if ("resize_nesw".equals(var0.toString())) {
            return "resize_nesw";
        }

        if (var0 == VCraftCursorTypes.GRABBING) {
            return "grabbing";
        }

        if (var0 == VCraftCursorTypes.SHIFT) {
            return "shift";
        }

        if (var0 == VCraftCursorTypes.BUSY) {
            return "busy";
        }

        String var1 = var0.toString();
        return !"resize_ew".equals(var1) && !"resize_ns".equals(var1) && !"resize_all".equals(var1) ? "default" : var1;
    }

    private static VCraftCursorManager.CursorDefinition definition(String var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8) {
        return new VCraftCursorManager.CursorDefinition(
            Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/cursor/extended/" + var0 + ".png"), var1, var2, var3, var4, var5, var6, var7, var8
        );
    }

    private record CursorDefinition(
        Identifier texture, int xHotspot, int yHotspot, int frameWidth, int frameHeight, int textureWidth, int textureHeight, int frameStride, int frameTime
    ) {
        private int frameCount() {
            return this.frameStride <= 0 ? 1 : Math.max(1, this.textureHeight / this.frameStride);
        }
    }

    public record RenderCursorFrame(Identifier texture, int xHotspot, int yHotspot, int width, int height, int textureWidth, int textureHeight, int u, int v) {
    }
}
