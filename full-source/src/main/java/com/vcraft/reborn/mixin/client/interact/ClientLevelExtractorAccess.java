package com.vcraft.reborn.mixin.client.interact;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.extract.LevelExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientLevel.class)
public interface ClientLevelExtractorAccess {
    @Accessor("levelExtractor")
    LevelExtractor vcraft$levelExtractor();
}
