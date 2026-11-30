package com.vcraft.reborn.mixin.client.gui.scroll;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.gui.scroll.CreativeGlide;
import com.vcraft.reborn.client.gui.scroll.CreativeGridAccess;
import com.vcraft.reborn.client.gui.scroll.PixelGrid;
import com.vcraft.reborn.client.motion.slot.PotionOverlayIcons;
import com.vcraft.reborn.client.particles.item.EnchantedOutline;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.ItemPickerMenu;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(AbstractContainerScreen.class)
public abstract class CreativeSlotShiftMixin {
    @Shadow
    @Final
    private static Identifier SLOT_HIGHLIGHT_BACK_SPRITE;
    @Shadow
    protected Slot hoveredSlot;
    @Shadow
    protected int leftPos;
    @Shadow
    protected int topPos;
    @Shadow
    @Final
    protected AbstractContainerMenu menu;

    @Unique
    private CreativeGlide.State vcraft$movingGrid(Slot var1) {
        CreativeSlotShiftMixin var4 = this;
        CreativeGlide.State var2;
        CreativeGridAccess var3;
        return var4 instanceof CreativeGridAccess
                && (var3 = (CreativeGridAccess)var4).vcraft$isGridSlot(var1)
                && (var2 = var3.vcraft$creativeGlide()).active()
                && var2.dy() != 0.0F
            ? var2
            : null;
    }

    @WrapOperation(
        method = "extractSlots",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/inventory/Slot;II)V"
        )
    )
    private void vcraft$shiftGridSlot(AbstractContainerScreen<?> var1, GuiGraphicsExtractor var2, Slot var3, int var4, int var5, Operation<Void> var6) {
        CreativeGlide.State var7 = this.vcraft$movingGrid(var3);
        if (var7 == null) {
            var6.call(var1, var2, var3, var4, var5);
        } else {
            this.vcraft$enterGrid(var2, var7.dy());

            try {
                var6.call(var1, var2, var3, var4, var5);
            } finally {
                this.vcraft$leaveGrid(var2);
            }
        }
    }

    @Inject(method = "extractSlotHighlightBack", at = @At("HEAD"), cancellable = true)
    private void vcraft$shiftGridHighlight(GuiGraphicsExtractor var1, CallbackInfo var2) {
        Slot var4 = this.hoveredSlot;
        CreativeGlide.State var3 = var4 != null && var4.isHighlightable() ? this.vcraft$movingGrid(var4) : null;
        if (var3 != null) {
            this.vcraft$enterGrid(var1, var3.dy());
            var1.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_HIGHLIGHT_BACK_SPRITE, var4.x - 4, var4.y - 4, 24, 24);
            this.vcraft$leaveGrid(var1);
            var2.cancel();
        }
    }

    @Inject(method = "extractSlotHighlightFront", at = @At("HEAD"), cancellable = true)
    private void vcraft$skipGridFrontHighlight(GuiGraphicsExtractor var1, CallbackInfo var2) {
        if (this.hoveredSlot != null && this.vcraft$movingGrid(this.hoveredSlot) != null) {
            var2.cancel();
        }
    }

    @Inject(method = "isHovering(Lnet/minecraft/world/inventory/Slot;DD)Z", at = @At("HEAD"), cancellable = true)
    private void vcraft$hoverThroughGrid(Slot var1, double var2, double var4, CallbackInfoReturnable<Boolean> var6) {
        CreativeSlotShiftMixin var9 = this;
        CreativeGridAccess var8;
        if (var9 instanceof CreativeGridAccess && (var8 = (CreativeGridAccess)var9).vcraft$isGridSlot(var1)) {
            CreativeGlide.State var10 = var8.vcraft$creativeGlide();
            if (var10.active()) {
                double var11 = var2 - this.leftPos;
                double var13 = var4 - this.topPos;
                boolean var7 = var11 >= 9.0 && var11 < 171.0 && var13 >= 18.0 && var13 < 108.0;
                if (!var7) {
                    var6.setReturnValue(false);
                } else {
                    double var16 = var1.y + var10.dy();
                    var6.setReturnValue(var11 >= var1.x - 1 && var11 < var1.x + 17 && var13 >= var16 - 1.0 && var13 < var16 + 17.0);
                }
            }
        }
    }

    @Inject(method = "extractSlots", at = @At("RETURN"))
    private void vcraft$drawPeekingRow(GuiGraphicsExtractor var1, int var2, int var3, CallbackInfo var4) {
        if (this instanceof CreativeGridAccess var5) {
            if (this.menu instanceof ItemPickerMenu var6) {
                CreativeGlide.State var7 = var5.vcraft$creativeGlide();
                int var8 = var7.extraRow();
                if (var7.active() && var8 >= 0) {
                    Minecraft var9 = Minecraft.getInstance();
                    float var10 = CreativeGlide.rowY(var7, var8);
                    var1.enableScissor(9, 18, 171, 108);
                    Matrix3x2fStack var11 = var1.pose();
                    var11.pushMatrix();
                    var11.translate(0.0F, PixelGrid.snap(var10));

                    try {
                        for (int var12 = 0; var12 < 9; var12++) {
                            int var13 = var8 * 9 + var12;
                            if (var13 >= var6.items.size()) {
                                break;
                            }

                            ItemStack var14 = var6.items.get(var13);
                            if (!var14.isEmpty()) {
                                int var15 = 9 + var12 * 18;
                                EnchantedOutline.renderItemOutline(var1, var14, var15, 0);
                                var1.item(var14, var15, 0);
                                PotionOverlayIcons.draw(var1, var14, var15, 0);
                                var1.itemDecorations(var9.font, var14, var15, 0);
                            }
                        }
                    } finally {
                        var11.popMatrix();
                        var1.disableScissor();
                    }
                }
            }
        }
    }

    @Unique
    private void vcraft$enterGrid(GuiGraphicsExtractor var1, float var2) {
        var1.enableScissor(9, 18, 171, 108);
        var1.pose().pushMatrix();
        var1.pose().translate(0.0F, PixelGrid.snap(var2));
    }

    @Unique
    private void vcraft$leaveGrid(GuiGraphicsExtractor var1) {
        var1.pose().popMatrix();
        var1.disableScissor();
    }
}
