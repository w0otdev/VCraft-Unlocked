package com.vcraft.reborn.mixin.client.gui.living;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.gui.living.ToastSway;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(AdvancementToast.class)
public abstract class ToastIconSwayMixin {
    @Shadow
    @Final
    private AdvancementHolder advancement;

    @WrapOperation(
        method = "extractRenderState",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fakeItem(Lnet/minecraft/world/item/ItemStack;II)V")
    )
    private void vcraft$livingSwayIcon(GuiGraphicsExtractor var1, ItemStack var2, int var3, int var4, Operation<Void> var5) {
        boolean var6 = ToastSway.push(var1.pose(), this.advancement.id().hashCode(), var3, var4);

        try {
            var5.call(var1, var2, var3, var4);
        } finally {
            if (var6) {
                var1.pose().popMatrix();
            }
        }
    }
}
