package com.vcraft.reborn.mixin.client.interact.iris;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vcraft.reborn.client.interact.place.PlaceAnimator;
import java.lang.reflect.Field;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.irisshaders.iris.shadows.ShadowRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(value = ShadowRenderer.class, remap = false)
public abstract class IrisShadowPlaceMixin {
    @Unique
    private static final Field TERRAIN_SHADOWS = terrainShadowsField();

    @Inject(
        method = "renderBlockEntities(Lnet/irisshaders/iris/mixin/LevelRendererAccessor;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeStorage;Lnet/minecraft/client/renderer/state/level/LevelRenderState;Lnet/minecraft/client/Camera;)I",
        require = 0,
        at = @At("RETURN")
    )
    private void vcraft$shadowOfGrowingBlocks(
        @Coerce Object var1, PoseStack var2, SubmitNodeStorage var3, LevelRenderState var4, Camera var5, CallbackInfoReturnable<Integer> var6
    ) {
        if (this.vcraft$terrainShadows()) {
            PlaceAnimator.submitShadow(var2, var3);
        }
    }

    @Unique
    private boolean vcraft$terrainShadows() {
        try {
            return TERRAIN_SHADOWS == null || TERRAIN_SHADOWS.getBoolean(this);
        } catch (IllegalAccessException var2) {
            return true;
        }
    }

    @Unique
    private static Field terrainShadowsField() {
        try {
            Field var0 = ShadowRenderer.class.getDeclaredField("shouldRenderTerrain");
            var0.setAccessible(true);
            return var0.getType() == boolean.class ? var0 : null;
        } catch (ReflectiveOperationException | RuntimeException var1) {
            return null;
        }
    }
}
