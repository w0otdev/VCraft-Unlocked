package com.vcraft.reborn.mixin.client.tint;

import com.vcraft.reborn.client.rendering.HitFlash;
import com.vcraft.reborn.client.rendering.access.HitFlashAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(LivingEntity.class)
public abstract class LivingEntityHitFlashMixin implements HitFlashAccess {
    @Unique
    private long vcraft$flashStart = -1L;
    @Unique
    private boolean vcraft$flashSuppressing;

    @Override
    public long vcraft$hitFlashStart() {
        return this.vcraft$flashStart;
    }

    @Override
    public void vcraft$setHitFlashStart(long var1) {
        this.vcraft$flashStart = var1;
    }

    @Override
    public boolean vcraft$hitFlashSuppressing() {
        return this.vcraft$flashSuppressing;
    }

    @Override
    public void vcraft$setHitFlashSuppressing(boolean var1) {
        this.vcraft$flashSuppressing = var1;
    }

    @Inject(method = "handleDamageEvent", at = @At("TAIL"))
    private void vcraft$flashOnDamage(DamageSource var1, CallbackInfo var2) {
        LivingEntity var3 = (LivingEntity)this;
        if (var3.level().isClientSide()) {
            HitFlash.trigger(var3);
        }
    }
}
