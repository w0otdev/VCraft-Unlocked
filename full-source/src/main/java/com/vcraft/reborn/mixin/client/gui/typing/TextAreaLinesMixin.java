package com.vcraft.reborn.mixin.client.gui.typing;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.gui.typing.TextAreaLinesDuck;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.StringSplitter.LinePosConsumer;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(MultilineTextField.class)
public abstract class TextAreaLinesMixin implements TextAreaLinesDuck {
    @Shadow
    private String value;
    @Unique
    private int[] vcraft$starts = new int[8];
    @Unique
    private int vcraft$startCount;

    @Shadow
    public abstract int getLineCount();

    @Override
    public int[] vcraft$lineStarts() {
        return this.vcraft$starts;
    }

    @Override
    public int vcraft$lineStartCount() {
        return this.vcraft$startCount;
    }

    @Inject(method = "reflowDisplayLines", at = @At("HEAD"))
    private void vcraft$resetStarts(CallbackInfo var1) {
        this.vcraft$startCount = 0;
    }

    @WrapOperation(
        method = "reflowDisplayLines",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/StringSplitter;splitLines(Ljava/lang/String;ILnet/minecraft/network/chat/Style;ZLnet/minecraft/client/StringSplitter$LinePosConsumer;)V"
        )
    )
    private void vcraft$recordStarts(StringSplitter var1, String var2, int var3, Style var4, boolean var5, LinePosConsumer var6, Operation<Void> var7) {
        LinePosConsumer var8 = (var2x, var3x, var4x) -> {
            this.vcraft$push(var3x);
            var6.accept(var2x, var3x, var4x);
        };
        var7.call(var1, var2, var3, var4, var5, var8);
    }

    @Inject(method = "reflowDisplayLines", at = @At("RETURN"))
    private void vcraft$closeStarts(CallbackInfo var1) {
        while (this.vcraft$startCount < this.getLineCount()) {
            this.vcraft$push(this.value == null ? 0 : this.value.length());
        }
    }

    @Unique
    private void vcraft$push(int var1) {
        if (this.vcraft$startCount == this.vcraft$starts.length) {
            this.vcraft$starts = Arrays.copyOf(this.vcraft$starts, this.vcraft$starts.length * 2);
        }

        this.vcraft$starts[this.vcraft$startCount++] = var1;
    }
}
