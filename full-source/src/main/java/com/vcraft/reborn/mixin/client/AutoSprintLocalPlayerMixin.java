package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.SprintResetTracker;
import com.vcraft.reborn.client.hud.widget.AutoSprintWidget;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(LocalPlayer.class)
public abstract class AutoSprintLocalPlayerMixin {
    @Shadow
    public ClientInput input;
    @Shadow
    @Final
    protected Minecraft minecraft;

    @Inject(
        method = "aiStep",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/tutorial/Tutorial;onInput(Lnet/minecraft/client/player/ClientInput;)V", shift = Shift.AFTER)
    )
    private void vcraft$autoSprint(CallbackInfo var1) {
        if (this == this.minecraft.player && this.minecraft.level != null && this.minecraft.gui.screen() == null) {
            if (AutoSprintWidget.isAutoSprintEnabled() && !SprintResetTracker.consumeAutoSprintSuppression()) {
                Input var2 = this.input.keyPresses;
                if (this.input.hasForwardImpulse() && !var2.shift() && !var2.backward()) {
                    this.input.keyPresses = new Input(var2.forward(), var2.backward(), var2.left(), var2.right(), var2.jump(), var2.shift(), true);
                }
            }
        }
    }
}
