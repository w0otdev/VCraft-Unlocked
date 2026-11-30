package com.vcraft.reborn.client.render.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.vcraft.reborn.client.compat.IrisCompat;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer.Submit;
import net.minecraft.client.renderer.rendertype.RenderType;

@Environment(EnvType.CLIENT)
public final class DeferredBuffers implements MultiBufferSource {
    private static final Pose IDENTITY = new PoseStack().last();
    private final SubmitNodeCollector collector;
    private final boolean afterTerrain;
    private final Map<RenderType, VertexRecorder> recorders = new HashMap<>();

    private DeferredBuffers(SubmitNodeCollector var1, boolean var2) {
        this.collector = var1;
        this.afterTerrain = var2;
    }

    public static DeferredBuffers afterTerrain(SubmitNodeCollector var0) {
        return var0 != null && !IrisCompat.renderingShadowPass() ? new DeferredBuffers(var0, !IrisCompat.shaderPackInUse()) : null;
    }

    public static DeferredBuffers features(SubmitNodeCollector var0) {
        return var0 != null && !IrisCompat.renderingShadowPass() ? new DeferredBuffers(var0, false) : null;
    }

    @Override
    public VertexConsumer getBuffer(RenderType var1) {
        return this.recorders.computeIfAbsent(var1, this::submit);
    }

    private VertexRecorder submit(RenderType var1) {
        VertexRecorder var3 = new VertexRecorder();
        CustomGeometryRenderer var4 = (var1x, var2x) -> var3.replay(var2x);
        if (this.afterTerrain && var1.hasBlending()) {
            SubmitNodeCollector var2 = this.collector;
            if (this.collector instanceof SubmitNodeStorage) {
                SubmitNodeStorage var5 = (SubmitNodeStorage)var2;
                var5.order(0).afterTerrain.submit(new Submit(IDENTITY.copy(), var1, var4));
                return var3;
            }
        }

        this.collector.submitCustomGeometry(new PoseStack(), var1, var4);
        return var3;
    }
}
