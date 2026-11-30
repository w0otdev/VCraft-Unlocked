package com.vcraft.reborn.mixin.client.gui.typing;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.gui.typing.AreaTyping;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractTextAreaWidget;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.client.gui.components.AbstractScrollArea.ScrollbarSettings;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(MultiLineEditBox.class)
public abstract class TextAreaTypingMixin extends AbstractTextAreaWidget {
    @Shadow
    @Final
    private Font font;
    @Shadow
    @Final
    private MultilineTextField textField;
    @Shadow
    @Final
    private int textColor;
    @Shadow
    @Final
    private boolean textShadow;
    @Unique
    private final AreaTyping vcraft$typing = new AreaTyping();

    private TextAreaTypingMixin(int var1, int var2, int var3, int var4, Component var5, ScrollbarSettings var6) {
        super(var1, var2, var3, var4, var5, var6);
    }

    @Inject(method = "extractContents", at = @At("HEAD"))
    private void vcraft$beginTyping(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        int var6 = this.getY() + (int)this.scrollAmount();
        this.vcraft$typing.begin(this.textField, this.font, this.getInnerLeft(), this.getInnerTop(), var6, var6 + this.getHeight());
    }

    @WrapOperation(
        method = "extractContents",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V")
    )
    private void vcraft$typeSegment(GuiGraphicsExtractor var1, Font var2, String var3, int var4, int var5, int var6, boolean var7, Operation<Void> var8) {
        if (!this.vcraft$typing.drawSegment(var1, var2, var3, var4, var5, var6, var7)) {
            var8.call(var1, var2, var3, var4, var5, var6, var7);
        }
    }

    @Inject(method = "extractContents", at = @At("RETURN"))
    private void vcraft$finishTyping(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        this.vcraft$typing.finish(var1, this.font, this.textColor, this.textShadow);
    }
}
