package com.vcraft.reborn.hook;

import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;

public final class DamageVignetteHookBridge {
    private static volatile Consumer<Entity> enderPearlListener;

    private DamageVignetteHookBridge() {
    }

    public static void register(Consumer<Entity> var0) {
        enderPearlListener = var0;
    }

    public static void triggerEnderPearlImpact(Entity var0) {
        Consumer var1 = enderPearlListener;
        if (var0 != null && var1 != null) {
            try {
                var1.accept(var0);
            } catch (RuntimeException var3) {
            }
        }
    }
}
