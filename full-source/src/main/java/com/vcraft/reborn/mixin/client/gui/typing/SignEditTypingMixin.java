package com.vcraft.reborn.mixin.client.gui.typing;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.gui.typing.SignTyping;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.joml.Vector2f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(AbstractSignEditScreen.class)
public abstract class SignEditTypingMixin {
    @Shadow
    @Final
    protected SignBlockEntity sign;
    @Shadow
    @Final
    private String[] messages;
    @Shadow
    private int line;
    @Shadow
    private TextFieldHelper signField;
    @Unique
    private final SignTyping vcraft$typing = new SignTyping();

    @Inject(method = "extractSignText", at = @At("HEAD"))
    private void vcraft$beginSignTyping(GuiGraphicsExtractor var1, Vector2f var2, CallbackInfo var3) {
        int var4 = this.signField == null ? 0 : this.signField.getCursorPos();
        this.vcraft$typing.begin(this.messages, this.line, var4, Minecraft.getInstance().font, this.sign.getTextLineHeight());
    }

    @WrapOperation(
        method = "extractSignText",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V")
    )
    private void vcraft$typeSignRow(GuiGraphicsExtractor var1, Font var2, String var3, int var4, int var5, int var6, boolean var7, Operation<Void> var8) {
        if (!this.vcraft$typing.drawRow(var1, var2, var3, var4, var5, var6, var7)) {
            var8.call(var1, var2, var3, var4, var5, var6, var7);
        }
    }

    @WrapOperation(
        method = "extractSignText",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/TextCursorUtils;extractAppendCursor(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIIZ)V"
        )
    )
    private void vcraft$glideAppendCaret(GuiGraphicsExtractor var1, Font var2, int var3, int var4, int var5, boolean var6, Operation<Void> var7) {
        boolean var8 = this.vcraft$typing.pushCaretShift(var1);

        try {
            var7.call(var1, var2, var3, var4, var5, var6);
        } finally {
            if (var8) {
                var1.pose().popMatrix();
            }
        }
    }

    @WrapOperation(
        method = "extractSignText",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/TextCursorUtils;extractInsertCursor(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIII)V"
        )
    )
    private void vcraft$glideInsertCaret(GuiGraphicsExtractor var1, int var2, int var3, int var4, int var5, Operation<Void> var6) {
        boolean var7 = this.vcraft$typing.pushCaretShift(var1);

        try {
            var6.call(var1, var2, var3, var4, var5);
        } finally {
            if (var7) {
                var1.pose().popMatrix();
            }
        }
    }

    @Inject(method = "extractSignText", at = @At("RETURN"))
    private void vcraft$finishSignTyping(GuiGraphicsExtractor var1, Vector2f var2, CallbackInfo var3) {
        this.vcraft$typing.finish(var1, Minecraft.getInstance().font);
    }
}
