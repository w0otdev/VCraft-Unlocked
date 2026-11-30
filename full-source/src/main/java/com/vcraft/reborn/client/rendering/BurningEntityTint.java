package com.vcraft.reborn.client.rendering;

import com.vcraft.reborn.client.performance.Config;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;

@Environment(EnvType.CLIENT)
public final class BurningEntityTint {
    public static final float NO_OVERLAY_PROGRESS = -1.0F;
    static final int VARIANTS = 2;
    private static final float CYCLE_TICKS = 48.0F;
    private static final float RISE_PART = 0.3F;
    private static final float MIN_OPACITY = 0.25F;
    private static final float MAX_OPACITY = 0.4F;
    private static final int DEEP_FIRE = -4699136;
    private static final int LIGHT_FIRE = -1657296;
    private static final int[] SHADES = new int[]{ARGB.srgbLerp(0.25F, -4699136, -1657296), ARGB.srgbLerp(0.75F, -4699136, -1657296)};

    private BurningEntityTint() {
    }

    public static boolean shouldApplyTo(LivingEntity var0) {
        return !var0.fireImmune();
    }

    public static float pulse(LivingEntity var0, float var1) {
        Config.get();
        if (Config.particleEffectEnabled("burning_entity_tint") && var0.displayFireAnimation() && shouldApplyTo(var0)) {
            float var2 = Math.floorMod(mix(var0.getId()), 48);
            float var3 = var0.tickCount + var1 + var2;
            float var4 = var3 % 48.0F / 48.0F;
            return var4 < 0.3F ? (float)Math.sin(var4 / 0.3F * Math.PI / 2.0) : (float)Math.cos((var4 - 0.3F) / 0.7F * Math.PI / 2.0);
        } else {
            return -1.0F;
        }
    }

    public static int variant(UUID var0) {
        long var1 = var0.getMostSignificantBits() ^ var0.getLeastSignificantBits();
        return Math.floorMod(mix((int)(var1 ^ var1 >>> 32)), 2);
    }

    static float opacity(float var0) {
        return 0.25F + 0.15F * var0;
    }

    static int shade(int var0) {
        return SHADES[Math.floorMod(var0, 2)];
    }

    private static int mix(int var0) {
        int var1 = var0;
        var1 ^= var1 >>> 16;
        var1 *= -2048144789;
        var1 ^= var1 >>> 13;
        var1 *= -1028477387;
        return var1 ^ var1 >>> 16;
    }
}
