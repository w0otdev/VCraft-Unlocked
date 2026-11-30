package com.vcraft.reborn.mixin.client.interact;

import com.vcraft.reborn.client.interact.WorldFx;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.decoration.GlowItemFrame;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(ItemFrame.class)
public abstract class ItemFrameFxMixin {
    @Inject(method = "interact", at = @At("RETURN"))
    private void vcraft$used(Player var1, InteractionHand var2, Vec3 var3, CallbackInfoReturnable<InteractionResult> var4) {
        ItemFrame var5 = (ItemFrame)this;
        if (var5.level().isClientSide() && ((InteractionResult)var4.getReturnValue()).consumesAction()) {
            WorldFx.itemFrameTouched(var5, var5 instanceof GlowItemFrame);
        }
    }

    @Inject(method = "hurtClient", at = @At("RETURN"))
    private void vcraft$hit(DamageSource var1, CallbackInfoReturnable<Boolean> var2) {
        ItemFrame var3 = (ItemFrame)this;
        if (var2.getReturnValueZ()) {
            WorldFx.itemFrameTouched(var3, var3 instanceof GlowItemFrame);
        }
    }
}
