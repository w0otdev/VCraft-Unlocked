package com.vcraft.reborn.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.gui.living.LivingGui;
import com.vcraft.reborn.client.motion.slot.ContainerSlotRenderAccess;
import com.vcraft.reborn.client.motion.slot.PotionOverlayIcons;
import com.vcraft.reborn.client.particles.item.EnchantedOutline;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(AbstractContainerScreen.class)
public class EnchantedOutlineRendererMixin {
    @WrapOperation(
        method = "extractSlot",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V")
    )
    private void vcraft$renderEnchantedSlotOutline(GuiGraphicsExtractor var1, ItemStack var2, int var3, int var4, int var5, Operation<Void> var6) {
        ContainerSlotRenderAccess var7 = (ContainerSlotRenderAccess)this;
        ItemStack var8 = var7.vcraft$getCurrentSlotVisualStack(var2);
        EnchantedOutline.renderItemOutline(var1, var8, var3, var4);
        boolean var9 = LivingGui.pushSlotItemTransform((AbstractContainerScreen<?>)this, var1, var8, var3, var4);

        try {
            if (!var7.vcraft$renderAnimatedContainerSlotItem(var1, var8, var3, var4, var5, false)) {
                var6.call(var1, var8, var3, var4, var5);
                PotionOverlayIcons.draw(var1, var8, var3, var4);
            }
        } finally {
            LivingGui.popSlotItemTransform(var1, var9);
        }
    }

    @WrapOperation(
        method = "extractSlot",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fakeItem(Lnet/minecraft/world/item/ItemStack;III)V")
    )
    private void vcraft$renderFakeEnchantedSlotOutline(GuiGraphicsExtractor var1, ItemStack var2, int var3, int var4, int var5, Operation<Void> var6) {
        ContainerSlotRenderAccess var7 = (ContainerSlotRenderAccess)this;
        ItemStack var8 = var7.vcraft$getCurrentSlotVisualStack(var2);
        EnchantedOutline.renderItemOutline(var1, var8, var3, var4);
        boolean var9 = LivingGui.pushSlotItemTransform((AbstractContainerScreen<?>)this, var1, var8, var3, var4);

        try {
            if (!var7.vcraft$renderAnimatedContainerSlotItem(var1, var8, var3, var4, var5, true)) {
                var6.call(var1, var8, var3, var4, var5);
                PotionOverlayIcons.draw(var1, var8, var3, var4);
            }
        } finally {
            LivingGui.popSlotItemTransform(var1, var9);
        }
    }

    @WrapOperation(
        method = "extractSlot",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"
        )
    )
    private void vcraft$renderContainerSlotDecorations(
        GuiGraphicsExtractor var1, Font var2, ItemStack var3, int var4, int var5, @Nullable String var6, Operation<Void> var7
    ) {
        ContainerSlotRenderAccess var8 = (ContainerSlotRenderAccess)this;
        ItemStack var9 = var8.vcraft$getCurrentSlotVisualStack(var3);
        if (!var8.vcraft$renderAnimatedContainerSlotDecorations(var1, var2, var9, var4, var5, var6)) {
            var7.call(var1, var2, var9, var4, var5, var6);
        }
    }
}
