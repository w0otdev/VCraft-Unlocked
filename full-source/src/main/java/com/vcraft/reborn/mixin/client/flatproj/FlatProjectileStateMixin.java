package com.vcraft.reborn.mixin.client.flatproj;

import com.vcraft.reborn.client.flatproj.access.FlatStateAccess;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.entity.state.FireworkRocketRenderState;
import net.minecraft.client.renderer.entity.state.ThrownTridentRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({ArrowRenderState.class, ThrownTridentRenderState.class, FireworkRocketRenderState.class})
public class FlatProjectileStateMixin implements FlatStateAccess {
    @Unique
    private boolean vcraft$flat;
    @Unique
    private ItemStackRenderState vcraft$item;
    @Unique
    private float vcraft$roll;
    @Unique
    private float vcraft$speed;
    @Unique
    private float vcraft$yaw;
    @Unique
    private float vcraft$pitch;
    @Unique
    private int vcraft$streakColor = 16777215;

    @Override
    public boolean vcraft$flat() {
        return this.vcraft$flat;
    }

    @Override
    public void vcraft$setFlat(boolean var1) {
        this.vcraft$flat = var1;
    }

    @Override
    public ItemStackRenderState vcraft$item() {
        if (this.vcraft$item == null) {
            this.vcraft$item = new ItemStackRenderState();
        }

        return this.vcraft$item;
    }

    @Override
    public float vcraft$roll() {
        return this.vcraft$roll;
    }

    @Override
    public void vcraft$setRoll(float var1) {
        this.vcraft$roll = var1;
    }

    @Override
    public float vcraft$speed() {
        return this.vcraft$speed;
    }

    @Override
    public void vcraft$setSpeed(float var1) {
        this.vcraft$speed = var1;
    }

    @Override
    public float vcraft$yaw() {
        return this.vcraft$yaw;
    }

    @Override
    public float vcraft$pitch() {
        return this.vcraft$pitch;
    }

    @Override
    public void vcraft$setAngles(float var1, float var2) {
        this.vcraft$yaw = var1;
        this.vcraft$pitch = var2;
    }

    @Override
    public int vcraft$streakColor() {
        return this.vcraft$streakColor;
    }

    @Override
    public void vcraft$setStreakColor(int var1) {
        this.vcraft$streakColor = var1;
    }
}
