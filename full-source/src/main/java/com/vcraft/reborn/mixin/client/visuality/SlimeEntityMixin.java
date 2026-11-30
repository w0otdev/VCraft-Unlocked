package com.vcraft.reborn.mixin.client.visuality;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.visuality.VisualityClient;
import com.vcraft.reborn.client.visuality.registry.VisualityParticles;
import com.vcraft.reborn.client.visuality.util.ParticleUtils;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractCubeMob.class)
public abstract class SlimeEntityMixin extends AgeableMob {
    @Shadow
    @Final
    protected static EntityDataAccessor<Integer> ID_SIZE;

    protected SlimeEntityMixin(EntityType<? extends AgeableMob> var1, Level var2) {
        super(var1, var2);
    }

    @WrapOperation(
        method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V")
    )
    private void vcraft$visuality$addParticle(
        Level var1, ParticleOptions var2, double var3, double var5, double var7, double var9, double var11, double var13, Operation<Void> var15
    ) {
        if (var1.isClientSide() && this.getType().equals(EntityTypes.SLIME) && VisualityClient.slimeBlobs()) {
            this.vcraft$visuality$spawnSlimeParticle(var3, var5, var7);
        } else {
            var15.call(var1, var2, var3, var5, var7, var9, var11, var13);
        }
    }

    @Unique
    private void vcraft$visuality$spawnSlimeParticle(double var1, double var3, double var5) {
        int var7 = this.getEntityData().get(ID_SIZE);
        if (var7 == 1) {
            ParticleUtils.add(this.level(), VisualityParticles.SMALL_SLIME_BLOB, var1, var3, var5, VisualityClient.CONFIG.slimeColor, 1.0);
        } else if (var7 == 2) {
            ParticleUtils.add(this.level(), VisualityParticles.MEDIUM_SLIME_BLOB, var1, var3, var5, VisualityClient.CONFIG.slimeColor, 1.0);
        } else {
            ParticleUtils.add(this.level(), VisualityParticles.BIG_SLIME_BLOB, var1, var3, var5, VisualityClient.CONFIG.slimeColor, 2.0);
        }
    }
}
