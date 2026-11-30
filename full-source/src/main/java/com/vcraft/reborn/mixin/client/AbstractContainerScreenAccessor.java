package com.vcraft.reborn.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Accessor("leftPos")
    int vcraft$getLeftPos();

    @Accessor("topPos")
    int vcraft$getTopPos();

    @Accessor("imageWidth")
    int vcraft$getImageWidth();

    @Accessor("imageHeight")
    int vcraft$getImageHeight();
}
