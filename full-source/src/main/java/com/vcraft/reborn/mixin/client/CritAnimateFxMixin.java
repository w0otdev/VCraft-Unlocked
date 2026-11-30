package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.particles.combat.HitSparks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ClientPacketListener.class)
public abstract class CritAnimateFxMixin {
    @Shadow
    private ClientLevel level;

    @Inject(method = "handleAnimate", at = @At("HEAD"), cancellable = true)
    private void vcraft$critSparks(ClientboundAnimatePacket var1, CallbackInfo var2) {
        try {
            if (!Minecraft.getInstance().isSameThread() || this.level == null) {
                return;
            }

            if (var1.getAction() != 1 || !HitSparks.enabled()) {
                return;
            }

            Entity var3 = this.level.getEntity(var1.getId());
            if (var3 == null) {
                return;
            }

            HitSparks.meleeCrit(var3);
            var2.cancel();
        } catch (Throwable var4) {
        }
    }
}
