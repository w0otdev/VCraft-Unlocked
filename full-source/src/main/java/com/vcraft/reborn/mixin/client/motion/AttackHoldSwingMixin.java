package com.vcraft.reborn.mixin.client.motion;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(Minecraft.class)
public abstract class AttackHoldSwingMixin {
    @Inject(method = "handleKeybinds", at = @At("TAIL"))
    private void vcraft$swingWhileUsing(CallbackInfo var1) {
        Minecraft var2 = (Minecraft)this;
        LocalPlayer var3 = var2.player;
        if (var3 != null && var2.gui.screen() == null && var2.mouseHandler.isMouseGrabbed()) {
            if (var2.options.keyAttack.isDown() && var3.isUsingItem() && var3.getUseItemRemainingTicks() > 0 && var2.hitResult != null) {
                var3.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
            }
        }
    }
}
