package com.vcraft.reborn.mixin.client.motion;

import com.vcraft.reborn.client.motion.projectile.ThrownTumbleState;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Environment(EnvType.CLIENT)
@Mixin(ThrownItemRenderState.class)
public abstract class ThrownItemTumbleStateMixin implements ThrownTumbleState {
    @Unique
    private int vcraft$entityId = -1;
    @Unique
    private boolean vcraft$animated;
    @Unique
    private float vcraft$partialTick;

    @Override
    public void vcraft$setTumble(int var1, boolean var2, float var3) {
        this.vcraft$entityId = var1;
        this.vcraft$animated = var2;
        this.vcraft$partialTick = var3;
    }

    @Override
    public int vcraft$tumbleEntityId() {
        return this.vcraft$entityId;
    }

    @Override
    public boolean vcraft$tumbleAnimated() {
        return this.vcraft$animated;
    }

    @Override
    public float vcraft$tumblePartialTick() {
        return this.vcraft$partialTick;
    }
}
