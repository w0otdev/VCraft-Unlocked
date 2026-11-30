package com.vcraft.reborn.client.visuality;

import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.visuality.config.VisualityConfig;
import com.vcraft.reborn.client.visuality.registry.HitParticleRegistry;
import com.vcraft.reborn.client.visuality.registry.VisualityEvents;
import com.vcraft.reborn.client.visuality.registry.VisualityParticles;
import net.minecraft.resources.Identifier;

public final class VisualityClient {
    public static final String MOD_ID = "visuality";
    public static final VisualityConfig CONFIG = new VisualityConfig();
    private static boolean initialized;

    private VisualityClient() {
    }

    public static void initialize() {
        if (!initialized) {
            initialized = true;
            VisualityParticles.init();
            VisualityEvents.init();
            HitParticleRegistry.reload();
        }
    }

    public static Identifier id(String var0) {
        return Identifier.fromNamespaceAndPath("visuality", var0);
    }

    public static boolean slimeBlobs() {
        if (!CONFIG.slimeEnabled) {
            return false;
        }

        Config.get();
        return Config.particleEffectEnabled("slime_blobs");
    }

    public static boolean chargedCreeperSparks() {
        if (!CONFIG.chargeEnabled) {
            return false;
        }

        Config.get();
        return Config.particleEffectEnabled("charged_creeper_sparks");
    }

    public static boolean soulParticles() {
        if (!CONFIG.soulEnabled) {
            return false;
        }

        Config.get();
        return Config.particleEffectEnabled("soul_particles");
    }

    public static boolean mobHitParticles() {
        if (!CONFIG.hitParticlesEnabled) {
            return false;
        }

        Config.get();
        return Config.particleEffectEnabled("mob_hit_particles");
    }

    public static boolean biomeColoredRain() {
        if (!CONFIG.biomeColoredRain) {
            return false;
        }

        Config.get();
        return Config.particleEffectEnabled("biome_rain_color");
    }

    public static boolean biomeColoredBubbles() {
        Config.get();
        return Config.particleEffectEnabled("biome_bubble_color");
    }
}
