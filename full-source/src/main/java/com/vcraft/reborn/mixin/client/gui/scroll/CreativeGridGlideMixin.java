package com.vcraft.reborn.mixin.client.gui.scroll;

import com.vcraft.reborn.client.gui.scroll.CreativeGlide;
import com.vcraft.reborn.client.gui.scroll.CreativeGridAccess;
import com.vcraft.reborn.client.gui.scroll.PixelGrid;
import com.vcraft.reborn.client.gui.scroll.ScrollSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.ItemPickerMenu;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.Type;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeGridGlideMixin extends AbstractContainerScreen<ItemPickerMenu> implements CreativeGridAccess {
    @Shadow
    private float scrollOffs;
    @Shadow
    private static CreativeModeTab selectedTab;
    @Shadow
    @Final
    private static SimpleContainer CONTAINER;
    @Unique
    private final CreativeGlide.State vcraft$grid = new CreativeGlide.State();

    @Shadow
    private boolean canScroll() {
        throw new AssertionError();
    }

    private CreativeGridGlideMixin(ItemPickerMenu var1, Inventory var2, Component var3) {
        super(var1, var2, var3);
    }

    @Override
    public CreativeGlide.State vcraft$creativeGlide() {
        return this.vcraft$grid;
    }

    @Override
    public boolean vcraft$isGridSlot(Slot var1) {
        return var1 != null && var1.container == CONTAINER && selectedTab != null && selectedTab.getType() != Type.INVENTORY;
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"), require = 0)
    private void vcraft$advanceGrid(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        boolean var6 = selectedTab != null && selectedTab.canScroll();
        this.scrollOffs = CreativeGlide.frame(this.vcraft$grid, this.menu, var6, this.scrollOffs, this.topPos, var3);
    }

    @Inject(
        method = "mouseScrolled",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen;canScroll()Z"),
        cancellable = true,
        require = 0
    )
    private void vcraft$wheelGrid(double var1, double var3, double var5, double var7, CallbackInfoReturnable<Boolean> var9) {
        if (this.canScroll() && CreativeGlide.wheel(this.vcraft$grid, var7)) {
            var9.setReturnValue(true);
        }
    }

    @Inject(method = "selectTab", at = @At("HEAD"), require = 0)
    private void vcraft$tabResetsGrid(CreativeModeTab var1, CallbackInfo var2) {
        CreativeGlide.reset(this.vcraft$grid);
    }

    @Inject(
        method = "extractBackground",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V",
            shift = Shift.AFTER
        ),
        require = 0
    )
    private void vcraft$scrollSlotStrip(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
        if (this.vcraft$grid.active() && selectedTab != null) {
            float var6 = this.vcraft$grid.view();
            Identifier var7 = selectedTab.getBackgroundTexture();
            int var8 = this.leftPos + 9;
            int var9 = this.topPos + 18;
            if (ScrollSettings.creativePackCompat) {
                float var13 = var6 % 18.0F;
                if (var13 != 0.0F) {
                    var1.enableScissor(var8, var9, var8 + 162, var9 + 90);
                    this.vcraft$fullCopy(var1, var7, -var13);
                    var1.enableScissor(var8, var9 + 90 - (int)Math.ceil(var13), var8 + 162, var9 + 90);
                    this.vcraft$fullCopy(var1, var7, 18.0F - var13);
                    var1.disableScissor();
                    var1.disableScissor();
                }
            } else {
                float var10 = var6 % 90.0F;
                if (var10 != 0.0F) {
                    int var11 = (int)Math.floor(var10);
                    float var12 = PixelGrid.snap(var10 - var11);
                    var1.enableScissor(var8, var9, var8 + 162, var9 + 90);
                    var1.pose().pushMatrix();
                    var1.pose().translate(0.0F, -var12);
                    var1.blit(RenderPipelines.GUI_TEXTURED, var7, var8, var9, 9.0F, 18 + var11, 162, 90 - var11, 256, 256);
                    var1.blit(RenderPipelines.GUI_TEXTURED, var7, var8, var9 + 90 - var11, 9.0F, 18.0F, 162, var11 + 1, 256, 256);
                    var1.pose().popMatrix();
                    var1.disableScissor();
                }
            }
        }
    }

    @Unique
    private void vcraft$fullCopy(GuiGraphicsExtractor var1, Identifier var2, float var3) {
        var1.pose().pushMatrix();
        var1.pose().translate(0.0F, PixelGrid.snap(var3));
        var1.blit(RenderPipelines.GUI_TEXTURED, var2, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        var1.pose().popMatrix();
    }
}
