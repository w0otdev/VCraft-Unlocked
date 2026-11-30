package com.vcraft.reborn.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState.ItemActivationRenderState;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(ScreenEffectRenderer.class)
public abstract class TotemItemActivationScaleMixin {
    @Unique
    private static final float TOTEM_SCALE = 0.25F;
    @Unique
    private static final float TOTEM_Y_OFFSET = -0.25F;

    @Unique
    private static boolean vcraft$smallTotem(PlayerRenderState var0) {
        ItemActivationRenderState var1 = var0.itemActivation;
        return var1 != null && var1.item.is(Items.TOTEM_OF_UNDYING) && Minecraft.getInstance().options.getCameraType().isFirstPerson();
    }

    @WrapOperation(method = "renderItemActivationAnimation", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
    private void vcraft$shrinkTotem(PoseStack var1, float var2, float var3, float var4, Operation<Void> var5, @Local(argsOnly = true) PlayerRenderState var6) {
        if (vcraft$smallTotem(var6)) {
            var5.call(var1, var2 * 0.25F, var3 * 0.25F, var4 * 0.25F);
        } else {
            var5.call(var1, var2, var3, var4);
        }
    }

    @WrapOperation(method = "renderItemActivationAnimation", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
    private void vcraft$lowerTotem(PoseStack var1, float var2, float var3, float var4, Operation<Void> var5, @Local(argsOnly = true) PlayerRenderState var6) {
        var5.call(var1, var2, vcraft$smallTotem(var6) ? var3 + -0.25F : var3, var4);
    }
}
