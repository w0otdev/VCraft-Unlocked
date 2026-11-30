package com.vcraft.reborn.client.tweak;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;

public final class CustomPanoramaRenderer {
    private static final CustomPanoramaRenderer INSTANCE = new CustomPanoramaRenderer();
    private static final long RETRY_MS = 5000L;
    private TitleScreen screen;
    private String selectedKey;
    private long lastRetry;

    private CustomPanoramaRenderer() {
    }

    public static CustomPanoramaRenderer getInstance() {
        return INSTANCE;
    }

    public boolean render(TitleScreen var1, GuiGraphicsExtractor var2) {
        List var5 = ServerBackgroundManager.getBackgrounds();
        if (var5.isEmpty()) {
            long var6 = System.currentTimeMillis();
            if (var6 - this.lastRetry >= 5000L) {
                this.lastRetry = var6;
                ServerBackgroundManager.refreshAsync();
            }

            this.selectedKey = null;
            return false;
        } else {
            ServerBackgroundManager.BackgroundEntry var4 = var1 == this.screen ? find(var5, this.selectedKey) : null;
            if (var4 == null) {
                var4 = (ServerBackgroundManager.BackgroundEntry)var5.get(ThreadLocalRandom.current().nextInt(var5.size()));
                this.screen = var1;
                this.selectedKey = var4.key();
            }

            Identifier var3;
            if ((var3 = ServerBackgroundManager.getOrRegisterTexture(var4)) == null) {
                this.selectedKey = null;
                return false;
            }

            int var7 = var2.guiWidth();
            int var8 = var2.guiHeight();
            var2.fill(0, 0, var7, var8, -16777216);
            float var9 = var4.aspectRatio();
            int var10 = var7;
            int var11 = Math.round(var7 / var9);
            if (var11 < var8) {
                var11 = var8;
                var10 = Math.round(var8 * var9);
            }

            int var12 = (var7 - var10) / 2;
            int var13 = (var8 - var11) / 2;
            var2.blit(var3, var12, var13, var12 + var10, var13 + var11, 0.0F, 1.0F, 0.0F, 1.0F);
            return true;
        }
    }

    private static ServerBackgroundManager.BackgroundEntry find(List<ServerBackgroundManager.BackgroundEntry> var0, String var1) {
        if (var1 == null) {
            return null;
        }

        for (ServerBackgroundManager.BackgroundEntry var3 : var0) {
            if (var3.key().equals(var1)) {
                return var3;
            }
        }

        return null;
    }
}
