package com.vcraft.reborn.client.render.compat;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.rendertype.RenderType;

@FunctionalInterface
@Environment(EnvType.CLIENT)
public interface MultiBufferSource {
    VertexConsumer getBuffer(RenderType var1);
}
