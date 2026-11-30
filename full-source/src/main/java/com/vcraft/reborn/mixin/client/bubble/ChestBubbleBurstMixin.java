package com.vcraft.reborn.mixin.client.bubble;

import com.vcraft.reborn.client.bubble.BubblePops;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChestBlockEntity.class)
public abstract class ChestBubbleBurstMixin {
    @Unique
    private boolean vcraft$lidOpen;

    @Inject(method = "triggerEvent", at = @At("HEAD"))
    private void vcraft$bubble$lidEvent(int var1, int var2, CallbackInfoReturnable<Boolean> var3) {
        if (var1 == 1) {
            boolean var4 = var2 > 0;
            boolean var5 = this.vcraft$lidOpen;
            this.vcraft$lidOpen = var4;
            if (var4 && !var5) {
                ChestBlockEntity var6 = (ChestBlockEntity)this;
                Level var7 = var6.getLevel();
                if (var7 != null && var7.isClientSide()) {
                    BubblePops.chestOpened(var7, var6.getBlockPos(), var6.getBlockState());
                }
            }
        }
    }
}
