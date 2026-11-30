package com.vcraft.reborn.mixin.client.gui.scroll;

import com.vcraft.reborn.client.gui.scroll.SwitcherGlide;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(targets = "net.minecraft.client.gui.screens.debug.GameModeSwitcherScreen$GameModeSlot")
public abstract class SwitcherSlotGlideMixin {
    @Inject(method = "extractSelection", at = @At("HEAD"), cancellable = true)
    private void vcraft$reportSelection(GuiGraphicsExtractor var1, CallbackInfo var2) {
        if (SwitcherGlide.active()) {
            AbstractWidget var3 = (AbstractWidget)this;
            SwitcherGlide.select(var3.getX(), var3.getY());
            var2.cancel();
        }
    }
}
