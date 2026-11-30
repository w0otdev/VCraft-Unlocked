package com.vcraft.reborn.mixin.client.particles;

import com.vcraft.reborn.client.particles.combat.LungeTrail;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeLungeMixin {
    @Inject(method = "piercingAttack", at = @At("TAIL"))
    private void vcraft$piercingAttack(SwingAnimation var1, PiercingWeapon var2, CallbackInfo var3) {
        Minecraft var4 = Minecraft.getInstance();
        if (var4.player != null) {
            LungeTrail.getInstance().onLocalPiercingAttack(var4.player);
        }
    }
}
