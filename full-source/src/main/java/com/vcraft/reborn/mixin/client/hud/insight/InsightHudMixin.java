package com.vcraft.reborn.mixin.client.hud.insight;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.animation.TooltipAnimationState;
import com.vcraft.reborn.client.hud.insight.InsightCard;
import com.vcraft.reborn.client.hud.insight.InsightSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(value = Hud.class, priority = 1100)
public abstract class InsightHudMixin {
    @Shadow
    private ItemStack lastToolHighlight;
    @Shadow
    private int toolHighlightTimer;

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void vcraft$insightTickHead(CallbackInfo var1) {
        InsightCard.onTickHead(this.lastToolHighlight);
    }

    @Inject(method = "tick()V", at = @At("RETURN"))
    private void vcraft$insightTickReturn(CallbackInfo var1) {
        int var2 = InsightCard.onTickReturn(this.lastToolHighlight);
        if (var2 >= 0) {
            this.toolHighlightTimer = var2;
        }
    }

    @WrapOperation(
        method = "extractSelectedItemName",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V"
        )
    )
    private void vcraft$drawInsightCard(GuiGraphicsExtractor var1, Font var2, Component var3, int var4, int var5, int var6, int var7, Operation<Void> var8) {
        if (InsightCard.draw(var1, var2, this.lastToolHighlight, var4, var5, var6, var7)) {
            TooltipAnimationState.lastTooltipText = var3;
            TooltipAnimationState.lastTextWidth = var6;
        } else if (!InsightSettings.enabled()) {
            var8.call(var1, var2, var3, var4, var5, var6, var7);
        } else {
            Matrix3x2fStack var9 = var1.pose();
            InsightCard.pushLayout(var9, var4 + var6 / 2.0F, var5 + 8);

            try {
                var8.call(var1, var2, var3, var4, var5, var6, var7);
            } finally {
                var9.popMatrix();
            }
        }
    }
}
