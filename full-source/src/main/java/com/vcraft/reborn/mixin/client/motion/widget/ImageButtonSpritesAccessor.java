package com.vcraft.reborn.mixin.client.motion.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin(ImageButton.class)
public interface ImageButtonSpritesAccessor {
    @Accessor("sprites")
    WidgetSprites vcraft$sprites();
}
