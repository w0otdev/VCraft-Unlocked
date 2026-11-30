package com.vcraft.reborn.mixin.client.interact;

import com.vcraft.reborn.client.ambient.BlockAmbience;
import com.vcraft.reborn.client.ambient.BlockChangeFx;
import com.vcraft.reborn.client.interact.BlockFx;
import com.vcraft.reborn.client.interact.WorldFx;
import com.vcraft.reborn.client.interact.place.PlaceAnimator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ClientLevel.class)
public abstract class ClientLevelBlockFxMixin {
    @Inject(method = "addDestroyBlockEffect", at = @At("HEAD"), cancellable = true)
    private void vcraft$blockDebris(BlockPos var1, BlockState var2, CallbackInfo var3) {
        if (BlockFx.onBlockDestroyed((ClientLevel)this, var1, var2)) {
            var3.cancel();
        }
    }

    @Inject(method = "sendBlockUpdated", at = @At("HEAD"))
    private void vcraft$blockSwapped(BlockPos var1, BlockState var2, BlockState var3, int var4, CallbackInfo var5) {
        PlaceAnimator.blockChanged((ClientLevel)this, var1, var2, var3);
        BlockChangeFx.changed((ClientLevel)this, var1, var2, var3);
    }

    @Inject(method = "doAnimateTick", at = @At("TAIL"))
    private void vcraft$ambientSample(int var1, int var2, int var3, int var4, RandomSource var5, Block var6, MutableBlockPos var7, CallbackInfo var8) {
        ClientLevel var9 = (ClientLevel)this;
        BlockState var10 = var9.getBlockState(var7);
        WorldFx.ambientSample(var9, var7, var10);
        BlockAmbience.sample(var9, var7, var10);
    }

    @Inject(method = "addBreakingParticles", at = @At("TAIL"))
    private void vcraft$miningChips(BlockPos var1, Direction var2, BlockState var3, CallbackInfo var4) {
        BlockFx.onBlockCracked((ClientLevel)this, var1, var2);
    }
}
