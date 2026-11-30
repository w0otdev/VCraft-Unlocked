package com.vcraft.reborn.mixin.client.particles;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.vcraft.reborn.client.particles.player.EatingCrumbs;
import com.vcraft.reborn.client.particles.player.FoodEffectBursts;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(Consumable.class)
public abstract class ConsumableFxMixin {
    @Inject(method = "emitParticlesAndSounds", at = @At("HEAD"))
    private void vcraft$drinkDroplets(RandomSource var1, LivingEntity var2, ItemStack var3, int var4, CallbackInfo var5) {
        Consumable var6 = (Consumable)this;
        if (!var6.hasConsumeParticles() && var6.animation() == ItemUseAnimation.DRINK) {
            EatingCrumbs.droplets(var2, var3, var4);
        }
    }

    @Inject(method = "onConsume", at = @At("HEAD"))
    private void vcraft$finished(Level var1, LivingEntity var2, ItemStack var3, CallbackInfoReturnable<ItemStack> var4) {
        if (var1.isClientSide() && var2 instanceof AbstractClientPlayer var5) {
            FoodEffectBursts.getInstance().consumed(var5, var3, (Consumable)this);
        }
    }

    @WrapWithCondition(
        method = "emitParticlesAndSounds",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;spawnItemParticles(Lnet/minecraft/world/item/ItemStack;I)V")
    )
    private boolean vcraft$crumbs(LivingEntity var1, ItemStack var2, int var3) {
        Consumable var4 = (Consumable)this;
        boolean var5 = var4.animation() == ItemUseAnimation.DRINK ? EatingCrumbs.droplets(var1, var2, var3) : EatingCrumbs.crumbs(var1, var2, var3);
        return !var5;
    }
}
