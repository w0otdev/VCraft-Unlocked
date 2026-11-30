package com.vcraft.reborn.mixin.client.interact;

import com.vcraft.reborn.client.interact.place.PlaceAnimator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(BlockItem.class)
public abstract class BlockItemPlaceFxMixin {
    @Inject(method = "place", at = @At("RETURN"))
    private void vcraft$animatePlacement(BlockPlaceContext var1, CallbackInfoReturnable<InteractionResult> var2) {
        if (var1.getLevel() instanceof ClientLevel var4) {
            if (((InteractionResult)var2.getReturnValue()).consumesAction()) {
                BlockPos var5 = var1.getClickedPos();
                BlockState var6 = var4.getBlockState(var5);
                if (var6.getBlock() == ((BlockItem)this).getBlock()) {
                    PlaceAnimator.placed(var4, var5, var6, var1.getClickedFace());
                }
            }
        }
    }
}
