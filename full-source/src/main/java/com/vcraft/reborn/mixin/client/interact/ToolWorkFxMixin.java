package com.vcraft.reborn.mixin.client.interact;

import com.vcraft.reborn.client.interact.WorldFx;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(BlockTransformer.class)
public abstract class ToolWorkFxMixin {
    @Unique
    private static BlockState vcraft$before;

    @Inject(method = "transformBlock", at = @At("HEAD"))
    private void vcraft$capture(UseOnContext var1, CallbackInfoReturnable<InteractionResult> var2) {
        ItemStack var3 = var1.getItemInHand();
        if (var1.getLevel().isClientSide() && (var3.is(ItemTags.HOES) || var3.is(ItemTags.SHOVELS))) {
            vcraft$before = var1.getLevel().getBlockState(var1.getClickedPos());
        }
    }

    @Inject(method = "transformBlock", at = @At("RETURN"))
    private void vcraft$clods(UseOnContext var1, CallbackInfoReturnable<InteractionResult> var2) {
        if (var1.getLevel().isClientSide()) {
            BlockState var3 = vcraft$before;
            vcraft$before = null;
            if (var3 != null && ((InteractionResult)var2.getReturnValue()).consumesAction()) {
                WorldFx.blockWorked(var1.getLevel(), var1.getClickedPos(), var3, var1.getClickLocation(), var1.getClickedFace());
            }
        }
    }
}
