package com.vcraft.reborn.mixin.client.gui.scroll;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Environment(EnvType.CLIENT)
@Mixin(CommandSuggestions.class)
public abstract class CommandUsageBackdropMixin {
    @ModifyArg(method = "extractUsage", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"), index = 4)
    private int vcraft$usageBackdropOpacity(int var1) {
        Minecraft var2 = Minecraft.getInstance();
        if (var2.options == null) {
            return var1;
        }

        float var3 = var2.options.textBackgroundOpacity().get().floatValue();
        return ARGB.colorFromFloat(var3, 0.0F, 0.0F, 0.0F);
    }
}
