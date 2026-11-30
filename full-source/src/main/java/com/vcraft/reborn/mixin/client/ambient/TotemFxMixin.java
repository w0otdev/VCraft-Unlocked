package com.vcraft.reborn.mixin.client.ambient;

import com.llamalad7.mixinextras.sugar.Local;
import com.vcraft.reborn.client.ambient.AmbientFx;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ClientPacketListener.class)
public abstract class TotemFxMixin {
    @Inject(
        method = "handleEntityEvent",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/particle/ParticleEngine;createTrackingEmitter(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/particles/ParticleOptions;I)V",
            shift = Shift.AFTER
        )
    )
    private void vcraft$totem(ClientboundEntityEventPacket var1, CallbackInfo var2, @Local Entity var3) {
        if (var3 instanceof LivingEntity var4) {
            AmbientFx.totemUsed(var4);
        }
    }
}
