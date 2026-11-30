package com.vcraft.reborn.mixin.client;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.vcraft.reborn.client.cursor.VCraftCursorTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenCursorMixin<T extends AbstractContainerMenu> extends Screen {
    @Shadow
    @Final
    protected T menu;
    @Shadow
    protected Slot hoveredSlot;

    protected AbstractContainerScreenCursorMixin(Component var1) {
        super(var1);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void vcraft$requestInventoryCursor(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        if (!this.menu.getCarried().isEmpty()) {
            var1.requestCursor(VCraftCursorTypes.GRABBING);
        } else {
            if (this.hoveredSlot != null && this.hoveredSlot.hasItem() && this.hoveredSlot.isHighlightable()) {
                boolean var6 = Minecraft.getInstance().options.keyShift.isDown();
                var1.requestCursor(var6 ? VCraftCursorTypes.SHIFT : CursorTypes.POINTING_HAND);
            }
        }
    }
}
