package com.vcraft.reborn.mixin.client.interact.sodium;

import com.vcraft.reborn.client.interact.place.HiddenBlocks;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderMeshingTask;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Environment(EnvType.CLIENT)
@Mixin(value = ChunkBuilderMeshingTask.class, remap = false)
public abstract class SodiumMeshHideMixin {
    @Redirect(
        method = "execute",
        require = 0,
        at = @At(
            value = "INVOKE",
            target = "Lnet/caffeinemc/mods/sodium/client/world/LevelSlice;getBlockState(III)Lnet/minecraft/world/level/block/state/BlockState;"
        )
    )
    private BlockState vcraft$skipHidden(LevelSlice var1, int var2, int var3, int var4) {
        return HiddenBlocks.isHidden(var2, var3, var4) ? Blocks.AIR.defaultBlockState() : var1.getBlockState(var2, var3, var4);
    }
}
