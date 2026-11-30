package com.vcraft.reborn.client.render.pipeline;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public final class FxPipelines {
    static final BlendFunction ADDITIVE_BLEND = new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE, BlendFactor.ZERO, BlendFactor.ONE);
    static final BlendFunction TRANSLUCENT_BLEND = new BlendFunction(
        BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA, BlendFactor.ONE, BlendFactor.ONE_MINUS_SRC_ALPHA
    );
    private static final Optional<DepthStencilState> TEST_ONLY = Optional.of(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false));
    private static final Optional<DepthStencilState> TEST_AND_WRITE = Optional.of(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true));
    private static final Optional<DepthStencilState> NO_DEPTH = Optional.empty();
    public static final RenderPipeline SOLID_FX = entity("solid_fx", false, null, true, TEST_AND_WRITE);
    public static final RenderPipeline ADDITIVE = entity("additive_particle", false, ADDITIVE_BLEND, false, TEST_ONLY);
    public static final RenderPipeline ADDITIVE_CULLED = entity("additive_particle_culled", false, ADDITIVE_BLEND, true, TEST_ONLY);
    public static final RenderPipeline ADDITIVE_NO_DEPTH = entity("additive_particle_no_depth", false, ADDITIVE_BLEND, false, NO_DEPTH);
    public static final RenderPipeline TRANSLUCENT = entity("translucent_particle", false, TRANSLUCENT_BLEND, false, TEST_ONLY);
    public static final RenderPipeline DUST = entity("dust_particle", true, TRANSLUCENT_BLEND, false, TEST_ONLY);
    public static final RenderPipeline EMISSIVE_ADDITIVE = entity("emissive_additive_particle", true, ADDITIVE_BLEND, false, TEST_ONLY);
    public static final RenderPipeline EMISSIVE_ADDITIVE_CULLED = entity("emissive_additive_particle_culled", true, ADDITIVE_BLEND, true, TEST_ONLY);
    public static final RenderPipeline EMISSIVE_ADDITIVE_NO_DEPTH = entity("emissive_additive_particle_no_depth", true, ADDITIVE_BLEND, false, NO_DEPTH);
    public static final RenderPipeline EMISSIVE_TRANSLUCENT = entity("emissive_translucent_particle", true, TRANSLUCENT_BLEND, false, TEST_ONLY);
    public static final RenderPipeline ARROW_TRAIL = RenderPipelines.register(
        RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(id("arrow_trail"))
            .withVertexShader("core/rendertype_lightning")
            .withFragmentShader("core/rendertype_lightning")
            .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(TEST_ONLY)
            .build()
    );
    public static final RenderPipeline GUI_ADDITIVE_TEXTURED = RenderPipelines.register(
        RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
            .withLocation(id("gui_additive_textured"))
            .withColorTargetState(new ColorTargetState(ADDITIVE_BLEND))
            .build()
    );

    private FxPipelines() {
    }

    public static void bootstrap() {
    }

    private static RenderPipeline entity(String var0, boolean var1, BlendFunction var2, boolean var3, Optional<DepthStencilState> var4) {
        Builder var5 = RenderPipeline.builder(var1 ? RenderPipelines.ENTITY_EMISSIVE_SNIPPET : RenderPipelines.ENTITY_SNIPPET)
            .withLocation(id(var0))
            .withShaderDefine("NO_OVERLAY")
            .withShaderDefine("NO_CARDINAL_LIGHTING")
            .withCull(var3)
            .withDepthStencilState(var4);
        if (var1) {
            var5.withShaderDefine("ALPHA_CUTOUT", 0.01F);
        }

        var5.withColorTargetState(var2 != null ? new ColorTargetState(var2) : ColorTargetState.DEFAULT);
        return RenderPipelines.register(var5.build());
    }

    private static Identifier id(String var0) {
        return Identifier.fromNamespaceAndPath("vcraft-reborn", "pipeline/" + var0);
    }
}
