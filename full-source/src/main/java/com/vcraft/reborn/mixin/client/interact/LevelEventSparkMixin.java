package com.vcraft.reborn.mixin.client.interact;

import com.vcraft.reborn.client.interact.HeatFx;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.LevelEventHandler;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(LevelEventHandler.class)
public abstract class LevelEventSparkMixin {
    @Inject(method = "levelEvent", at = @At("HEAD"))
    private void vcraft$sparks(int var1, BlockPos var2, int var3, CallbackInfo var4) {
        if (var1 == 1030 || var1 == 1042) {
            HeatFx.levelEvent(var1, var2);
        }
    }
}
