package com.vcraft.reborn.mixin.client.particles;

import com.vcraft.reborn.client.particles.item.GuiEnchantedItemParticles;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuGlyphMixin {
    @Inject(method = "clickMenuButton", at = @At("RETURN"))
    private void vcraft$enchanted(Player var1, int var2, CallbackInfoReturnable<Boolean> var3) {
        if (var3.getReturnValueZ() && var1.level().isClientSide()) {
            GuiEnchantedItemParticles.getInstance().spawnForEnchantment((EnchantmentMenu)this);
        }
    }
}
