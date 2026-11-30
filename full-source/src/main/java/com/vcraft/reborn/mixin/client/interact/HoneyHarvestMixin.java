package com.vcraft.reborn.mixin.client.interact;

import com.vcraft.reborn.client.interact.WorldFx;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(BeehiveBlock.class)
public abstract class HoneyHarvestMixin {
    @Unique
    private static boolean vcraft$bottling;

    @Inject(method = "useItemOn", at = @At("HEAD"))
    private void vcraft$before(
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
            vcraft$bottling = var1.is(Items.GLASS_BOTTLE) && var2.getValue(BeehiveBlock.HONEY_LEVEL) >= 5;
        }
    }

    @Inject(method = "useItemOn", at = @At("RETURN"))
    private void vcraft$after(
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
            if (vcraft$bottling && ((InteractionResult)var8.getReturnValue()).consumesAction()) {
                WorldFx.honeyHarvested(var3, var4, var7.getDirection());
            }

            vcraft$bottling = false;
        }
    }
}
