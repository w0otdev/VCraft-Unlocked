package com.vcraft.reborn.client.motion.popup;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface RecipeBookComponentAccess {
    void vcraft$forceVisible(boolean var1);

    void vcraft$hidePageOverlay();
}
