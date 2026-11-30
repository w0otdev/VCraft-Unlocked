package com.vcraft.reborn.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.vcraft.reborn.client.cosmetic.BlockHighlight;
import com.vcraft.reborn.client.cosmetic.Cosmetics;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(LevelRenderer.class)
public abstract class BlockHighlightMixin {
    @WrapOperation(
        method = "submitBlockOutline",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;submitHitOutline(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/state/level/BlockOutlineRenderState;IFZ)V"
        )
    )
    private void vcraft$blockHighlight(
        LevelRenderer var1,
        PoseStack var2,
        SubmitNodeCollector var3,
        RenderType var4,
        BlockOutlineRenderState var5,
        int var6,
        float var7,
        boolean var8,
        Operation<Void> var9
    ) {
        BlockHighlight var10 = Cosmetics.blockHighlight();
        if (var10.replacesVanilla() && !var5.highContrast() && var4 != RenderTypes.secondaryBlockOutline()) {
            var9.call(var1, var2, var3, var4, var5, var10.lineColor(System.currentTimeMillis()), var7, var8);
        } else {
            var9.call(var1, var2, var3, var4, var5, var6, var7, var8);
        }
    }
}
