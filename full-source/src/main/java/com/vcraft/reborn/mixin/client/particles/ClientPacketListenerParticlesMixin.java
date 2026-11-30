package com.vcraft.reborn.mixin.client.particles;

import com.vcraft.reborn.client.particles.combat.LungeTrail;
import com.vcraft.reborn.client.particles.projectile.SplashPotionSplat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundSwingAnimationPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerParticlesMixin {
    @Shadow
    private ClientLevel level;

    @Inject(method = "handleSwingAnimation", at = @At("TAIL"))
    private void vcraft$swing(ClientboundSwingAnimationPacket var1, CallbackInfo var2) {
        if (this.level != null && var1.hand() == InteractionHand.MAIN_HAND) {
            if (this.level.getEntity(var1.entityId()) instanceof Player var4) {
                LungeTrail.getInstance().onRemoteSwing(var4);
            }
        }
    }

    @Inject(method = "handleLevelEvent", at = @At("TAIL"))
    private void vcraft$levelEvent(ClientboundLevelEventPacket var1, CallbackInfo var2) {
        int var3 = var1.getType();
        if (this.level != null && (var3 == 2002 || var3 == 2007)) {
            SplashPotionSplat.getInstance().onPotionSplash(this.level, var1.getPos(), var1.getData());
        }
    }
}
