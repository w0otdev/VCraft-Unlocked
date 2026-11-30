package com.vcraft.reborn.mixin.client;

import com.mojang.blaze3d.platform.cursor.CursorType;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.vcraft.reborn.client.cursor.VCraftCursorTypes;
import net.minecraft.client.gui.components.AbstractScrollArea;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(AbstractScrollArea.class)
public abstract class AbstractScrollAreaCursorMixin {
    @ModifyArg(
        method = "extractScrollbar",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;requestCursor(Lcom/mojang/blaze3d/platform/cursor/CursorType;)V")
    )
    private CursorType vcraft$keepScrollbarResizeCursor(CursorType var1) {
        return var1 == CursorTypes.RESIZE_NS ? VCraftCursorTypes.RESIZE_NS_HOLD : var1;
    }
}
