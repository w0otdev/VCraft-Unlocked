package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.hud.widget.ComboCounterWidget;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(LivingEntity.class)
public abstract class LivingEntityComboCounterMixin {
    @Inject(method = "setHealth", at = @At("HEAD"))
    private void vcraft$recordHealthChange(float var1, CallbackInfo var2) {
        LivingEntity var4 = (LivingEntity)this;
        float var5 = var4.getHealth();
        if (!(var5 - var1 <= 0.01F)) {
            int var3;
            try {
                var3 = var4.getId();
            } catch (IllegalStateException var7) {
                return;
            }

            Minecraft var6 = Minecraft.getInstance();
            if (var4.level().isClientSide() && var6.isSameThread()) {
                ComboCounterWidget.recordEntityHealthChange(var3, var5, var1);
            } else {
                var6.execute(() -> ComboCounterWidget.recordEntityHealthChange(var3, var5, var1));
            }
        }
    }
}
