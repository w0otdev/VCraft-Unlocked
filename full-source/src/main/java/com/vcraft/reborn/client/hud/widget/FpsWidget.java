package com.vcraft.reborn.client.hud.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class FpsWidget extends TextPillWidget {
    private String cached;

    public FpsWidget() {
        super("fps", "FPS");
        this.fallbackLayout(0.01F, 0.01F, null, false);
    }

    @Override
    public void tick() {
        this.cached = mc().getFps() + " FPS";
    }

    @Override
    protected String text() {
        return this.cached != null ? this.cached : mc().getFps() + " FPS";
    }
}
