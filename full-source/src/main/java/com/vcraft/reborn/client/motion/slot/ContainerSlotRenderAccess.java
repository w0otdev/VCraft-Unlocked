package com.vcraft.reborn.client.motion.slot;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public interface ContainerSlotRenderAccess {
    ItemStack vcraft$getCurrentSlotVisualStack(ItemStack var1);

    boolean vcraft$renderAnimatedContainerSlotItem(GuiGraphicsExtractor var1, ItemStack var2, int var3, int var4, int var5, boolean var6);

    boolean vcraft$renderAnimatedContainerSlotDecorations(GuiGraphicsExtractor var1, Font var2, ItemStack var3, int var4, int var5, @Nullable String var6);
}
