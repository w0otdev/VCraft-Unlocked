package com.vcraft.reborn.client.cursor;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;

@Environment(EnvType.CLIENT)
public final class VCraftSoftwareCursorRenderer {
    private static final int WHITE = -1;
    private static final VCraftSoftwareCursorRenderer INSTANCE = new VCraftSoftwareCursorRenderer();

    private VCraftSoftwareCursorRenderer() {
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

    public static VCraftSoftwareCursorRenderer getInstance() {
        return INSTANCE;
    }

    public void registerEvents() {
    }

    public static void extractRenderState(GuiGraphicsExtractor var0, int var1, int var2) {
        Minecraft var3 = Minecraft.getInstance();
        if (var3 != null && var3.getWindow() != null && var3.mouseHandler != null) {
            VCraftCursorManager var4 = VCraftCursorManager.getInstance();
            if (var3.mouseHandler.isMouseGrabbed()) {
                var4.setSystemCursorHidden(false);
            } else {
                VCraftCursorManager.RenderCursorFrame var5 = var4.getRenderFrame();
                if (var5 == null) {
                    setGlfwOrSdlCursorHidden(var3.getWindow().handle(), false);
                    var4.setSystemCursorHidden(false);
                } else {
                    setGlfwOrSdlCursorHidden(var3.getWindow().handle(), true);
                    var4.setSystemCursorHidden(true);
                    int var6 = var1 - var5.xHotspot();
                    int var7 = var2 - var5.yHotspot();
                    var0.nextStratum();
                    var0.blit(
                        RenderPipelines.GUI_TEXTURED,
                        var5.texture(),
                        var6,
                        var7,
                        var5.u(),
                        var5.v(),
                        var5.width(),
                        var5.height(),
                        var5.width(),
                        var5.height(),
                        var5.textureWidth(),
                        var5.textureHeight(),
                        -1
                    );
                }
            }
        }
    }
}
