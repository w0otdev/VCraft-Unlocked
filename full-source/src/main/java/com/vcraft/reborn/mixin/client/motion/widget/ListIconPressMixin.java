package com.vcraft.reborn.mixin.client.motion.widget;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.vcraft.reborn.client.motion.widget.ListIconPress;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.SelectableEntry;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(
    targets = {
            "net.minecraft.client.gui.screens.multiplayer.ServerSelectionList$OnlineServerEntry",
            "net.minecraft.client.gui.screens.packs.TransferableSelectionList$PackEntry",
            "net.minecraft.client.gui.screens.worldselection.WorldSelectionList$WorldListEntry"
    }
)
public abstract class ListIconPressMixin {
    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void vcraft$iconPressStart(MouseButtonEvent var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
        ListIconPress.pressed(this);
    }

    @WrapOperation(
        method = "extractContent",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
        )
    )
    private void vcraft$iconPressOffset(
        GuiGraphicsExtractor var1,
        RenderPipeline var2,
        Identifier var3,
        int var4,
        int var5,
        int var6,
        int var7,
        Operation<Void> var8,
        @Local(argsOnly = true, ordinal = 0) int var9,
        @Local(argsOnly = true, ordinal = 1) int var10
    ) {
        int var11 = ListIconPress.offset((SelectableEntry)this, var3, var9 - var4, var10 - var5);
        var8.call(var1, var2, var3, var4, var5 + var11, var6, var7);
    }
}
