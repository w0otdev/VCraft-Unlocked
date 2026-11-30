package com.vcraft.reborn.mixin.client;

import com.mojang.blaze3d.platform.cursor.CursorType;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.vcraft.reborn.client.cursor.VCraftCursorTypes;
import net.minecraft.client.gui.components.AbstractSliderButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(AbstractSliderButton.class)
public abstract class AbstractSliderButtonCursorMixin {
    @Shadow
    private boolean dragging;

    @ModifyArg(
        method = "handleCursor",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;requestCursor(Lcom/mojang/blaze3d/platform/cursor/CursorType;)V")
    )
    private CursorType vcraft$useHeldResizeCursor(CursorType var1) {
        return this.dragging && var1 == CursorTypes.RESIZE_EW ? VCraftCursorTypes.RESIZE_EW_HOLD : var1;
    }
}
