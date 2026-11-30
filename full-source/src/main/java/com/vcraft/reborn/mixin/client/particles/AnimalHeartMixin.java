package com.vcraft.reborn.mixin.client.particles;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.particles.entity.AnimalHeart;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(Animal.class)
public abstract class AnimalHeartMixin {
    @WrapOperation(
        method = {"aiStep", "handleEntityEvent"},
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V")
    )
    private void vcraft$heart(
        Level var1, ParticleOptions var2, double var3, double var5, double var7, double var9, double var11, double var13, Operation<Void> var15
    ) {
        if (!AnimalHeart.replaceVanilla(var1, var2, var3, var5, var7, var9, var11, var13)) {
            var15.call(var1, var2, var3, var5, var7, var9, var11, var13);
        }
    }
}
