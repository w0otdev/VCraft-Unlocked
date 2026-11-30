package com.vcraft.reborn.mixin.client.hud.feed;

import com.vcraft.reborn.client.hud.feed.PickupEvents;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ClientPacketListener.class)
public abstract class FeedTakeItemPacketMixin {
    @Shadow
    private ClientLevel level;

    @Shadow
    protected abstract void handleTakeItemEntity(ClientboundTakeItemEntityPacket var1);

    @Inject(
        method = "handleTakeItemEntity",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V",
            shift = Shift.AFTER
        )
    )
    private void vcraft$firePickupEvent(ClientboundTakeItemEntityPacket var1, CallbackInfo var2) {
        ClientLevel var3 = this.level;
        if (var3 != null) {
            if (var3.getEntity(var1.getPlayerId()) instanceof LocalPlayer) {
                Entity var4 = var3.getEntity(var1.getItemId());
                if (var4 != null) {
                    PickupEvents.fire(var3, var4, var1.getAmount());
                }
            }
        }
    }
}
