package com.vcraft.reborn.client.gui.scroll;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class HotbarGlide {
    public static final int SLOTS = 9;
    public static final int STEP = 20;
    public static final int BAR_WIDTH = 182;
    public static final int FRAME_LAP = 184;
    public static final int BAR_LAP = 183;
    public static final int MIDDLE_SLOT = 4;
    private static final Glide POSITION = new Glide();
    private static boolean primed;
    private static int lastSelected = -1;
    private static int wheelFrom = -1;
    private static double shown;

    private HotbarGlide() {
    }

    public static boolean active() {
        return ScrollSettings.hotbarActive();
    }

    public static void beforeWheel(int var0) {
        wheelFrom = var0;
    }

    public static void afterWheel(int var0) {
        int var1 = wheelFrom;
        wheelFrom = -1;
        if (var1 >= 0 && var0 >= 0 && var0 != var1 && primed && active() && ScrollSettings.hotbarWrap) {
            int var2 = var0 - var1;
            int var3 = Math.floorMod(var2 + 4, 9) - 4;
            if (Math.abs(var3) < Math.abs(var2)) {
                POSITION.aim(POSITION.target() + var3);
                lastSelected = var0;
            }
        }
    }

    public static void frame(int var0) {
        if (!active()) {
            primed = false;
            shown = var0;
        } else {
            if (!primed) {
                POSITION.jump(var0);
                lastSelected = var0;
                primed = true;
            }

            if (var0 != lastSelected) {
                double var1 = Math.floor(POSITION.target() / 9.0) * 9.0;
                POSITION.aim(var1 + var0);
                lastSelected = var0;
            }

            double var3 = POSITION.update(0.2F, PixelGrid.epsilon() / 20.0);
            if (POSITION.settled() && (var3 < 0.0 || var3 >= 9.0)) {
                POSITION.jump(Math.floorMod(Math.round(var3), 9));
                var3 = POSITION.value();
            }

            shown = var3;
        }
    }

    private static double lapPosition() {
        return shown - Math.floor(shown / 9.0) * 9.0;
    }

    public static float frameOffset() {
        double var0 = lapPosition();
        double var2 = var0 <= 8.0 ? var0 * 20.0 : 160.0 + (var0 - 8.0) * 24.0;
        return (float)var2;
    }

    public static boolean crossing() {
        return lapPosition() > 8.0;
    }

    public static float barShift() {
        double var0 = lapPosition();
        double var2 = var0 <= 8.0 ? var0 * 20.0 : 160.0 + (var0 - 8.0) * 23.0;
        return (float)(80.0 - var2);
    }

    public static boolean centred() {
        return active() && ScrollSettings.hotbarCentred;
    }
}
