package com.vcraft.reborn.mixin.client.bubble;

import com.vcraft.reborn.client.bubble.BubblePops;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientLevelBarrelBubbleMixin {
    @Inject(method = "sendBlockUpdated", at = @At("HEAD"))
    private void vcraft$bubble$barrel(BlockPos var1, BlockState var2, BlockState var3, int var4, CallbackInfo var5) {
        if (var3.getBlock() instanceof BarrelBlock && var2.is(var3.getBlock())) {
            if (!var2.getValue(BarrelBlock.OPEN) && var3.getValue(BarrelBlock.OPEN)) {
                BubblePops.barrelOpened((ClientLevel)this, var1, var3.getValue(BarrelBlock.FACING));
            }
        }
    }
}
