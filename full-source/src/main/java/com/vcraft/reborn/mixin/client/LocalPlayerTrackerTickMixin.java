package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.ArrowHitPlayerTracker;
import com.vcraft.reborn.client.ShieldDisableSparkTracker;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerTrackerTickMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void vcraft$tickTrackers(CallbackInfo var1) {
        Minecraft var2 = Minecraft.getInstance();
        ArrowHitPlayerTracker.onClientTick(var2);
        ShieldDisableSparkTracker.onLocalPlayerTick(var2);
    }
}
