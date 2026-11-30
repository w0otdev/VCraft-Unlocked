package com.vcraft.reborn.mixin.client.visuality;

import com.vcraft.reborn.client.visuality.VisualityClient;
import com.vcraft.reborn.client.visuality.registry.VisualityParticles;
import com.vcraft.reborn.client.visuality.util.ParticleUtils;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Creeper.class)
public abstract class CreeperEntityMixin extends Monster {
    @Shadow
    @Final
    private static EntityDataAccessor<Boolean> DATA_IS_POWERED;

    protected CreeperEntityMixin(EntityType<? extends Monster> var1, Level var2) {
        super(var1, var2);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void vcraft$visuality$tick(CallbackInfo var1) {
        if (this.level().isClientSide()
            && this.isAlive()
            && this.getEntityData().get(DATA_IS_POWERED)
            && VisualityClient.chargedCreeperSparks()
            && ThreadLocalRandom.current().nextInt(20) == 0) {
            double var2 = ThreadLocalRandom.current().nextDouble(-1.0, 1.0);
            double var4 = ThreadLocalRandom.current().nextDouble();
            double var6 = ThreadLocalRandom.current().nextDouble(-1.0, 1.0);
            ParticleUtils.add(this.level(), VisualityParticles.CHARGE, this.getX() + var2, this.getY() + var4 + 1.0, this.getZ() + var6);
        }
    }
}
