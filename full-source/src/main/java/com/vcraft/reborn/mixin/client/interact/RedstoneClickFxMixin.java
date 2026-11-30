package com.vcraft.reborn.mixin.client.interact;

import com.vcraft.reborn.client.interact.WorldFx;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({RepeaterBlock.class, ComparatorBlock.class})
public abstract class RedstoneClickFxMixin {
    @Inject(method = "useWithoutItem", at = @At("RETURN"))
    private void vcraft$motes(BlockState var1, Level var2, BlockPos var3, Player var4, BlockHitResult var5, CallbackInfoReturnable<InteractionResult> var6) {
        if (var2.isClientSide() && ((InteractionResult)var6.getReturnValue()).consumesAction()) {
            WorldFx.redstoneClicked(var2, var3);
        }
    }
}
