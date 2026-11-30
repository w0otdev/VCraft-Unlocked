package com.vcraft.reborn.mixin.client.motion;

import com.vcraft.reborn.client.motion.TooltipGlide;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(AbstractContainerScreen.class)
public abstract class TooltipGlideScreenMixin {
    @Shadow
    @Nullable
    protected Slot hoveredSlot;

    @Inject(method = "extractTooltip", at = @At("HEAD"))
    private void vcraft$announceTooltip(GuiGraphicsExtractor var1, int var2, int var3, CallbackInfo var4) {
        Slot var5 = this.hoveredSlot;
        if (var5 != null && var5.hasItem()) {
            TooltipGlide.request(var5.getItem());
        }
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void vcraft$resetTooltipGlide(CallbackInfo var1) {
        TooltipGlide.reset();
    }
}
