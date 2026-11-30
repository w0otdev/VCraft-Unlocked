package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.combat.KillTracker;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(LivingEntity.class)
public class LivingEntityKillMixin {
    @Inject(method = "handleEntityEvent", at = @At("HEAD"))
    private void vcraft$onDeath(byte var1, CallbackInfo var2) {
        if (var1 == 3) {
            KillTracker.onDeath((LivingEntity)this);
        }
    }
}
