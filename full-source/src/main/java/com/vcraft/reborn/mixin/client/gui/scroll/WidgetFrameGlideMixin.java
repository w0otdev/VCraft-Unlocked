package com.vcraft.reborn.mixin.client.gui.scroll;

import com.vcraft.reborn.client.gui.scroll.ListGlide;
import com.vcraft.reborn.client.gui.scroll.ScrollAreaDuck;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(AbstractWidget.class)
public abstract class WidgetFrameGlideMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void vcraft$advanceScrollGlide(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        WidgetFrameGlideMixin var7 = this;
        AbstractScrollArea var6;
        if (var7 instanceof AbstractScrollArea && (var6 = (AbstractScrollArea)var7) instanceof ScrollAreaDuck) {
            ScrollAreaDuck var8 = (ScrollAreaDuck)var6;
            ListGlide.advance(var6, var8.vcraft$listGlide());
        }
    }
}
