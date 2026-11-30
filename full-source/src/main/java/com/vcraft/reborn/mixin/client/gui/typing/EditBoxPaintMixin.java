package com.vcraft.reborn.mixin.client.gui.typing;

import com.vcraft.reborn.client.gui.typing.FieldPainter;
import com.vcraft.reborn.client.gui.typing.FieldState;
import com.vcraft.reborn.client.gui.typing.TextFieldDuck;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(EditBox.class)
public abstract class EditBoxPaintMixin {
    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"), cancellable = true)
    private void vcraft$paintField(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        EditBox var6 = (EditBox)this;
        if (var6.isVisible() && var6 instanceof TextFieldDuck var7) {
            FieldState var8 = var7.vcraft$fieldState();
            if (!FieldPainter.wanted()) {
                if (var8.painted()) {
                    FieldPainter.release(var8);
                }
            } else {
                FieldPainter.paint(var6, var8, var1);
                var5.cancel();
            }
        }
    }
}
