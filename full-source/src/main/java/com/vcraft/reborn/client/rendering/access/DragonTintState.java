package com.vcraft.reborn.client.rendering.access;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface DragonTintState {
    float vcraft$hitProgress();

    void vcraft$setHitProgress(float var1);
}
