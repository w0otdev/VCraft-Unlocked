package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.ArrowHitPlayerTracker;
import com.vcraft.reborn.client.ShieldDisableSparkTracker;
import com.vcraft.reborn.client.motion.projectile.ProjectileTumble;
import com.vcraft.reborn.client.particles.armor.ArmorProtectionSparkle;
import com.vcraft.reborn.client.particles.entity.GoldenAppleAura;
import com.vcraft.reborn.client.particles.entity.JumpBoost;
import com.vcraft.reborn.client.particles.item.ItemDropGlow;
import com.vcraft.reborn.client.particles.player.PlayerDust;
import com.vcraft.reborn.client.particles.projectile.ChannelingTrident;
import com.vcraft.reborn.client.particles.projectile.EnderPearlBlink;
import com.vcraft.reborn.client.particles.world.PotionDrinkRing;
import com.vcraft.reborn.client.util.EntityRenderCache;
import com.vcraft.reborn.client.util.LevelLifecycle;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ClientLevel.class)
public abstract class ClientLevelEntityRenderCacheMixin {
    @Inject(method = "addEntity", at = @At("TAIL"))
    private void vcraft$entityAdded(Entity var1, CallbackInfo var2) {
        ClientLevel var3 = (ClientLevel)this;
        if (LevelLifecycle.isShown(var3)) {
            LevelLifecycle.levelIs(var3);
            EntityRenderCache.onEntityAdded(var3, var1);
        }
    }

    @Inject(method = "removeEntity", at = @At("HEAD"))
    private void vcraft$entityRemoved(int var1, RemovalReason var2, CallbackInfo var3) {
        ClientLevel var4 = (ClientLevel)this;
        if (LevelLifecycle.isShown(var4)) {
            EntityRenderCache.onEntityRemoved(var4, var1);
            JumpBoost.getInstance().onEntityRemoved(var1);
            GoldenAppleAura.getInstance().onEntityRemoved(var1);
            PotionDrinkRing.getInstance().onEntityRemoved(var1);
            ArmorProtectionSparkle.getInstance().onEntityRemoved(var1);
            ItemDropGlow.getInstance().onEntityRemoved(var1);
            ChannelingTrident.getInstance().onEntityRemoved(var1);
            EnderPearlBlink.getInstance().onEntityRemoved(var1);
            PlayerDust.getInstance().onEntityRemoved(var1);
            ProjectileTumble.getInstance().onEntityRemoved(var1);
            ArrowHitPlayerTracker.onEntityRemoved(var1);
            ShieldDisableSparkTracker.onEntityRemoved(var1);
        }
    }
}
