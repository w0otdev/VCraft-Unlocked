package com.vcraft.reborn.mixin.client.hud.rings;

import com.vcraft.reborn.client.hud.rings.EffectStartTracker;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ClientPacketListener.class)
public abstract class RingEffectPacketMixin {
    @Inject(
        method = "handleUpdateMobEffect",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V",
            shift = Shift.AFTER
        )
    )
    private void vcraft$trackEffectStart(ClientboundUpdateMobEffectPacket var1, CallbackInfo var2) {
        LocalPlayer var3 = Minecraft.getInstance().player;
        if (var3 != null && var1.getEntityId() == var3.getId()) {
            EffectStartTracker.onEffectUpdated(var1.getEffect(), var1.getEffectAmplifier(), var1.getEffectDurationTicks());
        }
    }

    @Inject(
        method = "handleRemoveMobEffect",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V",
            shift = Shift.AFTER
        )
    )
    private void vcraft$forgetEffectStart(ClientboundRemoveMobEffectPacket var1, CallbackInfo var2) {
        LocalPlayer var3 = Minecraft.getInstance().player;
        if (var3 != null && var1.entityId() == var3.getId()) {
            EffectStartTracker.onEffectRemoved(var1.effect());
        }
    }
}
