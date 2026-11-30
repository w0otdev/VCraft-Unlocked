package com.vcraft.reborn.client.gui.living;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

@Environment(EnvType.CLIENT)
public interface CreativeSlotView {
    CreativeSlotView PLAIN = new CreativeSlotView() {};

    default float drawnOffsetY(AbstractContainerScreen<?> var1, Slot var2) {
        return 0.0F;
    }

    default boolean looksHovered(AbstractContainerScreen<?> var1, Slot var2, boolean var3) {
        return var3;
    }

    default int shownItemIndex(AbstractContainerScreen<?> var1, Slot var2) {
        return -1;
    }
}
