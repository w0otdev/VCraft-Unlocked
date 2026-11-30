package com.vcraft.reborn.mixin.client.interact;

import com.vcraft.reborn.client.interact.HeatFx;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(TntBlock.class)
public abstract class TntIgniteFxMixin {
    @Unique
    private static int vcraft$lighter;

    @Inject(method = "useItemOn", at = @At("HEAD"))
    private void vcraft$rememberLighter(
        ItemStack var1,
        BlockState var2,
        Level var3,
        BlockPos var4,
        Player var5,
        InteractionHand var6,
        BlockHitResult var7,
        CallbackInfoReturnable<InteractionResult> var8
    ) {
        if (var3.isClientSide()) {
            vcraft$lighter = var1.is(Items.FLINT_AND_STEEL) ? 1 : (var1.is(Items.FIRE_CHARGE) ? 2 : 0);
        }
    }

    @Inject(method = "useItemOn", at = @At("RETURN"))
    private void vcraft$igniteFx(
        ItemStack var1,
        BlockState var2,
        Level var3,
        BlockPos var4,
        Player var5,
        InteractionHand var6,
        BlockHitResult var7,
        CallbackInfoReturnable<InteractionResult> var8
    ) {
        if (var3.isClientSide()) {
            int var9 = vcraft$lighter;
            vcraft$lighter = 0;
            if (var9 != 0 && ((InteractionResult)var8.getReturnValue()).consumesAction()) {
                HeatFx.fireStarted(var3, var7.getLocation(), var7.getDirection(), var9 == 2);
            }
        }
    }
}
