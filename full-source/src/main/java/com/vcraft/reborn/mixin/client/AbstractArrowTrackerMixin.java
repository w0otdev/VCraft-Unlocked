package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.ArrowHitPlayerTracker;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(AbstractArrow.class)
public abstract class AbstractArrowTrackerMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void vcraft$trackArrowForHitEffects(CallbackInfo var1) {
        ArrowHitPlayerTracker.onArrowTick((AbstractArrow)this);
    }
}
