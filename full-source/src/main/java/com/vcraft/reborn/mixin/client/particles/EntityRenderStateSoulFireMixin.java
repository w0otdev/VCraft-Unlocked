package com.vcraft.reborn.mixin.client.particles;

import com.vcraft.reborn.client.particles.access.SoulFireRenderStateAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Environment(EnvType.CLIENT)
@Mixin(EntityRenderState.class)
public abstract class EntityRenderStateSoulFireMixin implements SoulFireRenderStateAccess {
    @Unique
    private boolean vcraft$soulFire;

    @Override
    public void vcraft$setSoulFire(boolean var1) {
        this.vcraft$soulFire = var1;
    }

    @Override
    public boolean vcraft$isSoulFire() {
        return this.vcraft$soulFire;
    }
}
