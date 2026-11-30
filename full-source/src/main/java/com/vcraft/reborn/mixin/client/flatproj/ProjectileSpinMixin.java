package com.vcraft.reborn.mixin.client.flatproj;

import com.vcraft.reborn.client.flatproj.access.ProjectileSpinAccess;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Projectile.class)
public class ProjectileSpinMixin implements ProjectileSpinAccess {
    @Unique
    private float vcraft$spinRoll;
    @Unique
    private int vcraft$spinTick = Integer.MIN_VALUE;

    @Override
    public float vcraft$spinRoll() {
        return this.vcraft$spinRoll;
    }

    @Override
    public int vcraft$spinTick() {
        return this.vcraft$spinTick;
    }

    @Override
    public void vcraft$setSpin(float var1, int var2) {
        this.vcraft$spinRoll = var1;
        this.vcraft$spinTick = var2;
    }
}
