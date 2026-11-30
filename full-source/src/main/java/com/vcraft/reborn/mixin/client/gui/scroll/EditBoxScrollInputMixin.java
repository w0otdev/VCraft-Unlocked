package com.vcraft.reborn.mixin.client.gui.scroll;

import com.vcraft.reborn.client.gui.scroll.TextFieldInput;
import com.vcraft.reborn.client.gui.typing.FieldState;
import com.vcraft.reborn.client.gui.typing.TextFieldDuck;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(EditBox.class)
public abstract class EditBoxScrollInputMixin implements TextFieldDuck {
    @Shadow
    @Final
    private Font font;
    @Shadow
    private String value;
    @Unique
    private final FieldState vcraft$state = new FieldState();

    @Override
    public FieldState vcraft$fieldState() {
        return this.vcraft$state;
    }

    @Inject(method = "findClickedPositionInText", at = @At("HEAD"), cancellable = true)
    private void vcraft$clickThroughView(MouseButtonEvent var1, CallbackInfoReturnable<Integer> var2) {
        if (this.vcraft$state.painted() && this.font != null && this.value != null) {
            EditBox var3 = (EditBox)this;
            double var4 = Mth.floor(var1.x()) - this.vcraft$state.shownTextX();
            var4 = Math.max(0.0, Math.min(var4, var3.getInnerWidth()));
            int var6 = (int)Math.floor(var4 + this.vcraft$state.shownView());
            var2.setReturnValue(this.font.plainSubstrByWidth(this.vcraft$state.drawnText(this.value), Math.max(0, var6)).length());
        }
    }

    public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
        EditBox var9 = (EditBox)this;
        return TextFieldInput.wheel(var9, this.vcraft$state, this.font, this.vcraft$state.drawnText(this.value), var1, var3, var7);
    }
}
