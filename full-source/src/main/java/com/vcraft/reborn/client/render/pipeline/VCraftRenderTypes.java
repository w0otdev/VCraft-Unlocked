package com.vcraft.reborn.client.render.pipeline;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.vcraft.reborn.client.render.compat.MultiBufferSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderSetup.RenderSetupBuilder;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public final class VCraftRenderTypes {
    private static final Supplier<GpuSampler> NEAREST = () -> RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
    private static final Supplier<GpuSampler> LINEAR = () -> RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
    private static final Map<Identifier, RenderType> ADDITIVE = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> ADDITIVE_CULLED = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> ADDITIVE_NO_DEPTH = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> TRANSLUCENT = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> DUST = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> SMOOTH_ADDITIVE = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> SMOOTH_TRANSLUCENT = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> SOLID_FX = new ConcurrentHashMap<>();
    private static final Function<Identifier, RenderType> NEW_ADDITIVE = var0 -> create(
        "nexora_additive_particle", FxPipelines.ADDITIVE, var0, NEAREST, true, true
    );
    private static final Function<Identifier, RenderType> NEW_ADDITIVE_CULLED = var0 -> create(
        "nexora_additive_particle_culled", FxPipelines.ADDITIVE_CULLED, var0, NEAREST, true, true
    );
    private static final Function<Identifier, RenderType> NEW_ADDITIVE_NO_DEPTH = var0 -> create(
        "nexora_additive_particle_no_depth", FxPipelines.ADDITIVE_NO_DEPTH, var0, NEAREST, true, true
    );
    private static final Function<Identifier, RenderType> NEW_TRANSLUCENT = var0 -> create(
        "nexora_translucent_particle", FxPipelines.TRANSLUCENT, var0, NEAREST, true, true
    );
    private static final Function<Identifier, RenderType> NEW_DUST = var0 -> create("nexora_dust_particle", FxPipelines.DUST, var0, NEAREST, false, true);
    private static final Function<Identifier, RenderType> NEW_SMOOTH_ADDITIVE = var0 -> create(
        "nexora_smooth_additive_particle", FxPipelines.ADDITIVE, var0, LINEAR, true, false
    );
    private static final Function<Identifier, RenderType> NEW_SMOOTH_TRANSLUCENT = var0 -> create(
        "nexora_smooth_translucent_particle", FxPipelines.TRANSLUCENT, var0, LINEAR, true, true
    );
    private static final Function<Identifier, RenderType> NEW_SOLID_FX = var0 -> create("nexora_solid_fx", FxPipelines.SOLID_FX, var0, NEAREST, true, false);

    private VCraftRenderTypes() {
    }

    public static RenderType additiveParticle(Identifier var0) {
        return ADDITIVE.computeIfAbsent(var0, NEW_ADDITIVE);
    }

    public static RenderPipeline guiAdditiveTextured() {
        return FxPipelines.GUI_ADDITIVE_TEXTURED;
    }

    public static RenderType additiveParticleCulled(Identifier var0) {
        return ADDITIVE_CULLED.computeIfAbsent(var0, NEW_ADDITIVE_CULLED);
    }

    public static RenderType additiveParticleNoDepth(Identifier var0) {
        return ADDITIVE_NO_DEPTH.computeIfAbsent(var0, NEW_ADDITIVE_NO_DEPTH);
    }

    public static RenderType translucentParticle(Identifier var0) {
        return TRANSLUCENT.computeIfAbsent(var0, NEW_TRANSLUCENT);
    }

    public static RenderType dustParticle(Identifier var0) {
        return DUST.computeIfAbsent(var0, NEW_DUST);
    }

    public static RenderType smoothAdditiveParticle(Identifier var0) {
        return SMOOTH_ADDITIVE.computeIfAbsent(var0, NEW_SMOOTH_ADDITIVE);
    }

    public static RenderType smoothTranslucentParticle(Identifier var0) {
        return SMOOTH_TRANSLUCENT.computeIfAbsent(var0, NEW_SMOOTH_TRANSLUCENT);
    }

    public static RenderType solidFx(Identifier var0) {
        return SOLID_FX.computeIfAbsent(var0, NEW_SOLID_FX);
    }

    public static VertexConsumer additiveParticleConsumer(MultiBufferSource var0, Identifier var1) {
        return var0.getBuffer(additiveParticle(var1));
    }

    public static VertexConsumer additiveParticleNoDepthConsumer(MultiBufferSource var0, Identifier var1) {
        return var0.getBuffer(additiveParticleNoDepth(var1));
    }

    public static VertexConsumer translucentParticleConsumer(MultiBufferSource var0, Identifier var1) {
        return var0.getBuffer(translucentParticle(var1));
    }

    public static VertexConsumer smoothTranslucentParticleConsumer(MultiBufferSource var0, Identifier var1) {
        return var0.getBuffer(smoothTranslucentParticle(var1));
    }

    public static VertexConsumer smoothAdditiveParticleConsumer(MultiBufferSource var0, Identifier var1) {
        return var0.getBuffer(smoothAdditiveParticle(var1));
    }

    public static VertexConsumer solidFxConsumer(MultiBufferSource var0, Identifier var1) {
        return var0.getBuffer(solidFx(var1));
    }

    public static VertexConsumer dustParticleConsumer(MultiBufferSource var0, Identifier var1) {
        return var0.getBuffer(dustParticle(var1));
    }

    public static RenderPipeline solidFxPipeline() {
        return FxPipelines.SOLID_FX;
    }

    public static RenderPipeline additiveParticlePipeline() {
        return FxPipelines.ADDITIVE;
    }

    public static RenderPipeline additiveParticleLitPipeline() {
        return FxPipelines.ADDITIVE;
    }

    public static RenderPipeline additiveParticleCulledPipeline() {
        return FxPipelines.ADDITIVE_CULLED;
    }

    public static RenderPipeline additiveParticleNoDepthPipeline() {
        return FxPipelines.ADDITIVE_NO_DEPTH;
    }

    public static RenderPipeline translucentParticlePipeline() {
        return FxPipelines.TRANSLUCENT;
    }

    public static RenderPipeline dustParticlePipeline() {
        return FxPipelines.DUST;
    }

    public static RenderPipeline emissiveAdditiveParticlePipeline() {
        return FxPipelines.EMISSIVE_ADDITIVE;
    }

    public static RenderPipeline emissiveAdditiveParticleCulledPipeline() {
        return FxPipelines.EMISSIVE_ADDITIVE_CULLED;
    }

    public static RenderPipeline emissiveAdditiveParticleNoDepthPipeline() {
        return FxPipelines.EMISSIVE_ADDITIVE_NO_DEPTH;
    }

    public static RenderPipeline emissiveTranslucentParticlePipeline() {
        return FxPipelines.EMISSIVE_TRANSLUCENT;
    }

    public static RenderPipeline arrowTrailPipeline() {
        return FxPipelines.ARROW_TRAIL;
    }

    private static RenderType create(String var0, RenderPipeline var1, Identifier var2, Supplier<GpuSampler> var3, boolean var4, boolean var5) {
        RenderSetupBuilder var6 = RenderSetup.builder(var1).withTexture("Sampler0", var2, var3);
        if (var4) {
            var6.useLightmap();
        }

        if (var5) {
            var6.sortOnUpload();
        }

        return RenderType.create(var0, var6.createRenderSetup());
    }
}
