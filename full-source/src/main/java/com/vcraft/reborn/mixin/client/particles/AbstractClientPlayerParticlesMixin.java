package com.vcraft.reborn.mixin.client.particles;

import com.vcraft.reborn.client.particles.combat.LungeTrail;
import com.vcraft.reborn.client.particles.entity.GoldenAppleAura;
import com.vcraft.reborn.client.particles.entity.JumpBoost;
import com.vcraft.reborn.client.particles.player.PlayerDust;
import com.vcraft.reborn.client.particles.projectile.ChannelingTrident;
import com.vcraft.reborn.client.particles.world.PotionDrinkRing;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerParticlesMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void vcraft$particleTick(CallbackInfo var1) {
        AbstractClientPlayer var2 = (AbstractClientPlayer)this;
        PlayerDust.getInstance().tickPlayer(var2);
        JumpBoost.getInstance().tickPlayer(var2);
        GoldenAppleAura.getInstance().tickPlayer(var2);
        PotionDrinkRing.getInstance().tickPlayer(var2);
        ChannelingTrident.getInstance().tickHeldAuras(var2);
        LungeTrail.getInstance().onPlayerTick(var2);
    }
}
