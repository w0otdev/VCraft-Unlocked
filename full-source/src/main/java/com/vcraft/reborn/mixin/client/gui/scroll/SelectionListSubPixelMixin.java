package com.vcraft.reborn.mixin.client.gui.scroll;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.gui.scroll.ListGlide;
import com.vcraft.reborn.client.gui.scroll.ScrollSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(AbstractSelectionList.class)
public abstract class SelectionListSubPixelMixin {
    @WrapOperation(
        method = "extractWidgetRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/AbstractSelectionList;extractListItems(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"
        )
    )
    private void vcraft$subPixelItems(AbstractSelectionList<?> var1, GuiGraphicsExtractor var2, int var3, int var4, float var5, Operation<Void> var6) {
        float var7 = ScrollSettings.listsActive() ? ListGlide.subPixel(var1) : 0.0F;
        if (var7 == 0.0F) {
            var6.call(var1, var2, var3, var4, var5);
        } else {
            Matrix3x2fStack var9 = var2.pose();
            var9.pushMatrix();
            var9.translate(0.0F, -var7);

            try {
                var6.call(var1, var2, var3, var4, var5);
            } finally {
                var9.popMatrix();
            }
        }
    }
}
