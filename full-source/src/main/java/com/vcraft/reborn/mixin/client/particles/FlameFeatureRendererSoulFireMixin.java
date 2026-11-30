package com.vcraft.reborn.mixin.client.particles;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.particles.access.SoulFireRenderStateAccess;
import com.vcraft.reborn.client.particles.entity.SoulFire;
import com.vcraft.reborn.client.performance.Config;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.FlameFeatureRenderer;
import net.minecraft.client.renderer.feature.FlameFeatureRenderer.Submit;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(FlameFeatureRenderer.class)
public abstract class FlameFeatureRendererSoulFireMixin {
    @WrapOperation(
        method = "buildGroup",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/feature/FlameFeatureRenderer;prepare(Lnet/minecraft/client/renderer/feature/FlameFeatureRenderer$Submit;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"
        )
    )
    private void vcraft$flameSprites(
        FlameFeatureRenderer var1,
        Submit var2,
        VertexConsumer var3,
        TextureAtlasSprite var4,
        TextureAtlasSprite var5,
        Operation<Void> var6,
        @Local(argsOnly = true) FeatureFrameContext var7
    ) {
        EntityRenderState var9 = var2.entityRenderState();
        if (!(var9 instanceof LivingEntityRenderState) || !var9.displayFireAnimation || !Config.burningEntityColorAnimationEnabled()) {
            SoulFireRenderStateAccess var8;
            if (var9 instanceof SoulFireRenderStateAccess && (var8 = (SoulFireRenderStateAccess)var9).vcraft$isSoulFire()) {
                var6.call(var1, var2, var3, SoulFire.soulSprite0(var7.atlasManager()), SoulFire.soulSprite1(var7.atlasManager()));
            } else {
                var6.call(var1, var2, var3, var4, var5);
            }
        }
    }
}
