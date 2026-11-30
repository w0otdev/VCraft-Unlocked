package com.vcraft.reborn.mixin.client.gui.living;

import com.vcraft.reborn.client.gui.living.LivingGui;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({AnvilMenu.class, SmithingMenu.class})
public abstract class ResultTakeShakeMixin {
    @Inject(method = "onTake", at = @At("HEAD"))
    private void vcraft$livingResultTaken(Player var1, ItemStack var2, CallbackInfo var3) {
        LivingGui.resultTaken(var1);
    }
}
