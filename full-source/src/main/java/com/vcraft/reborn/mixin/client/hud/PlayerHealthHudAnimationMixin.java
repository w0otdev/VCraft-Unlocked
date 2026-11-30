package com.vcraft.reborn.mixin.client.hud;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(Hud.class)
public class PlayerHealthHudAnimationMixin {
    @WrapOperation(
        method = "extractPlayerHealth",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;extractHearts(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;IIIIFIIIZ)V"
        )
    )
    private void vcraft$keepPlayerHeartsAnchored(
        Hud var1,
        GuiGraphicsExtractor var2,
        Player var3,
        int var4,
        int var5,
        int var6,
        int var7,
        float var8,
        int var9,
        int var10,
        int var11,
        boolean var12,
        Operation<Void> var13
    ) {
        var13.call(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12);
    }
}
