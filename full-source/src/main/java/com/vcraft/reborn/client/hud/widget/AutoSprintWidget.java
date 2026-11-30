package com.vcraft.reborn.client.hud.widget;

import com.vcraft.reborn.client.hud.manager.HudConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class AutoSprintWidget extends TextPillWidget {
    public static final String ID = "auto_sprint";

    public AutoSprintWidget() {
        super("auto_sprint", "Auto Sprint");
        this.fallbackLayout(0.01F, 0.1F, true, true);
    }

    public static boolean isAutoSprintEnabled() {
        HudConfig var0 = HudConfig.get();
        return var0.hudEnabled && var0.getWidget("auto_sprint").enabled;
    }

    @Override
    public boolean isVisible() {
        return super.isVisible() && mc().player != null;
    }

    @Override
    protected String text() {
        return this.config().autoSprintLabel();
    }
}
