package com.vcraft.reborn.client.gui.living;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public interface LivingScreenAccess {
    LivingScreenState vcraft$livingState();

    void vcraft$livingDiscard();

    @Nullable
    Slot vcraft$livingHoveredSlot();

    int vcraft$livingLeft();

    int vcraft$livingTop();

    int vcraft$livingWidth();

    int vcraft$livingHeight();

    boolean vcraft$livingSpreading();
}
