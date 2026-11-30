package com.vcraft.reborn.mixin.client.motion.popup;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.motion.popup.ScreenMotion;
import com.vcraft.reborn.client.motion.popup.ScreenMotionHost;
import com.vcraft.reborn.client.motion.popup.ScreenPopups;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(value = Screen.class, priority = 1100)
public abstract class ScreenPopupMixin implements ScreenMotionHost {
    @Shadow
    private boolean initialized;
    @Unique
    @Nullable
    private ScreenMotion vcraft$motion;
    @Unique
    private boolean vcraft$freshInit;

    @Override
    public ScreenMotion vcraft$motion() {
        ScreenMotion var1 = this.vcraft$motion;
        if (var1 == null) {
            this.vcraft$motion = var1 = new ScreenMotion();
        }

        return var1;
    }

    @Unique
    private Screen vcraft$self() {
        return (Screen)this;
    }

    @Inject(method = "init(II)V", at = @At("HEAD"))
    private void vcraft$popupInitStart(int var1, int var2, CallbackInfo var3) {
        this.vcraft$freshInit = !this.initialized;
    }

    @Inject(method = "init(II)V", at = @At("TAIL"))
    private void vcraft$popupInitEnd(int var1, int var2, CallbackInfo var3) {
        if (this.vcraft$freshInit) {
            this.vcraft$freshInit = false;
            ScreenPopups.firstInit(this.vcraft$self());
        }
    }

    @WrapOperation(
        method = "extractRenderStateWithTooltipAndSubtitles",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V")
    )
    private void vcraft$popupBackground(Screen var1, GuiGraphicsExtractor var2, int var3, int var4, float var5, Operation<Void> var6) {
        ScreenPopups.beginBackground(var1);

        try {
            var6.call(var1, var2, var3, var4, var5);
        } finally {
            ScreenPopups.endBackground(var1, var2);
        }
    }

    @WrapOperation(
        method = "extractRenderStateWithTooltipAndSubtitles",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V")
    )
    private void vcraft$popupForeground(Screen var1, GuiGraphicsExtractor var2, int var3, int var4, float var5, Operation<Void> var6) {
        ScreenPopups.beginForeground(var1, var2);

        try {
            var6.call(var1, var2, var3, var4, var5);
        } finally {
            ScreenPopups.endForeground(var1, var2);
        }
    }

    @Inject(method = "extractBackground", at = @At("RETURN"))
    private void vcraft$popupAfterBackdrop(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        if (this.vcraft$motion != null) {
            ScreenPopups.backdropDrawn(this.vcraft$self(), var1, var2, var3, var4);
        }
    }
}
