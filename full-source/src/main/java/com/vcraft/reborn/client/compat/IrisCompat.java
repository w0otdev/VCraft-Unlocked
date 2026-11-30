package com.vcraft.reborn.client.compat;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.vcraft.reborn.client.render.pipeline.VCraftRenderTypes;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class IrisCompat {
    private static final Logger LOGGER = LoggerFactory.getLogger("vcraft-reborn");
    private static boolean initialized;
    private static final boolean IRIS = FabricLoader.getInstance().isModLoaded("iris") || FabricLoader.getInstance().isModLoaded("vitrail");
    private static boolean warned;

    private IrisCompat() {
    }

    public static void init() {
        if (!initialized) {
            initialized = true;
            if (FabricLoader.getInstance().isModLoaded("iris") || FabricLoader.getInstance().isModLoaded("vitrail")) {
                try {
                    IrisCompat.Bridge.assignPipelines();
                } catch (Throwable var1) {
                    LOGGER.warn("Could not register Nexora pipelines with Iris", var1);
                }
            }
        }
    }

    public static boolean shaderPackInUse() {
        if (!IRIS) {
            return false;
        }

        try {
            return IrisCompat.Bridge.shaderPackInUse();
        } catch (Throwable var1) {
            if (!warned) {
                warned = true;
                LOGGER.warn("Could not ask Iris whether a shader pack is in use; Nexora effects stay on", var1);
            }

            return false;
        }
    }

    public static boolean renderingShadowPass() {
        if (!IRIS) {
            return false;
        }

        try {
            return IrisCompat.Bridge.renderingShadowPass();
        } catch (Throwable var1) {
            return false;
        }
    }

    private static final class Bridge {
        private static final List<String> BASE = List.of("ENTITIES_TRANSLUCENT", "PARTICLES_TRANSLUCENT", "ENTITIES");
        private static final List<String> ARROW_TRAIL = List.of("BASIC", "TRANSLUCENT", "ENTITIES_TRANSLUCENT");
        private static final List<String> EMISSIVE = List.of("EMISSIVE_ENTITIES", "ENTITIES_TRANSLUCENT", "PARTICLES_TRANSLUCENT", "ENTITIES");
        private static final Set<RenderPipeline> ASSIGNED = new HashSet<>();
        private static boolean lastState;
        private static boolean loggedState;

        static boolean renderingShadowPass() {
            try {
                Class var0 = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                Object var1 = var0.getMethod("getInstance").invoke(null);
                Boolean var2 = (Boolean)var0.getMethod("isRenderingShadowPass").invoke(var1);
                if (Boolean.TRUE.equals(var2)) {
                    return true;
                }
            } catch (Throwable var3) {
            }

            return false;
        }

        static boolean shaderPackInUse() {
            boolean var0 = checkShaderPackInUse();
            if (!loggedState || var0 != lastState) {
                lastState = var0;
                loggedState = true;
                IrisCompat.LOGGER.info("[Nexora] Shaders active state updated: shaderPackInUse={}", var0);
            }

            return var0;
        }

        private static boolean checkShaderPackInUse() {
            try {
                Class var0 = Class.forName("dev.vitrail.render.PackChain");
                Boolean var1 = (Boolean)var0.getMethod("drawingPack").invoke(null);
                if (Boolean.TRUE.equals(var1)) {
                    return true;
                }
            } catch (Throwable var5) {
            }

            try {
                Class var6 = Class.forName("dev.vitrail.render.PackChoice");
                Optional var8 = (Optional)var6.getMethod("session").invoke(null);
                if (var8 != null && var8.isPresent()) {
                    return true;
                }
            } catch (Throwable var4) {
            }

            try {
                Class var7 = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                Object var9 = var7.getMethod("getInstance").invoke(null);
                Boolean var2 = (Boolean)var7.getMethod("isShaderPackInUse").invoke(var9);
                if (Boolean.TRUE.equals(var2)) {
                    return true;
                }
            } catch (Throwable var3) {
            }

            return false;
        }

        static void assignPipelines() {
            try {
                Class var0 = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                Object var1 = var0.getMethod("getInstance").invoke(null);
                Object var2 = program(BASE);
                Object var3 = program(ARROW_TRAIL);
                Object var4 = program(EMISSIVE);
                Object var5 = program(List.of("ENTITIES"));
                assign(var1, VCraftRenderTypes.solidFxPipeline(), var5);
                assign(var1, VCraftRenderTypes.additiveParticlePipeline(), var2);
                assign(var1, VCraftRenderTypes.additiveParticleCulledPipeline(), var2);
                assign(var1, VCraftRenderTypes.additiveParticleLitPipeline(), var2);
                assign(var1, VCraftRenderTypes.additiveParticleNoDepthPipeline(), var2);
                assign(var1, VCraftRenderTypes.translucentParticlePipeline(), var2);
                assign(var1, VCraftRenderTypes.arrowTrailPipeline(), var3);
                assign(var1, VCraftRenderTypes.dustParticlePipeline(), var4);
                assign(var1, VCraftRenderTypes.emissiveAdditiveParticlePipeline(), var4);
                assign(var1, VCraftRenderTypes.emissiveAdditiveParticleCulledPipeline(), var4);
                assign(var1, VCraftRenderTypes.emissiveAdditiveParticleNoDepthPipeline(), var4);
                assign(var1, VCraftRenderTypes.emissiveTranslucentParticlePipeline(), var4);
                IrisCompat.LOGGER.info("Successfully registered Nexora custom pipelines with Iris shaders");
            } catch (Throwable var6) {
                IrisCompat.LOGGER.warn("Failed to reflectively configure Iris pipelines", var6);
            }
        }

        private static void assign(Object var0, RenderPipeline var1, Object var2) {
            if (ASSIGNED.add(var1) && var2 != null) {
                try {
                    Method var3 = var0.getClass().getMethod("assignPipeline", RenderPipeline.class, var2.getClass());
                    var3.invoke(var0, var1, var2);
                } catch (Throwable var4) {
                    IrisCompat.LOGGER.warn("Iris rejected Nexora pipeline {}", var1.getLocation(), var4);
                }
            }
        }

        private static Object program(List<String> var0) {
            try {
                Class var1 = Class.forName("net.irisshaders.iris.api.v0.IrisProgram");

                for (String var3 : var0) {
                    try {
                        return Enum.valueOf(var1, var3);
                    } catch (IllegalArgumentException var5) {
                    }
                }
            } catch (Throwable var6) {
            }

            return null;
        }
    }
}
