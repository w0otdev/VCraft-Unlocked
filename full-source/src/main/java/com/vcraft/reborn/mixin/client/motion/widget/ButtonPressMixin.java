package com.vcraft.reborn.mixin.client.motion.widget;

import com.vcraft.reborn.client.motion.GuiScope;
import com.vcraft.reborn.client.motion.widget.HighlightFade;
import com.vcraft.reborn.client.motion.widget.WidgetPress;
import com.vcraft.reborn.client.motion.widget.WidgetPressAccess;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.ARGB;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(AbstractButton.class)
public abstract class ButtonPressMixin {
    @Shadow
    @Final
    private static WidgetSprites SPRITES;
    @Shadow
    @Nullable
    private Supplier<Boolean> overrideRenderHighlightedSprite;
    @Unique
    private boolean vcraft$labelLowered;

    @Unique
    private AbstractWidget vcraft$self() {
        return (AbstractWidget)this;
    }

    @Inject(method = "extractDefaultSprite", at = @At("HEAD"), cancellable = true)
    private void vcraft$fadeBackground(GuiGraphicsExtractor var1, CallbackInfo var2) {
        if (GuiScope.inVanillaContainerScreen()) {
            AbstractWidget var3 = this.vcraft$self();
            boolean var4 = var3.active;
            Supplier var5 = this.overrideRenderHighlightedSprite;
            boolean var6 = var4 && (var5 != null ? (Boolean)var5.get() : var3.isHoveredOrFocused());
            HighlightFade.drawButton(
                var1,
                RenderPipelines.GUI_TEXTURED,
                SPRITES.get(var4, false),
                SPRITES.get(var4, true),
                var3.getX(),
                var3.getY(),
                var3.getWidth(),
                var3.getHeight(),
                var6,
                ARGB.white(var3.getAlpha())
            );
            var2.cancel();
        }
    }

    @Inject(method = "extractDefaultLabel", at = @At("HEAD"))
    private void vcraft$pressedLabelStart(ActiveTextCollector var1, CallbackInfo var2) {
        AbstractWidget var3 = this.vcraft$self();
        boolean var4 = this.vcraft$labelLowered = ((WidgetPressAccess)var3).vcraft$pressHeld() && WidgetPress.clicksOnRelease(var3);
        if (this.vcraft$labelLowered) {
            var3.setY(var3.getY() + 1);
        }
    }

    @Inject(method = "extractDefaultLabel", at = @At("RETURN"))
    private void vcraft$pressedLabelEnd(ActiveTextCollector var1, CallbackInfo var2) {
        if (this.vcraft$labelLowered) {
            this.vcraft$labelLowered = false;
            AbstractWidget var3 = this.vcraft$self();
            var3.setY(var3.getY() - 1);
        }
    }
}
