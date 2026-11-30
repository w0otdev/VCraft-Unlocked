package com.vcraft.reborn.client.motion.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ThrownTumbleState {
    void vcraft$setTumble(int var1, boolean var2, float var3);

    int vcraft$tumbleEntityId();

    boolean vcraft$tumbleAnimated();

    float vcraft$tumblePartialTick();
}
