package com.vcraft.reborn.mixin.client.ambient;

import com.vcraft.reborn.client.ambient.AmbientFx;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ParticleUtils;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ParticleUtils.class)
public abstract class MaceSlamFxMixin {
    @Inject(method = "spawnSmashAttackParticles", at = @At("HEAD"))
    private static void vcraft$slam(LevelAccessor var0, BlockPos var1, int var2, CallbackInfo var3) {
        AmbientFx.maceSlam(var0, var1);
    }
}
