package com.vcraft.reborn.mixin.client.particles;

import com.vcraft.reborn.client.particles.access.SoulFireRenderStateAccess;
import com.vcraft.reborn.client.particles.entity.SoulFire;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(EntityRenderer.class)
public abstract class EntityRendererSoulFireMixin {
    @Inject(method = "finalizeRenderState", at = @At("TAIL"))
    private void vcraft$soulFire(Entity var1, EntityRenderState var2, CallbackInfo var3) {
        ((SoulFireRenderStateAccess)var2).vcraft$setSoulFire(SoulFire.isSoulFire(var1, var2.displayFireAnimation));
    }
}
