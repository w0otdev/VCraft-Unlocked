package com.vcraft.reborn.mixin.client.tint;

import com.vcraft.reborn.client.rendering.access.DragonTintState;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.EnderDragonRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Environment(EnvType.CLIENT)
@Mixin(EnderDragonRenderState.class)
public abstract class EnderDragonRenderStateTintMixin implements DragonTintState {
    @Unique
    private float vcraft$hitProgress = -1.0F;

    @Override
    public float vcraft$hitProgress() {
        return this.vcraft$hitProgress;
    }

    @Override
    public void vcraft$setHitProgress(float var1) {
        this.vcraft$hitProgress = var1;
    }
}
