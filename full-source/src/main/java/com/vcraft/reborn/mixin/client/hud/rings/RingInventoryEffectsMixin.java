package com.vcraft.reborn.mixin.client.hud.rings;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.vcraft.reborn.client.hud.rings.EffectRingPainter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(EffectsInInventory.class)
public abstract class RingInventoryEffectsMixin {
    @WrapOperation(
        method = "extractEffects",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/EffectsInInventory;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/Component;IIZI)I"
        ),
        require = 0
    )
    private int vcraft$drawRingAfterBackground(
        EffectsInInventory var1,
        GuiGraphicsExtractor var2,
        Font var3,
        Component var4,
        Component var5,
        int var6,
        int var7,
        boolean var8,
        int var9,
        Operation<Integer> var10,
        @Local MobEffectInstance var11
    ) {
        int var12 = (Integer)var10.call(var1, var2, var3, var4, var5, var6, var7, var8, var9);
        EffectRingPainter.paint(var2, null, var11, var6, var7, var12, 32, EffectRingPainter.inventoryLayout());
        return var12;
    }
}
