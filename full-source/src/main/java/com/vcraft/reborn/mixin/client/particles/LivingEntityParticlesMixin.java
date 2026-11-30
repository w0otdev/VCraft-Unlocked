package com.vcraft.reborn.mixin.client.particles;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.particles.armor.ArmorProtectionSparkle;
import com.vcraft.reborn.client.particles.entity.CreeperCharge;
import com.vcraft.reborn.client.performance.Config;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(LivingEntity.class)
public abstract class LivingEntityParticlesMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void vcraft$particleTick(CallbackInfo var1) {
        LivingEntity var2 = (LivingEntity)this;
        if (var2.level().isClientSide()) {
            ArmorProtectionSparkle.getInstance().tickLivingEntity(var2);
            if (var2 instanceof Creeper var3) {
                CreeperCharge.getInstance().onCreeperTick(var3);
            }
        }
    }

    @WrapOperation(
        method = "tickEffects",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V")
    )
    private void vcraft$filterOwnEffectParticle(
        Level var1, ParticleOptions var2, double var3, double var5, double var7, double var9, double var11, double var13, Operation<Void> var15
    ) {
        Minecraft var16 = Minecraft.getInstance();
        if (this == var16.player && var1.isClientSide() && !var16.gameRenderer.mainCamera().isDetached()) {
            Config.get();
            if (Config.particleEffectEnabled("effect_particle_tweaks")) {
                return;
            }
        }

        var15.call(var1, var2, var3, var5, var7, var9, var11, var13);
    }
}
