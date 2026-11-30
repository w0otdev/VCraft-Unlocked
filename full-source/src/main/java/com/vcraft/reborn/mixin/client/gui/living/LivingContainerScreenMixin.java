package com.vcraft.reborn.mixin.client.gui.living;

import com.vcraft.reborn.client.gui.living.LivingGui;
import com.vcraft.reborn.client.gui.living.LivingScreenAccess;
import com.vcraft.reborn.client.gui.living.LivingScreenState;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
public abstract class LivingContainerScreenMixin implements LivingScreenAccess {
    @Shadow
    @Nullable
    protected Slot hoveredSlot;
    @Shadow
    protected int leftPos;
    @Shadow
    protected int topPos;
    @Shadow
    @Final
    protected int imageWidth;
    @Shadow
    @Final
    protected int imageHeight;
    @Shadow
    protected boolean isQuickCrafting;
    @Shadow
    @Final
    protected Set<Slot> quickCraftSlots;
    @Unique
    @Nullable
    private LivingScreenState vcraft$living;

    @Override
    public LivingScreenState vcraft$livingState() {
        LivingScreenState var1 = this.vcraft$living;
        if (var1 == null) {
            this.vcraft$living = var1 = new LivingScreenState();
        }

        return var1;
    }

    @Override
    public void vcraft$livingDiscard() {
        this.vcraft$living = null;
    }

    @Nullable
    @Override
    public Slot vcraft$livingHoveredSlot() {
        return this.hoveredSlot;
    }

    @Override
    public int vcraft$livingLeft() {
        return this.leftPos;
    }

    @Override
    public int vcraft$livingTop() {
        return this.topPos;
    }

    @Override
    public int vcraft$livingWidth() {
        return this.imageWidth;
    }

    @Override
    public int vcraft$livingHeight() {
        return this.imageHeight;
    }

    @Override
    public boolean vcraft$livingSpreading() {
        return this.isQuickCrafting && this.quickCraftSlots.size() > 1;
    }

    @Unique
    private AbstractContainerScreen<?> vcraft$self() {
        return (AbstractContainerScreen<?>)this;
    }

    @Inject(method = "extractContents", at = @At("HEAD"))
    private void vcraft$livingContentsStart(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        LivingGui.pushContentsTransform(this.vcraft$self(), var1);
    }

    @Inject(method = "extractContents", at = @At("RETURN"))
    private void vcraft$livingContentsEnd(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        LivingGui.popContentsTransform(this.vcraft$self(), var1);
    }

    @Inject(method = "extractSlot", at = @At("HEAD"))
    private void vcraft$livingSlotStart(GuiGraphicsExtractor var1, Slot var2, int var3, int var4, CallbackInfo var5) {
        LivingGui.slotStarted(this.vcraft$self(), var2);
    }

    @Inject(method = "extractSlot", at = @At("RETURN"))
    private void vcraft$livingSlotEnd(GuiGraphicsExtractor var1, Slot var2, int var3, int var4, CallbackInfo var5) {
        LivingGui.slotFinished(this.vcraft$self());
    }

    @Inject(method = "extractFloatingItem", at = @At("HEAD"), cancellable = true)
    private void vcraft$livingCarried(GuiGraphicsExtractor var1, ItemStack var2, int var3, int var4, @Nullable String var5, CallbackInfo var6) {
        if (LivingGui.drawCarried(this.vcraft$self(), var1, var2, var5)) {
            var6.cancel();
        }
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void vcraft$livingRemoved(CallbackInfo var1) {
        LivingGui.discard(this.vcraft$self());
    }
}
