package com.vcraft.reborn.mixin.client.motion;

import com.vcraft.reborn.client.motion.TabListPop;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(PlayerTabOverlay.class)
public abstract class TabListPopMixin {
    @Shadow
    private boolean visible;
    @Shadow
    @Nullable
    private Component header;
    @Shadow
    @Nullable
    private Component footer;
    @Unique
    private boolean vcraft$tabPushed;

    @Inject(method = "setVisible", at = @At("HEAD"))
    private void vcraft$tabVisibility(boolean var1, CallbackInfo var2) {
        if (var1 != this.visible) {
            TabListPop.visibilityChanged(var1);
        }
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void vcraft$tabPopStart(GuiGraphicsExtractor var1, int var2, Scoreboard var3, @Nullable Objective var4, CallbackInfo var5) {
        this.vcraft$tabPushed = TabListPop.push(var1, var2, var4, this.header, this.footer);
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void vcraft$tabPopEnd(GuiGraphicsExtractor var1, int var2, Scoreboard var3, @Nullable Objective var4, CallbackInfo var5) {
        TabListPop.pop(var1, this.vcraft$tabPushed);
        this.vcraft$tabPushed = false;
    }
}
