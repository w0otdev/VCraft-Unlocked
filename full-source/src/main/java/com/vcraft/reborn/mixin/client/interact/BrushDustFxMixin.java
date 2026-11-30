package com.vcraft.reborn.mixin.client.interact;

import com.vcraft.reborn.client.interact.WorldFx;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(BrushItem.class)
public abstract class BrushDustFxMixin {
    @Inject(method = "spawnDustParticles", at = @At("HEAD"))
    private void vcraft$dust(Level var1, BlockHitResult var2, BlockState var3, Vec3 var4, HumanoidArm var5, CallbackInfo var6) {
        WorldFx.brushed(var1, var2.getBlockPos(), var3, var2.getLocation(), var2.getDirection());
    }
}
