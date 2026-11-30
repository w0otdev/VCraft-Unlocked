package com.vcraft.reborn.mixin.client.visuality;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.visuality.VisualityClient;
import com.vcraft.reborn.client.visuality.render.RainColumnColorAccess;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.WeatherEffectRenderer.ColumnInstance;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WeatherEffectRenderer.class)
public abstract class WeatherEffectRendererRainColorMixin {
    private static final Identifier VCRAFT$VISUALITY$COLORLESS_RAIN = VisualityClient.id("textures/environment/colorless_rain.png");

    @ModifyExpressionValue(
        method = "prepare",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/WeatherEffectRenderer;RAIN_LOCATION:Lnet/minecraft/resources/Identifier;")
    )
    private Identifier vcraft$visuality$useColorlessRainTexture(Identifier var1) {
        return VisualityClient.biomeColoredRain() ? VCRAFT$VISUALITY$COLORLESS_RAIN : var1;
    }

    @WrapOperation(
        method = "extractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/WeatherEffectRenderer;createRainColumnInstance(Lnet/minecraft/util/RandomSource;JIIIIIF)Lnet/minecraft/client/renderer/WeatherEffectRenderer$ColumnInstance;"
        )
    )
    private ColumnInstance vcraft$visuality$applyBiomeColorToRainColumn(
        WeatherEffectRenderer var1,
        RandomSource var2,
        long var3,
        int var5,
        int var6,
        int var7,
        int var8,
        int var9,
        float var10,
        Operation<ColumnInstance> var11,
        ClientLevel var12,
        @Local MutableBlockPos var13
    ) {
        ColumnInstance var14 = (ColumnInstance)var11.call(var1, var2, var3, var5, var6, var7, var8, var9, var10);
        if (VisualityClient.biomeColoredRain()) {
            int var15 = var12.getBiome(var13.immutable()).value().getWaterColor();
            ((RainColumnColorAccess)var14).vcraft$visuality$setRainColor(var15);
        }

        return var14;
    }

    @WrapOperation(
        method = "prepareInstances",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setColor(I)Lcom/mojang/blaze3d/vertex/VertexConsumer;")
    )
    private VertexConsumer vcraft$visuality$replaceRainColumnColor(VertexConsumer var1, int var2, Operation<VertexConsumer> var3, @Local ColumnInstance var4) {
        int var5 = ((RainColumnColorAccess)var4).vcraft$visuality$getRainColor();
        return var5 != -1 ? (VertexConsumer)var3.call(var1, ARGB.color(ARGB.alpha(var2), var5)) : (VertexConsumer)var3.call(var1, var2);
    }
}
