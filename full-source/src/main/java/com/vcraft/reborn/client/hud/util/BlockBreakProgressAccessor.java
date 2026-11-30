package com.vcraft.reborn.client.hud.util;

import net.minecraft.core.BlockPos;

public interface BlockBreakProgressAccessor {
    BlockPos vcraft$getDestroyBlockPos();

    float vcraft$getDestroyProgress();
}
