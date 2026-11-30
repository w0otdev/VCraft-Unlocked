package com.vcraft.reborn.mixin.client.interact;

import com.vcraft.reborn.client.interact.HeatFx;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.BlastFurnaceBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({BaseFireBlock.class, CampfireBlock.class, FurnaceBlock.class, BlastFurnaceBlock.class})
public abstract class HeatSourceAnimateMixin {
    @Inject(method = "animateTick", at = @At("TAIL"))
    private void vcraft$heatFx(BlockState var1, Level var2, BlockPos var3, RandomSource var4, CallbackInfo var5) {
        HeatFx.heatSourceTick(var1, var2, var3);
    }
}
