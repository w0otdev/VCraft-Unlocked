package com.vcraft.reborn.client.rendering.access;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface HitFlashAccess {
    long vcraft$hitFlashStart();

    void vcraft$setHitFlashStart(long var1);

    boolean vcraft$hitFlashSuppressing();

    void vcraft$setHitFlashSuppressing(boolean var1);
}
