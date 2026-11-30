package com.vcraft.reborn.client.flatproj;

import com.vcraft.reborn.mixin.client.flatproj.AbstractArrowAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;

@Environment(EnvType.CLIENT)
public final class ArrowInfo {
    private ArrowInfo() {
    }

    public static boolean isInGround(AbstractArrow var0) {
        return ((AbstractArrowAccess)var0).vcraft$isInGround();
    }

    public static boolean isFlying(AbstractArrow var0) {
        return !isInGround(var0);
    }

    public static float speed(AbstractArrow var0) {
        return isInGround(var0) ? 0.0F : speed((Entity)var0);
    }

    public static float speed(Entity var0) {
        return (float)var0.getDeltaMovement().length();
    }
}
