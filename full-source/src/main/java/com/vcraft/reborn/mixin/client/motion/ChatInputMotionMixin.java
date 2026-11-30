package com.vcraft.reborn.mixin.client.motion;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.motion.ChatInputBox;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(ChatScreen.class)
public abstract class ChatInputMotionMixin {
    @Shadow
    public abstract void moveInHistory(int var1);

    @Inject(method = "init", at = @At("TAIL"))
    private void vcraft$openInputBox(CallbackInfo var1) {
        ChatInputBox.startOpen((Screen)this);
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void vcraft$closeInputBox(CallbackInfo var1) {
        ChatInputBox.startClose();
    }

    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"))
    private void vcraft$drawInputBox(GuiGraphicsExtractor var1, int var2, int var3, int var4, int var5, int var6, Operation<Void> var7) {
        ChatInputBox.renderOpen(var1, var2, var3, var4, var5, var6);
    }

    @Inject(
        method = "keyPressed",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z"),
        cancellable = true
    )
    private void vcraft$inBedChatKeys(KeyEvent var1, CallbackInfoReturnable<Boolean> var2) {
        if (this instanceof InBedChatScreen) {
            ChatComponent var3 = Minecraft.getInstance().gui.hud.getChat();
            switch (var1.key()) {
                case 264:
                    this.moveInHistory(1);
                    break;
                case 265:
                    this.moveInHistory(-1);
                    break;
                case 266:
                    var3.scrollChat(var3.getLinesPerPage() - 1);
                    break;
                case 267:
                    var3.scrollChat(-var3.getLinesPerPage() + 1);
                    break;
                default:
                    return;
            }

            var2.setReturnValue(true);
        }
    }
}
