package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.render.TntExplosionBlastRenderer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(Camera.class)
public abstract class ExplosionCameraShakeMixin {
    @Shadow
    protected abstract void setRotation(float var1, float var2);

    @Shadow
    public abstract float xRot();

    @Shadow
    public abstract float yRot();

    @Inject(method = "update", at = @At("TAIL"))
    private void vcraft$applyExplosionShake(DeltaTracker var1, CallbackInfo var2) {
        float var3 = TntExplosionBlastRenderer.shakePitch();
        float var4 = TntExplosionBlastRenderer.shakeYaw();
        if (var3 != 0.0F || var4 != 0.0F) {
            this.setRotation(this.yRot() + var4, Mth.clamp(this.xRot() + var3, -90.0F, 90.0F));
        }
    }
}
