package com.vcraft.reborn.mixin.client.tint;

import com.vcraft.reborn.client.rendering.access.EntityTintState;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Environment(EnvType.CLIENT)
@Mixin(LivingEntityRenderState.class)
public abstract class LivingEntityRenderStateTintMixin implements EntityTintState {
    @Unique
    private float vcraft$hitProgress = -1.0F;
    @Unique
    private float vcraft$burnPulse = -1.0F;
    @Unique
    private int vcraft$burnVariant;

    @Override
    public float vcraft$hitProgress() {
        return this.vcraft$hitProgress;
    }

    @Override
    public void vcraft$setHitProgress(float var1) {
        this.vcraft$hitProgress = var1;
    }

    @Override
    public float vcraft$burnPulse() {
        return this.vcraft$burnPulse;
    }

    @Override
    public int vcraft$burnVariant() {
        return this.vcraft$burnVariant;
    }

    @Override
    public void vcraft$setBurn(float var1, int var2) {
        this.vcraft$burnPulse = var1;
        this.vcraft$burnVariant = var2;
    }
}
