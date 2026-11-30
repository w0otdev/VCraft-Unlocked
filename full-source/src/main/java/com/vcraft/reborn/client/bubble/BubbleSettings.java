package com.vcraft.reborn.client.bubble;

import com.vcraft.reborn.client.performance.Config;
import java.util.function.BooleanSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class BubbleSettings {
    public static final String EFFECT_ID = "bubble_pop";
    public static BooleanSupplier physics = () -> {
        Config.get();
        return Config.particleInteractionsEnabled();
    };
    public static BooleanSupplier containerBursts = () -> true;
    public static BooleanSupplier explosionBubbles = () -> true;
    public static float lifetimeMultiplier = 2.5F;
    public static int popParticlesPerTick = 48;
    public static int soundsPerTick = 4;
    public static int ripplesPerTick = 8;
    public static int dropletsPerTick = 24;

    private BubbleSettings() {
    }

    public static boolean enabled() {
        Config.get();
        return Config.particleEffectEnabled("bubble_pop");
    }
}
