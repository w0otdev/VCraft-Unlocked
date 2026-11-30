package com.vcraft.reborn.mixin.client.gui.scroll;

import com.vcraft.reborn.client.gui.scroll.SwitcherGlide;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.debug.GameModeSwitcherScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(GameModeSwitcherScreen.class)
public abstract class SwitcherFrameGlideMixin {
    @Shadow
    @Final
    private static Identifier SELECTION_SPRITE;

    @Inject(method = "init", at = @At("RETURN"))
    private void vcraft$snapSwitcherFrame(CallbackInfo var1) {
        SwitcherGlide.opened();
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void vcraft$drawSwitcherFrame(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        if (SwitcherGlide.active()) {
            SwitcherGlide.draw(var1, SELECTION_SPRITE);
        }
    }
}
