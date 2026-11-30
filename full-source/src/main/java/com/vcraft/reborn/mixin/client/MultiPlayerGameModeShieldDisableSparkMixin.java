package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.ShieldDisableSparkTracker;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeShieldDisableSparkMixin {
    @Inject(method = "attack", at = @At("HEAD"))
    private void vcraft$trackShieldDisableAttack(Player var1, Entity var2, CallbackInfo var3) {
        if (var2 instanceof Player var4) {
            ShieldDisableSparkTracker.handleAttack(var4);
        }
    }
}
