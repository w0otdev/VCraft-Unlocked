package com.vcraft.reborn.client.motion.widget;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.vcraft.reborn.client.motion.GuiScope;
import com.vcraft.reborn.client.motion.MotionClock;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

@Environment(EnvType.CLIENT)
public final class HighlightFade {
    private static final String SUFFIX = "_highlighted";
    private static final long FADE_MS = 250L;
    private static final int MAX_ENTRIES = 512;
    private static final long STALE_MS = 5000L;
    private static final Map<HighlightFade.Key, HighlightFade.Fade> FADES = new HashMap<>();
    private static final Map<Identifier, Boolean> KNOWN_SPRITES = new HashMap<>();
    private static TextureAtlas knownAtlas;
    private static int widgetDepth;
    private static boolean drawing;

    private HighlightFade() {
    }

    public static void enterWidget() {
        widgetDepth++;
    }

    public static void exitWidget() {
        if (widgetDepth > 0) {
            widgetDepth--;
        }
    }

    public static boolean interceptSprite(GuiGraphicsExtractor var0, RenderPipeline var1, Identifier var2, int var3, int var4, int var5, int var6, int var7) {
        if (!drawing && widgetDepth != 0 && GuiScope.inVanillaContainerScreen()) {
            String var8 = var2.getPath();
            long var9 = MotionClock.now();
            if (var8.endsWith("_highlighted")) {
                Identifier var14 = var2.withPath(var8.substring(0, var8.length() - "_highlighted".length()));
                if (!spriteExists(var14)) {
                    return false;
                }

                HighlightFade.Fade var15 = FADES.computeIfAbsent(new HighlightFade.Key(var14, var3, var4, var5, var6), var0x -> new HighlightFade.Fade());
                var15.highlighted = true;
                var15.lastSeenMs = var9;
                draw(var0, var1, var14, var2, var3, var4, var5, var6, var7, 1.0F);
                evictStale(var9);
                return true;
            } else {
                HighlightFade.Key var11 = new HighlightFade.Key(var2, var3, var4, var5, var6);
                HighlightFade.Fade var12 = FADES.get(var11);
                if (var12 == null) {
                    return false;
                } else {
                    float var13 = fadeRemaining(var12, var9);
                    if (var13 <= 0.0F) {
                        FADES.remove(var11);
                        return false;
                    } else {
                        draw(var0, var1, var2, var2.withSuffix("_highlighted"), var3, var4, var5, var6, var7, var13);
                        return true;
                    }
                }
            }
        } else {
            return false;
        }
    }

    public static void drawButton(
        GuiGraphicsExtractor var0, RenderPipeline var1, Identifier var2, Identifier var3, int var4, int var5, int var6, int var7, boolean var8, int var9
    ) {
        long var11 = MotionClock.now();
        HighlightFade.Key var13 = new HighlightFade.Key(var2, var4, var5, var6, var7);
        float var10;
        if (var8) {
            HighlightFade.Fade var14 = FADES.computeIfAbsent(var13, var0x -> new HighlightFade.Fade());
            var14.highlighted = true;
            var14.lastSeenMs = var11;
            var10 = 1.0F;
            evictStale(var11);
        } else {
            HighlightFade.Fade var16 = FADES.get(var13);
            var10 = var16 == null ? 0.0F : fadeRemaining(var16, var11);
            if (var16 != null && var10 <= 0.0F) {
                FADES.remove(var13);
            }
        }

        draw(var0, var1, var2, var10 > 0.0F ? var3 : null, var4, var5, var6, var7, var9, var10);
    }

    private static float fadeRemaining(HighlightFade.Fade var0, long var1) {
        var0.lastSeenMs = var1;
        if (var0.highlighted) {
            var0.highlighted = false;
            var0.fadeStartMs = var1;
        }

        return 1.0F - (float)(var1 - var0.fadeStartMs) / 250.0F;
    }

    private static void draw(
        GuiGraphicsExtractor var0, RenderPipeline var1, Identifier var2, Identifier var3, int var4, int var5, int var6, int var7, int var8, float var9
    ) {
        drawing = true;

        try {
            var0.blitSprite(var1, var2, var4, var5, var6, var7, var8);
            if (var3 != null && var9 > 0.0F) {
                var0.blitSprite(var1, var3, var4, var5, var6, var7, ARGB.multiplyAlpha(var8, var9));
            }
        } finally {
            drawing = false;
        }
    }

    private static boolean spriteExists(Identifier var0) {
        TextureAtlas var1 = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.GUI);
        if (var1 != knownAtlas) {
            knownAtlas = var1;
            KNOWN_SPRITES.clear();
        }

        return KNOWN_SPRITES.computeIfAbsent(var0, var1x -> var1.getSprite(var1x) != var1.missingSprite());
    }

    private static void evictStale(long var0) {
        if (FADES.size() > 512) {
            FADES.values().removeIf(var2 -> var0 - var2.lastSeenMs > 5000L);
        }
    }

    private static final class Fade {
        boolean highlighted;
        long fadeStartMs;
        long lastSeenMs;
    }

    private record Key(Identifier sprite, int x, int y, int width, int height) {
    }
}
