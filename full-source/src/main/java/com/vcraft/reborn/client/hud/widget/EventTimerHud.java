package com.vcraft.reborn.client.hud.widget;

import com.vcraft.reborn.client.hud.manager.HudWidget;
import com.vcraft.reborn.client.hud.util.BedWarsHudUtil;
import com.vcraft.reborn.client.hud.util.HudDraw;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public final class EventTimerHud extends HudWidget {
    private EventTimerHud.Event event;
    private String time;

    public EventTimerHud() {
        super("event_timer", "Event Timer");
        this.fallbackLayout(0.5F, 0.1F, null, false);
    }

    @Override
    public void tick() {
        this.event = null;
        this.time = null;

        for (BedWarsHudUtil.SidebarLine var2 : BedWarsHudUtil.sidebar(mc())) {
            EventTimerHud.Event var4 = EventTimerHud.Event.find(var2.normalized());
            String var3;
            if (var4 != null && (var3 = BedWarsHudUtil.findTimer(var2.normalized())) != null) {
                this.event = var4;
                this.time = var3;
                return;
            }
        }
    }

    private boolean active() {
        return this.event != null && this.time != null;
    }

    @Override
    public int getWidth() {
        return HudDraw.iconPillWidth(mc().font, this.active() ? this.time : "0:00");
    }

    @Override
    public int getHeight() {
        return 13;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        if (this.active()) {
            this.draw(var1, this.event, this.time);
        }
    }

    @Override
    public void extractEditorRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        if (this.active()) {
            this.draw(var1, this.event, this.time);
        } else {
            this.draw(var1, EventTimerHud.Event.DIAMOND, "0:00");
        }
    }

    private void draw(GuiGraphicsExtractor var1, EventTimerHud.Event var2, String var3) {
        HudDraw.iconPill(var1, mc().font, this.config(), var2.icon, var3, 0xFF000000 | var2.color);
    }

    enum Event {
        DIAMOND("hud/bedwars/diamond.png", 5636095, "diamond", "kim cuong"),
        EMERALD("hud/bedwars/emerald.png", 5635925, "emerald", "ngoc luc bao"),
        BED_DESTROY("hud/bedwars/beddes.png", 16733525, "bed destroy", "pha giuong"),
        DEATHMATCH("hud/bedwars/dragon.png", 11163135, "deathmatch", "tu chien"),
        END("hud/bedwars/x.png", 16733525, "game end", "ket thuc");

        final Identifier icon;
        final int color;
        final String[] keywords;

        Event(String nullxx, int nullxxx, String... nullxxxx) {
            this.icon = HudDraw.texture(nullxx);
            this.color = nullxxx;
            this.keywords = nullxxxx;
        }

        static EventTimerHud.Event find(String var0) {
            for (EventTimerHud.Event var4 : values()) {
                for (String var8 : var4.keywords) {
                    if (var0.contains(var8)) {
                        return var4;
                    }
                }
            }

            return null;
        }
    }
}
