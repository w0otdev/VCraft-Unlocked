package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.combat.KillTracker;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ClientPacketListener.class)
public class KillDamageTrackerMixin {
    @Inject(method = "handleDamageEvent", at = @At("TAIL"))
    private void vcraft$trackPlayerDamage(ClientboundDamageEventPacket var1, CallbackInfo var2) {
        KillTracker.onDamage(var1.entityId(), var1.sourceCauseId(), var1.sourceDirectId());
    }
}
