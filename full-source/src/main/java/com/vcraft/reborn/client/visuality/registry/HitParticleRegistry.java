package com.vcraft.reborn.client.visuality.registry;

import com.vcraft.reborn.client.visuality.VisualityClient;
import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

public final class HitParticleRegistry {
    public static final ArrayList<HitParticleRegistry.Entry> ENTRIES = new ArrayList<>();

    private HitParticleRegistry() {
    }

    public static void reload() {
        ENTRIES.clear();
        ArrayList var0 = new ArrayList();
        VisualityClient.CONFIG.hitParticleEntries.forEach(var1 -> {
            String[] var3 = var1.split("/");
            if (var3.length == 2) {
                Optional var4 = getEntityFromString(var3[0]);
                Optional var5 = getParticleFromString(var3[1]);
                ParticleType var2;
                if (var4.isPresent() && var5.isPresent() && (var2 = (ParticleType)var5.get()) instanceof ParticleOptions) {
                    ParticleOptions var6 = (ParticleOptions)var2;
                    var0.add(new HitParticleRegistry.Entry((EntityType<?>)var4.get(), var6));
                }
            }
        });
        ENTRIES.addAll(var0);
    }

    private static Optional<EntityType<?>> getEntityFromString(String var0) {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(var0));
    }

    private static Optional<ParticleType<?>> getParticleFromString(String var0) {
        return BuiltInRegistries.PARTICLE_TYPE.getOptional(Identifier.parse(var0));
    }

    public record Entry(EntityType<?> entity, ParticleOptions particle) {
    }
}
