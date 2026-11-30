package com.vcraft.reborn.mixin.client.interact;

import com.vcraft.reborn.client.interact.WorldFx;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(BucketItem.class)
public abstract class BucketEmptyFxMixin {
    @Inject(method = "playEmptySound", at = @At("HEAD"))
    private void vcraft$splash(LivingEntity var1, LevelAccessor var2, BlockPos var3, CallbackInfo var4) {
        if (var2 instanceof Level var5) {
            WorldFx.bucketEmptied(var5, var3, ((BucketItem)this).getContent());
        }
    }
}
