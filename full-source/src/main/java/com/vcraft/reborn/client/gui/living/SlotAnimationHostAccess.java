package com.vcraft.reborn.client.gui.living;

import com.vcraft.reborn.client.motion.slot.ContainerSlotMotion;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface SlotAnimationHostAccess {
    ContainerSlotMotion vcraft$slotAnimations();
}
