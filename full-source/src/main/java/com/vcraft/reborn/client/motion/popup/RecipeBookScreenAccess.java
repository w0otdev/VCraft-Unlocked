package com.vcraft.reborn.client.motion.popup;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;

@Environment(EnvType.CLIENT)
public interface RecipeBookScreenAccess {
    RecipeBookComponent<?> vcraft$recipeBook();

    boolean vcraft$recipeBookNarrow();
}
