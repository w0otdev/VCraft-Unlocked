package com.vcraft.reborn.client.motion.widget;

import com.vcraft.reborn.client.motion.GuiScope;
import com.vcraft.reborn.mixin.client.motion.widget.ImageButtonSpritesAccessor;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.LockIconButton;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Button.Plain;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.client.gui.screens.recipebook.RecipeBookTabButton;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;

@Environment(EnvType.CLIENT)
public final class WidgetPress {
    private static final String RECIPE_OVERLAY_PREFIX = "net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent$Overlay";
    private static final Set<String> SINKING_SPRITES = Set.of("recipe_book/button", "recipe_book/page_forward", "recipe_book/page_backward");

    private WidgetPress() {
    }

    public static boolean clicksOnRelease(AbstractWidget var0) {
        return (var0 instanceof Plain || var0 instanceof CycleButton) && !sinksWhileHeld(var0) && GuiScope.inVanillaContainerScreen();
    }

    public static boolean sinksWhileHeld(AbstractWidget var0) {
        if (!GuiScope.inVanillaContainerScreen()) {
            return false;
        } else if (((WidgetPressAccess)var0).vcraft$sinkWhileHeld()) {
            return true;
        } else if (!(var0 instanceof RecipeButton)
            && !(var0 instanceof RecipeBookTabButton)
            && !(var0 instanceof PageButton)
            && !(var0 instanceof Checkbox)
            && !(var0 instanceof LockIconButton)
            && !(var0 instanceof SpriteIconButton)) {
            ImageButton var1;
            return var0 instanceof ImageButton
                    && SINKING_SPRITES.contains(((ImageButtonSpritesAccessor)(var1 = (ImageButton)var0)).vcraft$sprites().enabled().getPath())
                ? true
                : var0.getClass().getName().startsWith("net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent$Overlay");
        } else {
            return true;
        }
    }
}
