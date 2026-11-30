package com.vcraft.reborn.mixin.client.motion.popup;

import com.vcraft.reborn.client.motion.popup.PreviewTransform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Environment(EnvType.CLIENT)
@Mixin(GuiGraphicsExtractor.class)
public abstract class PreviewRectPopupMixin {
    @ModifyVariable(method = "entity", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float vcraft$previewEntityScale(float var1) {
        return PreviewTransform.mapScale(var1);
    }

    @ModifyVariable(method = "entity", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int vcraft$previewEntityX0(int var1) {
        return PreviewTransform.mapX(var1);
    }

    @ModifyVariable(method = "entity", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int vcraft$previewEntityY0(int var1) {
        return PreviewTransform.mapY(var1);
    }

    @ModifyVariable(method = "entity", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private int vcraft$previewEntityX1(int var1) {
        return PreviewTransform.mapX(var1);
    }

    @ModifyVariable(method = "entity", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private int vcraft$previewEntityY1(int var1) {
        return PreviewTransform.mapY(var1);
    }

    @ModifyVariable(method = "bannerPattern", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int vcraft$previewBannerX0(int var1) {
        return PreviewTransform.mapX(var1);
    }

    @ModifyVariable(method = "bannerPattern", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int vcraft$previewBannerY0(int var1) {
        return PreviewTransform.mapY(var1);
    }

    @ModifyVariable(method = "bannerPattern", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private int vcraft$previewBannerX1(int var1) {
        return PreviewTransform.mapX(var1);
    }

    @ModifyVariable(method = "bannerPattern", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private int vcraft$previewBannerY1(int var1) {
        return PreviewTransform.mapY(var1);
    }

    @ModifyVariable(method = "book", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float vcraft$previewBookScale(float var1) {
        return PreviewTransform.mapScale(var1);
    }

    @ModifyVariable(method = "book", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int vcraft$previewBookX0(int var1) {
        return PreviewTransform.mapX(var1);
    }

    @ModifyVariable(method = "book", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int vcraft$previewBookY0(int var1) {
        return PreviewTransform.mapY(var1);
    }

    @ModifyVariable(method = "book", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private int vcraft$previewBookX1(int var1) {
        return PreviewTransform.mapX(var1);
    }

    @ModifyVariable(method = "book", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private int vcraft$previewBookY1(int var1) {
        return PreviewTransform.mapY(var1);
    }
}
