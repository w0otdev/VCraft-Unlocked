package com.vcraft.reborn.mixin.client.motion.popup;

import com.vcraft.reborn.client.motion.popup.ScreenPopups;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.HangingSignEditScreen;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({SignEditScreen.class, HangingSignEditScreen.class})
public abstract class SignBoardPopupMixin {
    @Inject(method = "extractSignBackground", at = @At("HEAD"))
    private void vcraft$springBoard(GuiGraphicsExtractor var1, CallbackInfo var2) {
        float var3 = ScreenPopups.springScale((Screen)this);
        if (var3 != 1.0F) {
            var1.pose().scale(var3, var3);
        }
    }

    @Inject(method = "getSignTextScale", at = @At("RETURN"), cancellable = true)
    private void vcraft$springText(CallbackInfoReturnable<Vector3fc> var1) {
        float var2 = ScreenPopups.springScale((Screen)this);
        if (var2 != 1.0F) {
            Vector3fc var3 = (Vector3fc)var1.getReturnValue();
            var1.setReturnValue(new Vector3f(var3.x() * var2, var3.y() * var2, var3.z() * var2));
        }
    }
}
