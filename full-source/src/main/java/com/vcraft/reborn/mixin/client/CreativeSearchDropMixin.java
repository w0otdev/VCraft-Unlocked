package com.vcraft.reborn.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.ItemPickerMenu;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.Type;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeSearchDropMixin extends AbstractContainerScreen<ItemPickerMenu> {
    @Shadow
    private static CreativeModeTab selectedTab;
    @Shadow
    private EditBox searchBox;
    @Shadow
    private boolean ignoreTextInput;

    private CreativeSearchDropMixin(ItemPickerMenu var1, Inventory var2, Component var3) {
        super(var1, var2, var3);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void vcraft$dropOnSearchTab(KeyEvent var1, CallbackInfoReturnable<Boolean> var2) {
        if (selectedTab != null && selectedTab.getType() == Type.SEARCH) {
            if (this.searchBox != null && !this.searchBox.isFocused() && this.searchBox.getValue().isEmpty()) {
                Slot var3 = this.hoveredSlot;
                if (var3 != null && var3.hasItem() && this.minecraft != null && this.minecraft.options.keyDrop.matches(var1)) {
                    this.slotClicked(var3, var3.index, var1.hasControlDown() ? 1 : 0, ContainerInput.THROW);
                    this.ignoreTextInput = true;
                    var2.setReturnValue(true);
                }
            }
        }
    }
}
