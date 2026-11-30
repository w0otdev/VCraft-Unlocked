package com.vcraft.reborn.client.hud.overlay;

import com.vcraft.reborn.client.motion.MotionClock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public final class WorldFadeOverlayRenderer {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("vcraft", "world_fade_overlay");
    private static final WorldFadeOverlayRenderer INSTANCE = new WorldFadeOverlayRenderer();
    private static final long FADE_MS = 500L;
    private boolean registered;
    private ClientLevel lastLevel;
    private long fadeStartMs = -1L;

    private WorldFadeOverlayRenderer() {
    }

    public static WorldFadeOverlayRenderer getInstance() {
        return INSTANCE;
    }

    public void registerEvents() {
        if (!this.registered) {
            this.registered = true;
            ClientTickEvents.START_CLIENT_TICK.register(this::tick);
            HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR, ID, this::render);
        }
    }

    private void tick(Minecraft var1) {
        ClientLevel var2 = var1.level;
        if (var2 == null) {
            this.lastLevel = null;
            this.fadeStartMs = -1L;
        } else if (var2 != this.lastLevel) {
            this.lastLevel = var2;
            this.fadeStartMs = MotionClock.now();
        }
    }

    private void render(GuiGraphicsExtractor var1, DeltaTracker var2) {
        if (this.fadeStartMs >= 0L) {
            float var3 = (float)(MotionClock.now() - this.fadeStartMs) / 500.0F;
            if (var3 >= 1.0F) {
                this.fadeStartMs = -1L;
            } else {
                float var4 = 1.0F - Math.max(0.0F, var3);
                int var5 = Math.round(var4 * var4 * 255.0F);
                if (var5 > 0) {
                    var1.fill(0, 0, var1.guiWidth(), var1.guiHeight(), var5 << 24);
                }
            }
        }
    }
}
