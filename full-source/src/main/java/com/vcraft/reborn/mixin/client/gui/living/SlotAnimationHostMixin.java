package com.vcraft.reborn.mixin.client.gui.living;

import com.vcraft.reborn.client.gui.living.LivingGui;
import com.vcraft.reborn.client.gui.living.SlotAnimationHostAccess;
import com.vcraft.reborn.client.motion.slot.ContainerSlotMotion;
import com.vcraft.reborn.client.motion.slot.ContainerSlotRenderAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(AbstractContainerScreen.class)
public abstract class SlotAnimationHostMixin implements ContainerSlotRenderAccess, SlotAnimationHostAccess {
    @Shadow
    @Final
    protected int imageWidth;
    @Unique
    private final ContainerSlotMotion vcraft$slotAnimations = new ContainerSlotMotion();
    @Unique
    @Nullable
    private Slot vcraft$hostSlot;
    @Unique
    private boolean vcraft$hostItemDrawn;

    @Unique
    private AbstractContainerScreen<?> vcraft$hostSelf() {
        return (AbstractContainerScreen<?>)this;
    }

    @Override
    public ContainerSlotMotion vcraft$slotAnimations() {
        return this.vcraft$slotAnimations;
    }

    @Inject(method = "extractSlot", at = @At("HEAD"))
    private void vcraft$hostSlotStart(GuiGraphicsExtractor var1, Slot var2, int var3, int var4, CallbackInfo var5) {
        this.vcraft$hostSlot = var2;
        this.vcraft$hostItemDrawn = false;
    }

    @Inject(method = "extractSlot", at = @At("RETURN"))
    private void vcraft$hostSlotEnd(GuiGraphicsExtractor var1, Slot var2, int var3, int var4, CallbackInfo var5) {
        if (!this.vcraft$hostItemDrawn && var2 != null && !LivingGui.isAwaitingFlight(this.vcraft$hostSelf(), var2)) {
            this.vcraft$slotAnimations.renderGhostIfPresent(var1, var2, var2.x, var2.y, var2.x + var2.y * this.imageWidth, var2.isFake());
        }

        this.vcraft$hostSlot = null;
        this.vcraft$hostItemDrawn = false;
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void vcraft$hostRemoved(CallbackInfo var1) {
        this.vcraft$slotAnimations.reset();
        this.vcraft$hostSlot = null;
    }

    @Override
    public ItemStack vcraft$getCurrentSlotVisualStack(ItemStack var1) {
        ItemStack var2 = LivingGui.heldContents(this.vcraft$hostSelf(), this.vcraft$hostSlot);
        return var2 != null ? var2 : var1;
    }

    @Override
    public boolean vcraft$renderAnimatedContainerSlotItem(GuiGraphicsExtractor var1, ItemStack var2, int var3, int var4, int var5, boolean var6) {
        this.vcraft$hostItemDrawn = true;
        return LivingGui.isAwaitingFlight(this.vcraft$hostSelf(), this.vcraft$hostSlot)
            ? false
            : this.vcraft$slotAnimations.renderSlotItem(var1, this.vcraft$hostSlot, var2, var3, var4, var5, var6);
    }

    @Override
    public boolean vcraft$renderAnimatedContainerSlotDecorations(
        GuiGraphicsExtractor var1, Font var2, ItemStack var3, int var4, int var5, @Nullable String var6
    ) {
        return false;
    }
}
