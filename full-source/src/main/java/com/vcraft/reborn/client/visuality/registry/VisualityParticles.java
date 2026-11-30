package com.vcraft.reborn.client.visuality.registry;

import com.vcraft.reborn.client.visuality.VisualityClient;
import com.vcraft.reborn.client.visuality.particle.ChargeParticle;
import com.vcraft.reborn.client.visuality.particle.FeatherParticle;
import com.vcraft.reborn.client.visuality.particle.SlimeParticle;
import com.vcraft.reborn.client.visuality.particle.SolidFallingParticle;
import com.vcraft.reborn.client.visuality.particle.SoulParticle;
import com.vcraft.reborn.client.visuality.particle.WaterCircleParticle;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry.PendingParticleProvider;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class VisualityParticles {
    public static final Map<SimpleParticleType, PendingParticleProvider<SimpleParticleType>> FACTORIES = new LinkedHashMap<>();
    public static final SimpleParticleType BONE = add("bone", SolidFallingParticle.Factory::new);
    public static final SimpleParticleType WITHER_BONE = add("wither_bone", SolidFallingParticle.Factory::new);
    public static final SimpleParticleType FEATHER = add("feather", FeatherParticle.Factory::new);
    public static final SimpleParticleType COLD_FEATHER = add("cold_feather", FeatherParticle.Factory::new);
    public static final SimpleParticleType WARM_FEATHER = add("warm_feather", FeatherParticle.Factory::new);
    public static final SimpleParticleType SMALL_SLIME_BLOB = add("small_slime_blob", SlimeParticle.Factory::new);
    public static final SimpleParticleType MEDIUM_SLIME_BLOB = add("medium_slime_blob", SlimeParticle.Factory::new);
    public static final SimpleParticleType BIG_SLIME_BLOB = add("big_slime_blob", SlimeParticle.Factory::new);
    public static final SimpleParticleType CHARGE = add("charge", ChargeParticle.Factory::new);
    public static final SimpleParticleType WATER_CIRCLE = add("water_circle", WaterCircleParticle.Factory::new);
    public static final SimpleParticleType EMERALD = add("emerald", SolidFallingParticle.Factory::new);
    public static final SimpleParticleType GOLD = add("gold", SolidFallingParticle.Factory::new);
    public static final SimpleParticleType GUNPOWDER = add("gunpowder", SolidFallingParticle.Factory::new);
    public static final SimpleParticleType BOGGED = add("bogged", SolidFallingParticle.Factory::new);
    public static final SimpleParticleType STRAY = add("stray", SolidFallingParticle.Factory::new);
    public static final SimpleParticleType PARCHED = add("parched", SolidFallingParticle.Factory::new);
    public static final SimpleParticleType BLAZE_ROD = add("blaze_rod", SolidFallingParticle.Factory::new);
    public static final SimpleParticleType BREEZE_ROD = add("breeze_rod", SolidFallingParticle.Factory::new);
    public static final SimpleParticleType STRIDER = add("strider", FeatherParticle.Factory::new);
    public static final SimpleParticleType PHANTOM = add("phantom", FeatherParticle.Factory::new);
    public static final SimpleParticleType SOUL = add("soul", SoulParticle.Factory::new);

    private VisualityParticles() {
    }

    public static void init() {
        ParticleProviderRegistry var0 = ParticleProviderRegistry.getInstance();
        FACTORIES.forEach((var1, var2) -> var0.register(var1, (PendingParticleProvider<SimpleParticleType>)var2));
    }

    private static SimpleParticleType add(String var0, PendingParticleProvider<SimpleParticleType> var1) {
        SimpleParticleType var2 = Registry.register(BuiltInRegistries.PARTICLE_TYPE, VisualityClient.id(var0), FabricParticleTypes.simple());
        FACTORIES.put(var2, var1);
        return var2;
    }
}
