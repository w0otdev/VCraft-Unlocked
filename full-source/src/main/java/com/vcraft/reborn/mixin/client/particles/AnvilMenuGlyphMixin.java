package com.vcraft.reborn.mixin.client.particles;

import com.vcraft.reborn.client.particles.item.GuiEnchantedItemParticles;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuGlyphMixin {
    @Inject(method = "onTake", at = @At("HEAD"))
    private void vcraft$taken(Player var1, ItemStack var2, CallbackInfo var3) {
        if (var1 == Minecraft.getInstance().player) {
            GuiEnchantedItemParticles.getInstance().spawnForAnvilResult((AnvilMenu)this, var2);
        }
    }
}
