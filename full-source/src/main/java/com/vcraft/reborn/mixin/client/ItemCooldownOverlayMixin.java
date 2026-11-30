package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.hud.util.ItemCooldownFx;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(GuiGraphicsExtractor.class)
public abstract class ItemCooldownOverlayMixin {
    @Inject(method = "itemCooldown", at = @At("HEAD"), cancellable = true)
    private void vcraft$cooldownOverlay(ItemStack var1, int var2, int var3, CallbackInfo var4) {
        var4.cancel();
        ItemCooldownFx.drawOverlay((GuiGraphicsExtractor)this, var1, var2, var3);
    }

    @Inject(
        method = "item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V",
        at = @At("HEAD")
    )
    private void vcraft$cooldownFinishFlash(LivingEntity var1, Level var2, ItemStack var3, int var4, int var5, int var6, CallbackInfo var7) {
        ItemCooldownFx.drawFinishFlash((GuiGraphicsExtractor)this, var3, var4, var5);
    }
}
