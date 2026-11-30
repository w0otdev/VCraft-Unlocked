package com.vcraft.reborn.mixin.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.vcraft.reborn.client.render.ExplosionVisuals;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerExplosionMixin {
    @WrapWithCondition(
        method = "handleExplosion",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V")
    )
    private boolean vcraft$filterCentreBurst(
        ClientLevel var1, ParticleOptions var2, double var3, double var5, double var7, double var9, double var11, double var13
    ) {
        try {
            return ExplosionVisuals.keepCentreBurst(var2);
        } catch (Throwable var16) {
            return true;
        }
    }

    @Inject(method = "handleExplosion", at = @At("TAIL"))
    private void vcraft$onExplosion(ClientboundExplodePacket var1, CallbackInfo var2) {
        try {
            ExplosionVisuals.onExplosion(var1.center(), var1.radius(), var1.explosionParticle());
        } catch (Throwable var4) {
        }
    }
}
