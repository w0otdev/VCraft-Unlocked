package com.vcraft.reborn.client.hud.widget;

import com.vcraft.reborn.client.hud.util.HudDraw;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public final class PingWidget extends TextPillWidget {
    private static final int UPDATE_TICKS = 40;
    private int ping;
    private String number = "0";
    private int ticks;

    public PingWidget() {
        super("ping", "Ping");
        this.fallbackLayout(0.01F, 0.2F, true, false);
    }

    @Override
    public void tick() {
        if (this.ticks++ % 40 == 0) {
            this.ping = readPing(mc());
            this.number = Integer.toString(this.ping);
        }
    }

    private static int readPing(Minecraft var0) {
        try {
            if (var0.getConnection() != null && var0.player != null) {
                PlayerInfo var1 = var0.getConnection().getPlayerInfo(var0.player.getUUID());
                return var1 == null ? 0 : Math.max(0, var1.getLatency());
            } else {
                return 0;
            }
        } catch (RuntimeException var2) {
            return 0;
        }
    }

    static int colorFor(int var0) {
        float var1 = 120.0F * (1.0F - Math.min(var0, 200) / 200.0F) / 360.0F;
        return 0xFF000000 | Mth.hsvToRgb(var1, 1.0F, 1.0F);
    }

    @Override
    protected String text() {
        return this.number + "ms";
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        Font var3 = mc().font;
        HudDraw.background(var1, this.config(), 0, 0, this.getWidth(), 12);
        byte var4 = 4;
        var1.text(var3, this.number, var4, 2, colorFor(this.ping), true);
        var1.text(var3, "ms", var4 + var3.width(this.number), 2, -1, true);
    }
}
