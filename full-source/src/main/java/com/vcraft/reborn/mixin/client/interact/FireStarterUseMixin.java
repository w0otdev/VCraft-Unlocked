package com.vcraft.reborn.mixin.client.interact;

import com.vcraft.reborn.client.interact.HeatFx;
import com.vcraft.reborn.client.interact.place.PlaceAnimator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({FlintAndSteelItem.class, FireChargeItem.class})
public abstract class FireStarterUseMixin {
    @Inject(method = "useOn", at = @At("RETURN"))
    private void vcraft$fireFx(UseOnContext var1, CallbackInfoReturnable<InteractionResult> var2) {
        if (((InteractionResult)var2.getReturnValue()).consumesAction()) {
            HeatFx.fireStarted(var1.getLevel(), var1.getClickLocation(), var1.getClickedFace(), this instanceof FireChargeItem);
            if (var1.getLevel() instanceof ClientLevel var4) {
                PlaceAnimator.ignited(var4, var1.getClickedPos().relative(var1.getClickedFace()));
            }
        }
    }
}
