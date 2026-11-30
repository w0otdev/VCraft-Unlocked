package com.vcraft.reborn.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.vcraft.reborn.client.hud.mask.HudBarEasingNamespace;
import com.vcraft.reborn.client.hud.widget.ActionBarPreviewWidget;
import com.vcraft.reborn.client.motion.ChatInputBox;
import com.vcraft.reborn.client.performance.Config;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(Hud.class)
public abstract class GuiMixin {
    @Unique
    private static final String BLIT_SPRITE = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V";
    @Unique
    private static final String BLIT_SPRITE_REGION = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V";
    @Unique
    private static final long ATTACK_INDICATOR_EASE_MS = 110L;
    @Shadow
    private Component overlayMessageString;
    @Shadow
    private int overlayMessageTime;
    @Shadow
    private boolean animateOverlayMessageColor;

    @Inject(method = "extractOverlayMessage", at = @At("HEAD"))
    private void vcraft$captureOverlayMessage(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
        ActionBarPreviewWidget.captureOverlayMessage(this.overlayMessageString, this.overlayMessageTime, this.animateOverlayMessageColor);
    }

    @WrapOperation(
        method = "extractOverlayMessage",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V"
        )
    )
    private void vcraft$drawOverlayMessage(GuiGraphicsExtractor var1, Font var2, Component var3, int var4, int var5, int var6, int var7, Operation<Void> var8) {
        if (!ActionBarPreviewWidget.replacesVanilla()) {
            var8.call(var1, var2, var3, var4, var5, var6, var7);
        } else {
            ActionBarPreviewWidget.renderVanillaOverlayMessage(var1, var3, var7, this.animateOverlayMessageColor);
        }
    }

    @Inject(method = "extractChat", at = @At("RETURN"))
    private void vcraft$closingChatBox(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
        ChatInputBox.renderClosing(var1);
    }

    @Inject(method = "extractHotbarAndDecorations", at = @At("HEAD"))
    private void vcraft$raiseHotbar(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
        var1.pose().pushMatrix();
        if (Config.hotbarRaised()) {
            var1.pose().translate(0.0F, -2.0F);
        }
    }

    @Inject(method = "extractHotbarAndDecorations", at = @At("TAIL"))
    private void vcraft$restoreHotbar(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
        var1.pose().popMatrix();
    }

    @WrapOperation(
        method = "extractCrosshair",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
        )
    )
    private void vcraft$plainCrosshair(
        GuiGraphicsExtractor var1, RenderPipeline var2, Identifier var3, int var4, int var5, int var6, int var7, Operation<Void> var8
    ) {
        var8.call(var1, RenderPipelines.GUI_TEXTURED, var3, var4, var5, var6, var7);
    }

    @WrapOperation(
        method = "extractCrosshair",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"
        )
    )
    private void vcraft$smoothAttackIndicator(
        GuiGraphicsExtractor var1,
        RenderPipeline var2,
        Identifier var3,
        int var4,
        int var5,
        int var6,
        int var7,
        int var8,
        int var9,
        int var10,
        int var11,
        Operation<Void> var12
    ) {
        if (var1 instanceof GuiGraphicsAccessor var13 && var4 > 0 && var5 > 0) {
            float var32 = Mth.clamp((float)var10 / var4, 0.0F, 1.0F);
            float var15 = HudBarEasingNamespace.ease("crosshair_attack_indicator_progress", var32, 110L);
            Minecraft var16 = Minecraft.getInstance();
            float var17 = (float)var16.getWindow().getWidth() / Math.max(1, var1.guiWidth());
            float var18 = (float)var16.getWindow().getHeight() / Math.max(1, var1.guiHeight());
            int var19 = Math.round(var4 * var17);
            int var20 = Mth.clamp(Mth.ceil(var15 * var19), 0, var19);
            if (var20 > 0) {
                TextureAtlas var21 = var13.vcraft$getGuiSprites();
                TextureAtlasSprite var22 = var21.getSprite(var3);
                float var23 = (float)var20 / var19;
                float var24 = var22.getU((float)var6 / var4);
                float var25 = var22.getU((var6 + var4 * var23) / var4);
                float var26 = var22.getV((float)var7 / var5);
                float var27 = var22.getV((float)(var7 + var11) / var5);
                int var28 = Math.round(var8 * var17);
                int var29 = Math.round(var9 * var18);
                int var30 = Math.round(var11 * var18);
                Matrix3x2fStack var31 = var1.pose();
                var31.pushMatrix();
                var31.scale(1.0F / var17, 1.0F / var18);
                var13.vcraft$innerBlit(
                    RenderPipelines.GUI_TEXTURED, var22.atlasLocation(), var28, var28 + var20, var29, var29 + var30, var24, var25, var26, var27, -1
                );
                var31.popMatrix();
            }
        } else {
            var12.call(var1, RenderPipelines.GUI_TEXTURED, var3, var4, var5, var6, var7, var8, var9, var10, var11);
        }
    }
}
