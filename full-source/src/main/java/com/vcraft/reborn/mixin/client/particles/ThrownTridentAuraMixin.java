package com.vcraft.reborn.mixin.client.particles;

import com.vcraft.reborn.client.particles.projectile.ChannelingTrident;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ThrownTrident.class)
public abstract class ThrownTridentAuraMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void vcraft$auraTick(CallbackInfo var1) {
        ThrownTrident var2 = (ThrownTrident)this;
        if (var2.level().isClientSide()) {
            ChannelingTrident.getInstance().tickThrownTrident(var2);
        }
    }
}
