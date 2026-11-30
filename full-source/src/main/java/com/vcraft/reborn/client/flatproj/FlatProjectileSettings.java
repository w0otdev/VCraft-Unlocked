package com.vcraft.reborn.client.flatproj;

import com.vcraft.reborn.client.performance.Config;
import java.util.function.BooleanSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class FlatProjectileSettings {
    public static BooleanSupplier arrows = () -> true;
    public static BooleanSupplier tridents = () -> true;
    public static BooleanSupplier fireworks = () -> true;
    public static BooleanSupplier streak = () -> true;
    public static BooleanSupplier tippedColour = () -> true;
    public static float arrowSpriteAngle = -45.0F;
    public static float tridentSpriteAngle = -45.0F;
    public static float fireworkSpriteAngle = -90.0F;
    public static float arrowScale = 1.5F;
    public static float arrowForwardOffset = 0.15F;
    public static float tridentScale = 2.6F;
    public static float tridentForwardOffset = -0.55F;
    public static float fireworkScale = 1.5F;
    public static float fireworkForwardOffset = 0.125F;
    public static float rollPerSpeed = 22.5F;
    public static float fireworkRoll = 22.5F;
    public static float wobbleDegrees = 3.5F;

    private FlatProjectileSettings() {
    }

    public static boolean spinEnabled() {
        Config.get();
        return Config.projectilePhysicsEnabled();
    }
}
