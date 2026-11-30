package com.vcraft.reborn.mixin.client.motion;

import com.vcraft.reborn.client.motion.TooltipGlide;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(GuiGraphicsExtractor.class)
public abstract class TooltipGlideGraphicsMixin {
    @Inject(method = "tooltip", at = @At("HEAD"))
    private void vcraft$glideTooltipStart(
        Font var1, List<ClientTooltipComponent> var2, int var3, int var4, ClientTooltipPositioner var5, Identifier var6, boolean var7, CallbackInfo var8
    ) {
        TooltipGlide.beginTooltip((GuiGraphicsExtractor)this, var3, var4);
    }

    @Inject(method = "tooltip", at = @At("RETURN"))
    private void vcraft$glideTooltipEnd(
        Font var1, List<ClientTooltipComponent> var2, int var3, int var4, ClientTooltipPositioner var5, Identifier var6, boolean var7, CallbackInfo var8
    ) {
        TooltipGlide.endTooltip((GuiGraphicsExtractor)this);
    }

    @Inject(method = "extractDeferredElements", at = @At("RETURN"))
    private void vcraft$glideFrameEnd(int var1, int var2, float var3, CallbackInfo var4) {
        TooltipGlide.endFrame();
    }
}
