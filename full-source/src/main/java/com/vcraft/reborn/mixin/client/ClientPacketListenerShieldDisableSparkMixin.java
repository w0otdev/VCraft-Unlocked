package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.ShieldDisableSparkTracker;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerShieldDisableSparkMixin {
    @Inject(
        method = "handleSoundEvent",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V",
            shift = Shift.AFTER
        )
    )
    private void vcraft$trackShieldBreakSound(ClientboundSoundPacket var1, CallbackInfo var2) {
        if (var1.getSound().getRegisteredName().toLowerCase().contains("shield.break")) {
            ShieldDisableSparkTracker.handleShieldBreakSound(var1.getX(), var1.getY(), var1.getZ());
        }
    }
}
