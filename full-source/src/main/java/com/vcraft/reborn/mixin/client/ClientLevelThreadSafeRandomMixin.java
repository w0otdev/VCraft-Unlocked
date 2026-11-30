package com.vcraft.reborn.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.WritableLevelData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(Level.class)
public abstract class ClientLevelThreadSafeRandomMixin {
    @Shadow
    @Final
    @Mutable
    protected RandomSource random;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void vcraft$useThreadSafeRandom(
        WritableLevelData var1,
        ResourceKey<Level> var2,
        RegistryAccess var3,
        Holder<DimensionType> var4,
        boolean var5,
        boolean var6,
        long var7,
        int var9,
        CallbackInfo var10
    ) {
        if (var5) {
            this.random = RandomSource.createThreadSafe();
        }
    }
}
