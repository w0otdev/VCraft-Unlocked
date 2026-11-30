package com.vcraft.reborn.mixin.client.motion.widget;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.motion.GuiScope;
import com.vcraft.reborn.client.motion.widget.HighlightFade;
import com.vcraft.reborn.client.motion.widget.WidgetPress;
import com.vcraft.reborn.client.motion.widget.WidgetPressAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.sounds.SoundManager;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(AbstractWidget.class)
public abstract class WidgetPressMixin implements WidgetPressAccess {
    @Unique
    private boolean vcraft$held;
    @Unique
    private boolean vcraft$clickOnRelease;
    @Unique
    private boolean vcraft$doubleClick;
    @Unique
    private boolean vcraft$sinkFlag;

    @Shadow
    public abstract boolean isActive();

    @Shadow
    protected abstract boolean isValidClickButton(MouseButtonInfo var1);

    @Shadow
    public abstract boolean isMouseOver(double var1, double var3);

    @Shadow
    public abstract void playDownSound(SoundManager var1);

    @Shadow
    public abstract void onClick(MouseButtonEvent var1, boolean var2);

    @Shadow
    public abstract void onRelease(MouseButtonEvent var1);

    @Shadow
    public abstract boolean isHovered();

    @Shadow
    public abstract boolean isFocused();

    @Override
    public boolean vcraft$pressHeld() {
        return this.vcraft$held;
    }

    @Override
    public void vcraft$setSinkWhileHeld(boolean var1) {
        this.vcraft$sinkFlag = var1;
    }

    @Override
    public boolean vcraft$sinkWhileHeld() {
        return this.vcraft$sinkFlag;
    }

    @Unique
    private AbstractWidget vcraft$self() {
        return (AbstractWidget)this;
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void vcraft$pressStart(MouseButtonEvent var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
        if (WidgetPress.clicksOnRelease(this.vcraft$self())) {
            if (this.isActive() && this.isValidClickButton(var1.buttonInfo()) && this.isMouseOver(var1.x(), var1.y())) {
                this.playDownSound(Minecraft.getInstance().getSoundManager());
                this.vcraft$held = true;
                this.vcraft$clickOnRelease = true;
                this.vcraft$doubleClick = var2;
                var3.setReturnValue(true);
            }
        }
    }

    @Inject(method = "mouseClicked", at = @At("RETURN"))
    private void vcraft$pressTrack(MouseButtonEvent var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
        if (var3.getReturnValueZ() && WidgetPress.sinksWhileHeld(this.vcraft$self())) {
            this.vcraft$held = true;
            this.vcraft$clickOnRelease = false;
        }
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    private void vcraft$pressRelease(MouseButtonEvent var1, CallbackInfoReturnable<Boolean> var2) {
        if (this.vcraft$held && this.vcraft$clickOnRelease) {
            this.vcraft$held = false;
            this.vcraft$clickOnRelease = false;
            if (this.isActive() && this.isMouseOver(var1.x(), var1.y())) {
                this.onClick(var1, this.vcraft$doubleClick);
            }

            this.onRelease(var1);
            var2.setReturnValue(true);
        }
    }

    @Inject(method = "mouseReleased", at = @At("RETURN"))
    private void vcraft$pressEnd(MouseButtonEvent var1, CallbackInfoReturnable<Boolean> var2) {
        this.vcraft$held = false;
        this.vcraft$clickOnRelease = false;
    }

    @Inject(method = "isHoveredOrFocused", at = @At("HEAD"), cancellable = true)
    private void vcraft$keyboardFocusOnly(CallbackInfoReturnable<Boolean> var1) {
        if (GuiScope.inVanillaContainerScreen()) {
            var1.setReturnValue(this.isHovered() || this.isFocused() && Minecraft.getInstance().getLastInputType().isKeyboard());
        }
    }

    @WrapOperation(
        method = "extractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/AbstractWidget;extractWidgetRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"
        )
    )
    private void vcraft$pressRender(AbstractWidget var1, GuiGraphicsExtractor var2, int var3, int var4, float var5, Operation<Void> var6) {
        if (this.vcraft$held && !GuiScope.anyClickMouseDown()) {
            this.vcraft$held = false;
            this.vcraft$clickOnRelease = false;
        }

        boolean var7 = this.vcraft$held && !this.vcraft$clickOnRelease;
        HighlightFade.enterWidget();

        try {
            if (var7) {
                Matrix3x2fStack var8 = var2.pose();
                var8.pushMatrix();
                var8.translate(0.0F, 1.0F);

                try {
                    var6.call(var1, var2, var3, var4, var5);
                } finally {
                    var8.popMatrix();
                }
            } else {
                var6.call(var1, var2, var3, var4, var5);
            }
        } finally {
            HighlightFade.exitWidget();
        }
    }
}
