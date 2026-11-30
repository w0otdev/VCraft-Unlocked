package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.ArrowHitPlayerTracker;
import com.vcraft.reborn.client.hud.widget.ComboCounterWidget;
import com.vcraft.reborn.client.hud.widget.TargetHudWidget;
import com.vcraft.reborn.client.particles.combat.HitSparks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ClientPacketListener.class)
public abstract class ClientDamageEventFxMixin {
    @Shadow
    private ClientLevel level;

    @Inject(method = "handleDamageEvent", at = @At("TAIL"))
    private void vcraft$damageEvent(ClientboundDamageEventPacket var1, CallbackInfo var2) {
        if (this.level != null && var1.sourceDirectId() >= 0) {
            Entity var5 = this.level.getEntity(var1.entityId());
            Entity var6 = this.level.getEntity(var1.sourceDirectId());
            Entity var7 = var1.sourceCauseId() >= 0 ? this.level.getEntity(var1.sourceCauseId()) : null;
            LocalPlayer var8 = Minecraft.getInstance().player;
            if (var5 instanceof LivingEntity var9 && var5 != var8 && var8 != null && byLocalProjectile(var1, var8, var6, var7)) {
                TargetHudWidget.recordProjectileHitTarget(var9);
            }

            if (var5 instanceof LivingEntity && var5 != var8 && var8 != null && (var7 == var8 || var6 == var8)) {
                ComboCounterWidget.recordDamageEvent(var1.entityId());
            }

            ArrowHitPlayerTracker.handleArrowDamage(var1.entityId(), var1.sourceDirectId());
            if (var5 != null) {
                if (var6 instanceof AbstractArrow var11) {
                    if (!(var5 instanceof Player) || var5 == var8) {
                        Vec3 var12 = var11.getDeltaMovement().reverse();
                        if (var12.lengthSqr() < 1.0E-6) {
                            var12 = var11.position().subtract(var5.position());
                        }

                        if (var12.lengthSqr() >= 1.0E-6) {
                            HitSparks.arrowImpact(var11, var11.position(), var12);
                        }
                    }
                } else {
                    Entity var4 = var7 != null ? var7 : var6;
                    if (var6 instanceof LivingEntity && var6 == var4 && var5 instanceof LivingEntity && var5 != var6) {
                        HitSparks.meleeHit(var5, var6);
                    }

                    Player var3;
                    if (var4 instanceof Player && (var3 = (Player)var4).isAutoSpinAttack() && var3.getWeaponItem().is(Items.TRIDENT)) {
                        Vec3 var10 = var3.getDeltaMovement();
                        if (var10.lengthSqr() < 1.0E-6) {
                            var10 = var5.position().subtract(var3.position());
                        }

                        if (var10.lengthSqr() >= 1.0E-6) {
                            HitSparks.impact(var5.getBoundingBox().getCenter(), var10);
                        }
                    }
                }
            }
        }
    }

    private static boolean byLocalProjectile(ClientboundDamageEventPacket var0, Player var1, Entity var2, Entity var3) {
        Projectile var4;
        if (var2 instanceof Projectile && (var4 = (Projectile)var2).getOwner() == var1) {
            return true;
        } else {
            return var3 instanceof Projectile && (var4 = (Projectile)var3).getOwner() == var1 ? true : var3 == var1 && var0.sourceDirectId() != var1.getId();
        }
    }
}
