package com.vcraft.reborn.mixin.client.gui.scroll;

import com.vcraft.reborn.client.gui.scroll.ListGlide;
import com.vcraft.reborn.client.gui.scroll.ScrollAreaDuck;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.AbstractScrollArea;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(AbstractScrollArea.class)
public abstract class ScrollAreaGlideMixin implements ScrollAreaDuck {
    @Unique
    private final ListGlide.State vcraft$glideState = new ListGlide.State();

    @Override
    public ListGlide.State vcraft$listGlide() {
        return this.vcraft$glideState;
    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void vcraft$glideWheel(double var1, double var3, double var5, double var7, CallbackInfoReturnable<Boolean> var9) {
        if (ListGlide.onWheel((AbstractScrollArea)this, this.vcraft$glideState, var7)) {
            var9.setReturnValue(true);
        }
    }

    @Inject(method = "setScrollAmount", at = @At("HEAD"))
    private void vcraft$glideJump(double var1, CallbackInfo var3) {
        ListGlide.onExternalSet((AbstractScrollArea)this, this.vcraft$glideState, var1);
    }
}
