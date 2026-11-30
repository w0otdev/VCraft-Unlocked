package com.vcraft.reborn.client.motion.projectile;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.vcraft.reborn.client.performance.Config;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import org.joml.Quaternionf;

@Environment(EnvType.CLIENT)
public final class ProjectileTumble {
    private static final ProjectileTumble INSTANCE = new ProjectileTumble();
    private static final float FULL_TURN = 360.0F;
    private static final float[] AXIS_SPEED = new float[]{0.55F, 0.75F, 1.0F};
    private static final float SPEED_JITTER = 0.35F;
    private final Int2ObjectOpenHashMap<ProjectileTumble.Spin> spins = new Int2ObjectOpenHashMap<>();
    private final Quaternionf rotation = new Quaternionf();
    private ProjectileTumble.Spin active;
    private float activePartialTick;

    private ProjectileTumble() {
    }

    public static ProjectileTumble getInstance() {
        return INSTANCE;
    }

    public static boolean spins(Entity var0) {
        return var0 instanceof ThrownEgg
            || var0 instanceof Snowball
            || var0 instanceof ThrownEnderpearl
            || var0 instanceof AbstractThrownPotion
            || var0 instanceof ThrownExperienceBottle;
    }

    public static boolean enabled() {
        return Config.projectilePhysicsEnabled();
    }

    private ProjectileTumble.Spin spinFor(int var1) {
        ProjectileTumble.Spin var2 = this.spins.get(var1);
        if (var2 == null) {
            var2 = new ProjectileTumble.Spin();
            ThreadLocalRandom var3 = ThreadLocalRandom.current();

            for (int var4 = 0; var4 < 3; var4++) {
                var2.angles[var4] = var3.nextFloat() * 360.0F;
                float var5 = 360.0F * AXIS_SPEED[var4] + var3.nextFloat() * 360.0F * 0.35F;
                var2.speeds[var4] = var3.nextBoolean() ? var5 : -var5;
            }

            this.spins.put(var1, var2);
        }

        return var2;
    }

    public void tick(Entity var1) {
        ProjectileTumble.Spin var2 = this.spinFor(var1.getId());

        for (int var3 = 0; var3 < 3; var3++) {
            float var4 = (var2.angles[var3] + var2.speeds[var3] / 20.0F) % 360.0F;
            var2.angles[var3] = var4 < 0.0F ? var4 + 360.0F : var4;
        }
    }

    public void beginRender(int var1, boolean var2, float var3) {
        this.active = var2 && var1 >= 0 ? this.spinFor(var1) : null;
        this.activePartialTick = var3;
    }

    public void endRender() {
        this.active = null;
    }

    public void apply(Pose var1) {
        ProjectileTumble.Spin var2 = this.active;
        if (var2 != null) {
            float var3 = var2.angles[0] + var2.speeds[0] * this.activePartialTick / 20.0F;
            float var4 = var2.angles[1] + var2.speeds[1] * this.activePartialTick / 20.0F;
            float var5 = var2.angles[2] + var2.speeds[2] * this.activePartialTick / 20.0F;
            var1.rotate(this.rotation.rotationXYZ((float)Math.toRadians(var3), (float)Math.toRadians(var4), (float)Math.toRadians(var5)));
        }
    }

    public void onEntityRemoved(int var1) {
        this.spins.remove(var1);
    }

    public void onLevelChanged() {
        this.spins.clear();
        this.active = null;
    }

    private static final class Spin {
        final float[] angles = new float[3];
        final float[] speeds = new float[3];
    }
}
