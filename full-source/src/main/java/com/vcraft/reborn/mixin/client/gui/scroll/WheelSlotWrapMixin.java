package com.vcraft.reborn.mixin.client.gui.scroll;

import com.vcraft.reborn.client.gui.scroll.HotbarGlide;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(MouseHandler.class)
public abstract class WheelSlotWrapMixin {
    @Inject(method = "onScroll", at = @At("HEAD"))
    private void vcraft$slotBeforeWheel(long var1, double var3, double var5, CallbackInfo var7) {
        Minecraft var8 = Minecraft.getInstance();
        HotbarGlide.beforeWheel(var8.player == null ? -1 : var8.player.getInventory().getSelectedSlot());
    }

    @Inject(method = "onScroll", at = @At("RETURN"))
    private void vcraft$slotAfterWheel(long var1, double var3, double var5, CallbackInfo var7) {
        Minecraft var8 = Minecraft.getInstance();
        HotbarGlide.afterWheel(var8.player == null ? -1 : var8.player.getInventory().getSelectedSlot());
    }
}
