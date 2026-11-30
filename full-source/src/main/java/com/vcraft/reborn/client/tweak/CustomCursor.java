package com.vcraft.reborn.client.tweak;

import com.vcraft.reborn.client.cursor.VCraftCursorManager;
import com.vcraft.reborn.client.cursor.VCraftSoftwareCursorRenderer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;

public final class CustomCursor {
    private static final CustomCursor INSTANCE = new CustomCursor();
    private boolean registered;

    private CustomCursor() {
    }

    public static CustomCursor getInstance() {
        return INSTANCE;
    }

    public void registerEvents() {
        if (!this.registered) {
            this.registered = true;
            ClientLifecycleEvents.CLIENT_STOPPING.register(var0 -> VCraftCursorManager.getInstance().close());
            VCraftSoftwareCursorRenderer.getInstance().registerEvents();
        }
    }
}
