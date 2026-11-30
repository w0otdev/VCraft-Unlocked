package com.vcraft.reborn.client.motion.popup;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public final class ScreenMotion {
    @Nullable
    PopupScale popup;
    long springStartMs = -1L;
    @Nullable
    RecipeBookSlide recipeSlide;
    boolean backgroundPass;
    boolean backgroundPushed;
    boolean previewOpened;
    boolean foregroundPushed;
    boolean contentsPushed;
    boolean merchantPushed;
    boolean bookDrawnUnder;
}
