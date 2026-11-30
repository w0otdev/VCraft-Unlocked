package com.vcraft.reborn.mixin.client.motion.widget;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.vcraft.reborn.client.motion.widget.HighlightFade;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(GuiGraphicsExtractor.class)
public abstract class HighlightFadeSpriteMixin {
    @Unique
    private GuiGraphicsExtractor vcraft$self() {
        return (GuiGraphicsExtractor)this;
    }

    @Inject(
        method = "blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void vcraft$fadeSprite(RenderPipeline var1, Identifier var2, int var3, int var4, int var5, int var6, CallbackInfo var7) {
        if (HighlightFade.interceptSprite(this.vcraft$self(), var1, var2, var3, var4, var5, var6, -1)) {
            var7.cancel();
        }
    }

    @Inject(
        method = "blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIF)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void vcraft$fadeSpriteAlpha(RenderPipeline var1, Identifier var2, int var3, int var4, int var5, int var6, float var7, CallbackInfo var8) {
        if (HighlightFade.interceptSprite(this.vcraft$self(), var1, var2, var3, var4, var5, var6, ARGB.white(var7))) {
            var8.cancel();
        }
    }

    @Inject(
        method = "blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void vcraft$fadeSpriteColor(RenderPipeline var1, Identifier var2, int var3, int var4, int var5, int var6, int var7, CallbackInfo var8) {
        if (HighlightFade.interceptSprite(this.vcraft$self(), var1, var2, var3, var4, var5, var6, var7)) {
            var8.cancel();
        }
    }
}
