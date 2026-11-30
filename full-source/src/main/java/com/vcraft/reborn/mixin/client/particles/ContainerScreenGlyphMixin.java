package com.vcraft.reborn.mixin.client.particles;

import com.vcraft.reborn.client.particles.item.GuiEnchantedItemParticles;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(AbstractContainerScreen.class)
public abstract class ContainerScreenGlyphMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void vcraft$glyphs(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        ContainerScreenGlyphMixin var6 = this;
        if (var6 instanceof EnchantmentScreen || var6 instanceof AnvilScreen) {
            AbstractContainerScreen var7 = (AbstractContainerScreen)var6;
            GuiEnchantedItemParticles var8 = GuiEnchantedItemParticles.getInstance();
            if (var8.shouldRender(var7)) {
                var8.renderScreen(var7, var1);
            }
        }
    }
}
