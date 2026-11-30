package com.vcraft.reborn.mixin.client.interact.sodium;

import com.vcraft.reborn.client.interact.place.HiddenBlocks;
import net.caffeinemc.mods.sodium.client.render.model.AbstractBlockRenderContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(value = AbstractBlockRenderContext.class, remap = false)
public abstract class SodiumFaceCullMixin {
    @Shadow
    protected BlockPos pos;

    @Inject(method = "shouldDrawSide", require = 0, at = @At("HEAD"), cancellable = true)
    private void vcraft$drawTowardHidden(Direction var1, CallbackInfoReturnable<Boolean> var2) {
        if (HiddenBlocks.isHidden(this.pos.getX() + var1.getStepX(), this.pos.getY() + var1.getStepY(), this.pos.getZ() + var1.getStepZ())) {
            var2.setReturnValue(true);
        }
    }
}
