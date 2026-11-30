package com.vcraft.reborn.mixin.client.interact;

import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LevelExtractor.class)
public interface LevelExtractorDirtyInvoker {
    @Invoker("setBlockDirty")
    void vcraft$setBlockDirty(BlockPos var1, boolean var2);
}
