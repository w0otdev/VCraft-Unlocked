package com.vcraft.reborn.client.flatproj.access;

import net.minecraft.client.renderer.item.ItemStackRenderState;

public interface FlatStateAccess {
    boolean vcraft$flat();

    void vcraft$setFlat(boolean var1);

    ItemStackRenderState vcraft$item();

    float vcraft$roll();

    void vcraft$setRoll(float var1);

    float vcraft$speed();

    void vcraft$setSpeed(float var1);

    float vcraft$yaw();

    float vcraft$pitch();

    void vcraft$setAngles(float var1, float var2);

    int vcraft$streakColor();

    void vcraft$setStreakColor(int var1);
}
