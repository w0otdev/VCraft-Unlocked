package com.vcraft.reborn.mixin.client.gui.scroll;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.vcraft.reborn.client.gui.scroll.ChatGlide;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.ActiveTextCollector.Parameters;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess;
import net.minecraft.client.gui.components.ChatComponent.DisplayMode;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.multiplayer.chat.GuiMessage.Line;
import org.joml.Matrix3x2f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ChatComponent.class)
public abstract class ChatGlideMixin {
    @Shadow
    private int chatScrollbarPos;
    @Shadow
    @Final
    private List<Line> trimmedMessages;
    @Unique
    private static boolean vcraft$drawingPass;

    @Shadow
    private int getLineHeight() {
        throw new AssertionError();
    }

    @Shadow
    private double getScale() {
        throw new AssertionError();
    }

    @Shadow
    public abstract int getLinesPerPage();

    @Unique
    private void vcraft$prepare(int var1, boolean var2) {
        ChatGlide.prepare(this.trimmedMessages, this.chatScrollbarPos, var1, var2, this.getLineHeight(), this.getLinesPerPage(), this.getScale());
    }

    @WrapMethod(
        method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V"
    )
    private void vcraft$clipChat(GuiGraphicsExtractor var1, Font var2, int var3, int var4, int var5, DisplayMode var6, boolean var7, Operation<Void> var8) {
        if (!ChatGlide.active()) {
            var8.call(var1, var2, var3, var4, var5, var6, var7);
        } else {
            this.vcraft$prepare(var3, var6.foreground);
            long var9 = ChatGlide.queueSize();
            if (!ChatGlide.collapsed(var9)) {
                ScreenRectangle var11 = ChatGlide.clipRect(var1.guiWidth(), var1.guiHeight(), this.getScale(), var6.showRestrictedPrompt, var9);
                var1.enableScissor(var11.left(), var11.top(), var11.right(), var11.bottom());
                vcraft$drawingPass = true;

                try {
                    var8.call(var1, var2, var3, var4, var5, var6, var7);
                } finally {
                    vcraft$drawingPass = false;
                    var1.disableScissor();
                }
            }
        }
    }

    @WrapMethod(method = "captureClickableText")
    private void vcraft$clipChatClicks(ActiveTextCollector var1, int var2, int var3, DisplayMode var4, Operation<Void> var5) {
        if (!ChatGlide.active()) {
            var5.call(var1, var2, var3, var4);
        } else {
            this.vcraft$prepare(var3, var4.foreground);
            Parameters var6 = var1.defaultParameters();
            ScreenRectangle var7 = ChatGlide.clipRect(536870911, var2, this.getScale(), var4.showRestrictedPrompt, ChatGlide.queueSize());
            ScreenRectangle var8 = var6.scissor() == null ? var7 : var6.scissor().intersection(var7);
            var1.defaultParameters(var6.withScissor(var8 == null ? ScreenRectangle.empty() : var8));

            try {
                var5.call(var1, var2, var3, var4);
            } finally {
                var1.defaultParameters(var6);
            }
        }
    }

    @WrapMethod(
        method = "extractRenderState(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;)V"
    )
    private void vcraft$drawAtView(ChatGraphicsAccess var1, int var2, int var3, DisplayMode var4, Operation<Void> var5) {
        if (!ChatGlide.active()) {
            var5.call(var1, var2, var3, var4);
        } else {
            int var6 = this.chatScrollbarPos;
            this.chatScrollbarPos = Math.min(ChatGlide.basePos(), Math.max(0, this.trimmedMessages.size() - 1));
            ChatGlide.beginDraw();

            try {
                var5.call(var1, var2, var3, var4);
            } finally {
                ChatGlide.endDraw();
                this.chatScrollbarPos = var6;
            }
        }
    }

    @WrapOperation(
        method = "extractRenderState(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;updatePose(Ljava/util/function/Consumer;)V")
    )
    private void vcraft$shiftLines(ChatGraphicsAccess var1, Consumer<Matrix3x2f> var2, Operation<Void> var3) {
        float var4 = ChatGlide.lineShift();
        if (var4 == 0.0F) {
            var3.call(var1, var2);
        } else {
            var3.call(var1, (Consumer<Matrix3x2f>)var2x -> {
                var2.accept(var2x);
                var2x.translate(0.0F, var4);
            });
        }
    }

    @Inject(
        method = "extractRenderState(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/ChatComponent;forEachLine(Lnet/minecraft/client/gui/components/ChatComponent$AlphaCalculator;Lnet/minecraft/client/gui/components/ChatComponent$LineConsumer;)I",
            ordinal = 1,
            shift = Shift.AFTER
        )
    )
    private void vcraft$unshiftAfterLines(ChatGraphicsAccess var1, int var2, int var3, DisplayMode var4, CallbackInfo var5) {
        float var6 = ChatGlide.lineShift();
        if (var6 != 0.0F) {
            var1.updatePose(var1x -> var1x.translate(0.0F, -var6));
        }
    }

    @Inject(
        method = "extractRenderState(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;)V",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/components/ChatComponent;chatScrollbarPos:I", opcode = 180)
    )
    private void vcraft$liftThumb(ChatGraphicsAccess var1, int var2, int var3, DisplayMode var4, CallbackInfo var5) {
        if (vcraft$drawingPass) {
            float var6 = ChatGlide.thumbLift(this.trimmedMessages.size());
            if (var6 != 0.0F) {
                var1.updatePose(var1x -> var1x.translate(0.0F, -var6));
            }
        }
    }

    @ModifyExpressionValue(
        method = "forEachLine",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;getLinesPerPage()I")
    )
    private int vcraft$extraLine(int var1) {
        return ChatGlide.linesPerPage(var1);
    }

    @ModifyExpressionValue(
        method = "forEachLine",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/ChatComponent$AlphaCalculator;calculate(Lnet/minecraft/client/multiplayer/chat/GuiMessage$Line;)F"
        )
    )
    private float vcraft$lineAlpha(float var1, @Local Line var2) {
        return ChatGlide.alpha(var1, var2);
    }

    @ModifyReturnValue(method = "forEachLine", at = @At("RETURN"))
    private int vcraft$drawnLines(int var1) {
        return ChatGlide.drawnCount(var1);
    }

    @Inject(method = "addMessageToDisplayQueue", at = @At("HEAD"))
    private void vcraft$beforeMessage(GuiMessage var1, CallbackInfo var2) {
        ChatGlide.beforeAdd(this.chatScrollbarPos);
    }

    @Inject(method = "addMessageToDisplayQueue", at = @At("RETURN"))
    private void vcraft$afterMessage(GuiMessage var1, CallbackInfo var2) {
        ChatGlide.afterAdd(var1, this.trimmedMessages, this.chatScrollbarPos);
    }

    @Inject(method = "refreshTrimmedMessages", at = @At("HEAD"))
    private void vcraft$beginRebuild(CallbackInfo var1) {
        ChatGlide.beginRebuild();
    }

    @Inject(method = "refreshTrimmedMessages", at = @At("RETURN"))
    private void vcraft$endRebuild(CallbackInfo var1) {
        ChatGlide.endRebuild(this.chatScrollbarPos);
    }

    @Inject(method = "clearMessages", at = @At("RETURN"))
    private void vcraft$cleared(boolean var1, CallbackInfo var2) {
        ChatGlide.reset();
    }
}
