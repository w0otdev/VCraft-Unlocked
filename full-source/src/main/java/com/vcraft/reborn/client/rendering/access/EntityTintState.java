package com.vcraft.reborn.client.rendering.access;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface EntityTintState {
    float vcraft$hitProgress();

    void vcraft$setHitProgress(float var1);

    float vcraft$burnPulse();

    int vcraft$burnVariant();

    void vcraft$setBurn(float var1, int var2);
}
