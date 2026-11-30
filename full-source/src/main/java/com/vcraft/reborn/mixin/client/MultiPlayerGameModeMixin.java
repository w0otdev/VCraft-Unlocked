package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.SprintResetTracker;
import com.vcraft.reborn.client.hud.util.BlockBreakProgressAccessor;
import com.vcraft.reborn.client.hud.widget.ComboCounterWidget;
import com.vcraft.reborn.client.performance.Config;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin implements BlockBreakProgressAccessor {
    @Unique
    private static final double SPRINT_HIT_SLOWDOWN = 0.6;
    @Shadow
    private BlockPos destroyBlockPos;
    @Shadow
    private float destroyProgress;
    @Unique
    private boolean vcraft$sprintHitOnPlayer;

    @Override
    public BlockPos vcraft$getDestroyBlockPos() {
        return this.destroyBlockPos;
    }

    @Override
    public float vcraft$getDestroyProgress() {
        return this.destroyProgress;
    }

    @Inject(method = "attack", at = @At("HEAD"))
    private void vcraft$beforeAttack(Player var1, Entity var2, CallbackInfo var3) {
        ComboCounterWidget.recordAttackAttempt(var2);
        boolean var4 = this.vcraft$sprintHitOnPlayer = var2 instanceof Player && var2 != var1 && var1.isSprinting();
        if (this.vcraft$sprintHitOnPlayer) {
            SprintResetTracker.recordSprintAttackReset();
        }
    }

    @Inject(method = "attack", at = @At("TAIL"))
    private void vcraft$afterAttack(Player var1, Entity var2, CallbackInfo var3) {
        if (this.vcraft$sprintHitOnPlayer && var1.isSprinting() && Config.sprintHitSlowdownEnabled()) {
            var1.setDeltaMovement(var1.getDeltaMovement().multiply(0.6, 1.0, 0.6));
            var1.setSprinting(false);
        }

        this.vcraft$sprintHitOnPlayer = false;
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void vcraft$guardNullPlayer(CallbackInfo var1) {
        if (Minecraft.getInstance().player == null) {
            var1.cancel();
        }
    }
}
