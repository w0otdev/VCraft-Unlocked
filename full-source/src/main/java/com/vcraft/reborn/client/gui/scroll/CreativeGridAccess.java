package com.vcraft.reborn.client.gui.scroll;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.inventory.Slot;

@Environment(EnvType.CLIENT)
public interface CreativeGridAccess {
    CreativeGlide.State vcraft$creativeGlide();

    boolean vcraft$isGridSlot(Slot var1);
}
