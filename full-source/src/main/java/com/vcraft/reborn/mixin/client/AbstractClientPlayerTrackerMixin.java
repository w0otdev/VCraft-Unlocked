package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.ShieldDisableSparkTracker;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerTrackerMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void vcraft$trackPlayerCombatState(CallbackInfo var1) {
        AbstractClientPlayer var2 = (AbstractClientPlayer)this;
        ShieldDisableSparkTracker.onPlayerTick(var2);
    }
}
