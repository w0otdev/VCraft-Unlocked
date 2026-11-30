package com.vcraft.reborn.mixin.client.hud.rings;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.vcraft.reborn.client.hud.rings.EffectRingPainter;
import com.vcraft.reborn.client.hud.rings.RingSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(Hud.class)
public abstract class RingHudEffectsMixin {
    @WrapOperation(
        method = "extractEffects",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
        )
    )
    private void vcraft$drawRingAfterBackground(
        GuiGraphicsExtractor var1,
        RenderPipeline var2,
        Identifier var3,
        int var4,
        int var5,
        int var6,
        int var7,
        Operation<Void> var8,
        @Local MobEffectInstance var9,
        @Local(argsOnly = true) DeltaTracker var10
    ) {
        var8.call(var1, var2, var3, var4, var5, var6, var7);
        if (RingSettings.vanillaHudRings) {
            EffectRingPainter.paint(var1, var10, var9, var4, var5, var6, var7, EffectRingPainter.hudLayout());
        }
    }
}
