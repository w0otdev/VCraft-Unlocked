package com.vcraft.reborn.mixin.client.interact;

import com.vcraft.reborn.client.interact.WorldFx;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.LavaFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(LavaFluid.class)
public abstract class LavaPopMixin {
    @Inject(method = "animateTick", at = @At("TAIL"))
    private void vcraft$lavaPop(Level var1, BlockPos var2, FluidState var3, RandomSource var4, CallbackInfo var5) {
        WorldFx.lavaTick(var1, var2, var3);
    }
}
