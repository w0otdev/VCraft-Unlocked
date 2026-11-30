package com.vcraft.reborn.client.motion.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface WidgetPressAccess {
    boolean vcraft$pressHeld();

    void vcraft$setSinkWhileHeld(boolean var1);

    boolean vcraft$sinkWhileHeld();
}
