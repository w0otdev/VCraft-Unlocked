package com.vcraft.reborn.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.animation.TooltipAnimationState;
import com.vcraft.reborn.client.performance.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class TooltipAnimationsMixin {
    @Shadow
    @Final
    private Minecraft minecraft;
    @Shadow
    private ItemStack lastToolHighlight;
    @Shadow
    private int toolHighlightTimer;
    @Unique
    private static final float VCRAFT$EMPTY_FADE_SECONDS = 0.2F;
    @Unique
    private long vcraft$lastRenderTime = System.nanoTime();
    @Unique
    private ItemStack vcraft$cachedTooltipStack = ItemStack.EMPTY;
    @Unique
    private long vcraft$emptyFadeEndNanos = 0L;
    @Unique
    private boolean vcraft$emptyFadeArmed = false;
    @Unique
    private float vcraft$emptyFadeStartRatio = 1.0F;
    @Unique
    private boolean vcraft$spoofedThisCall = false;
    @Unique
    private ItemStack vcraft$realCurrentStack = ItemStack.EMPTY;
    @Unique
    private int vcraft$realHeldItemTooltipFade = 0;
    @Unique
    private int vcraft$lastSelectedSlot = -1;

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void vcraft$onTickHead(CallbackInfo var1) {
        if (!Config.hotbarTooltipAnimationEnabled()) {
            TooltipAnimationState.reset();
            this.vcraft$cachedTooltipStack = ItemStack.EMPTY;
            this.vcraft$emptyFadeArmed = false;
            this.vcraft$emptyFadeEndNanos = 0L;
        } else if (this.minecraft.player != null) {
            ItemStack var2 = this.minecraft.player.getInventory().getSelectedItem();
            if (!var2.isEmpty()) {
                this.vcraft$cachedTooltipStack = var2.copy();
                this.vcraft$emptyFadeArmed = false;
                this.vcraft$emptyFadeEndNanos = 0L;
            }
        }
    }

    @WrapOperation(
        method = "tick()V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getSelectedItem()Lnet/minecraft/world/item/ItemStack;")
    )
    private ItemStack vcraft$keepTooltipAliveWhenMovingToEmpty(Inventory var1, Operation<ItemStack> var2) {
        ItemStack var4 = (ItemStack)var2.call(var1);
        if (!Config.hotbarTooltipAnimationEnabled()) {
            return var4;
        }

        boolean var3 = !this.vcraft$emptyFadeArmed
            && !this.vcraft$isEmptyFadeActive(System.nanoTime())
            && var4.isEmpty()
            && !this.vcraft$cachedTooltipStack.isEmpty()
            && this.toolHighlightTimer > 0;
        if (var3) {
            this.vcraft$startEmptyFade();
        }

        if (this.vcraft$isEmptyFadeActive(System.nanoTime()) && var4.isEmpty() && !this.vcraft$cachedTooltipStack.isEmpty()) {
            return this.vcraft$cachedTooltipStack;
        }

        if (!var4.isEmpty()) {
            this.vcraft$cachedTooltipStack = var4.copy();
        }

        return var4;
    }

    @Inject(method = "extractSelectedItemName", at = @At("HEAD"))
    private void vcraft$updateTooltipAnimationState(GuiGraphicsExtractor var1, CallbackInfo var2) {
        if (!Config.hotbarTooltipAnimationEnabled()) {
            TooltipAnimationState.reset();
        } else {
            this.vcraft$spoofedThisCall = false;
            long var7 = System.nanoTime();
            float var9 = (float)(var7 - this.vcraft$lastRenderTime) / 1.0E9F;
            var9 = Mth.clamp(var9, 0.0F, 0.05F);
            this.vcraft$lastRenderTime = var7;
            boolean var6 = this.minecraft.player == null || this.minecraft.player.getInventory().getSelectedItem().isEmpty();
            if (var6
                && !this.vcraft$emptyFadeArmed
                && !this.vcraft$isEmptyFadeActive(var7)
                && !this.vcraft$cachedTooltipStack.isEmpty()
                && (this.toolHighlightTimer > 0 || TooltipAnimationState.lastKnownFadeSeconds > 0.0F)) {
                this.vcraft$startEmptyFade();
            }

            boolean var5 = var6 && this.vcraft$isEmptyFadeActive(var7) && !this.vcraft$cachedTooltipStack.isEmpty();
            if (var5) {
                this.vcraft$realCurrentStack = this.lastToolHighlight;
                this.vcraft$realHeldItemTooltipFade = this.toolHighlightTimer;
                this.lastToolHighlight = this.vcraft$cachedTooltipStack;
                this.vcraft$spoofedThisCall = true;
            } else if (var6 && !this.lastToolHighlight.isEmpty()) {
                this.lastToolHighlight = ItemStack.EMPTY;
                this.toolHighlightTimer = 0;
            }

            ItemStack var12 = this.lastToolHighlight;
            boolean var13 = var12.isEmpty();
            boolean var14 = !var13;
            int var4 = this.minecraft.player == null ? -1 : this.minecraft.player.getInventory().getSelectedSlot();
            if (var5) {
                TooltipAnimationState.lastKnownFadeSeconds = this.vcraft$getEmptyFadeRemainingSeconds(var7);
                float var3 = Mth.clamp(TooltipAnimationState.lastKnownFadeSeconds / 0.2F, 0.0F, 1.0F);
                this.toolHighlightTimer = var3 > 0.0F ? Math.max(1, Mth.ceil(var3 * 4.0F)) : 0;
                TooltipAnimationState.lastStack = var12.copy();
                this.vcraft$lastSelectedSlot = var4;
            } else {
                boolean var17 = var4 != this.vcraft$lastSelectedSlot;
                boolean var16 = !var12.isEmpty() && (var17 || !ItemStack.matches(TooltipAnimationState.lastStack, var12));
                if (var17 && !var12.isEmpty()) {
                    this.toolHighlightTimer = Math.max(this.toolHighlightTimer, 40);
                }

                if (!var14 && this.toolHighlightTimer <= 0 && TooltipAnimationState.lastKnownFadeSeconds <= 0.0F) {
                    TooltipAnimationState.tooltipScale = 0.0F;
                    this.vcraft$lastSelectedSlot = var4;
                    return;
                }

                if (!var13 && var16) {
                    TooltipAnimationState.tooltipScale = 1.2F;
                    TooltipAnimationState.lastKnownFadeSeconds = Math.max(TooltipAnimationState.lastKnownFadeSeconds, 2.0F);
                }

                if (!var13) {
                    TooltipAnimationState.lastStack = var12.copy();
                }

                this.vcraft$lastSelectedSlot = var4;
                if (this.toolHighlightTimer > 0) {
                    TooltipAnimationState.lastKnownFadeSeconds = this.toolHighlightTimer / 20.0F;
                } else if (TooltipAnimationState.lastKnownFadeSeconds > 0.0F) {
                    TooltipAnimationState.lastKnownFadeSeconds -= var9;
                    if (TooltipAnimationState.lastKnownFadeSeconds < 0.0F) {
                        TooltipAnimationState.lastKnownFadeSeconds = 0.0F;
                    }
                }
            }

            float var19 = TooltipAnimationState.lastKnownFadeSeconds;
            if (var19 > 0.0F) {
                float var21 = Math.min(var19 / 0.2F, 1.0F);
                TooltipAnimationState.tooltipScale = TooltipAnimationState.tooltipScale + (var21 - TooltipAnimationState.tooltipScale) * (10.0F * var9);
                TooltipAnimationState.tooltipScale = Mth.clamp(TooltipAnimationState.tooltipScale, 0.0F, 1.5F);
            } else {
                TooltipAnimationState.tooltipScale = TooltipAnimationState.tooltipScale + (0.0F - TooltipAnimationState.tooltipScale) * (10.0F * var9);
            }

            if (TooltipAnimationState.lastKnownFadeSeconds <= 0.0F && TooltipAnimationState.tooltipScale <= 0.01F) {
                TooltipAnimationState.tooltipScale = 0.0F;
                if (var6) {
                    this.vcraft$cachedTooltipStack = ItemStack.EMPTY;
                }
            }
        }
    }

    @Unique
    private void vcraft$startEmptyFade() {
        float var1 = this.toolHighlightTimer > 0 ? this.toolHighlightTimer / 20.0F : 0.0F;
        float var2 = Math.max(TooltipAnimationState.lastKnownFadeSeconds, var1);
        this.vcraft$emptyFadeStartRatio = Mth.clamp(var2 / 0.2F, 0.0F, 1.0F);
        if (this.vcraft$emptyFadeStartRatio <= 0.0F && TooltipAnimationState.tooltipScale > 0.01F) {
            this.vcraft$emptyFadeStartRatio = Mth.clamp(TooltipAnimationState.tooltipScale, 0.0F, 1.0F);
        }

        long var3 = (long)(this.vcraft$emptyFadeStartRatio * 0.2F * 1.0E9F);
        this.vcraft$emptyFadeEndNanos = System.nanoTime() + Math.max(1L, var3);
        this.vcraft$emptyFadeArmed = true;
    }

    @Unique
    private boolean vcraft$isEmptyFadeActive(long var1) {
        return this.vcraft$emptyFadeEndNanos > var1;
    }

    @Unique
    private float vcraft$getEmptyFadeRemainingSeconds(long var1) {
        return !this.vcraft$isEmptyFadeActive(var1) ? 0.0F : (float)(this.vcraft$emptyFadeEndNanos - var1) / 1.0E9F;
    }

    @WrapOperation(
        method = "extractSelectedItemName",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V"
        )
    )
    private void vcraft$wrapTooltipDraw(GuiGraphicsExtractor var1, Font var2, Component var3, int var4, int var5, int var6, int var7, Operation<Void> var8) {
        if (!(TooltipAnimationState.tooltipScale <= 0.01F) && !(TooltipAnimationState.lastKnownFadeSeconds <= 0.0F)) {
            TooltipAnimationState.lastTooltipText = var3;
            TooltipAnimationState.lastTextWidth = var6;
            float var9 = Math.min(TooltipAnimationState.lastKnownFadeSeconds / 0.2F, 1.0F);
            int var10 = (int)(var9 * 255.0F);
            if (!(var9 < 0.1F)) {
                boolean var11 = TooltipAnimationState.pushScaleTransform(var1, var4 + var6 / 2.0F, var5 + 4.0F);

                try {
                    var8.call(var1, var2, var3, var4, var5, var6, ARGB.color(var10, var7));
                } finally {
                    if (var11) {
                        TooltipAnimationState.popScaleTransform(var1);
                    }
                }
            }
        } else {
            var8.call(var1, var2, var3, var4, var5, var6, var7);
        }
    }

    @Inject(method = "extractSelectedItemName", at = @At("RETURN"))
    private void vcraft$restoreSpoofedTooltipState(GuiGraphicsExtractor var1, CallbackInfo var2) {
        if (this.vcraft$spoofedThisCall) {
            this.lastToolHighlight = this.vcraft$realCurrentStack;
            this.toolHighlightTimer = this.vcraft$realHeldItemTooltipFade;
            this.vcraft$spoofedThisCall = false;
        }
    }
}
