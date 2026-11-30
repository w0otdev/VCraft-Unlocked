package com.vcraft.reborn.mixin.client.interact.sodium;

import com.vcraft.reborn.client.interact.place.HiddenBlocks;
import com.vcraft.reborn.client.util.LightmapUtil;
import net.caffeinemc.mods.sodium.client.model.light.data.LightDataAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.LightCoordsUtil.BrightnessGetter;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Environment(EnvType.CLIENT)
@Mixin(value = LightDataAccess.class, remap = false)
public abstract class SodiumHiddenLightMixin {
    @Redirect(
        method = "compute",
        require = 0,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/block/BlockAndTintGetter;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"
        )
    )
    private BlockState vcraft$hiddenIsAir(BlockAndTintGetter var1, BlockPos var2) {
        return HiddenBlocks.isHidden(var2) ? Blocks.AIR.defaultBlockState() : var1.getBlockState(var2);
    }

    @Redirect(
        method = "compute",
        require = 0,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/block/BlockAndTintGetter;getBrightness(Lnet/minecraft/world/level/LightLayer;Lnet/minecraft/core/BlockPos;)I"
        )
    )
    private int vcraft$hiddenTakesNeighbourLight(BlockAndTintGetter var1, LightLayer var2, BlockPos var3) {
        return HiddenBlocks.isHidden(var3) ? LightmapUtil.brightestNeighbour(var1, var2, var3) : var1.getBrightness(var2, var3);
    }

    @Redirect(
        method = "compute",
        require = 0,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/LightCoordsUtil;getLightCoords(Lnet/minecraft/util/LightCoordsUtil$BrightnessGetter;Lnet/minecraft/world/level/BlockAndLightGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I"
        )
    )
    private int vcraft$hiddenLightCoords(BrightnessGetter var1, BlockAndLightGetter var2, BlockState var3, BlockPos var4) {
        return HiddenBlocks.isHidden(var4)
            ? LightmapUtil.pack(LightmapUtil.brightestNeighbour(var2, LightLayer.BLOCK, var4), LightmapUtil.brightestNeighbour(var2, LightLayer.SKY, var4))
            : LightCoordsUtil.getLightCoords(var1, var2, var3, var4);
    }
}
