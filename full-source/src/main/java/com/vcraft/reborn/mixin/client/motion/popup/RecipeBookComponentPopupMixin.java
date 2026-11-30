package com.vcraft.reborn.mixin.client.motion.popup;

import com.vcraft.reborn.client.motion.popup.RecipeBookComponentAccess;
import com.vcraft.reborn.client.performance.Config;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Environment(EnvType.CLIENT)
@Mixin(RecipeBookComponent.class)
public abstract class RecipeBookComponentPopupMixin implements RecipeBookComponentAccess {
    @Unique
    private static final int WIDE_X_OFFSET = 86;
    @Shadow
    private boolean visible;
    @Shadow
    private int xOffset;
    @Shadow
    @Final
    private RecipeBookPage recipeBookPage;

    @Override
    public void vcraft$forceVisible(boolean var1) {
        this.visible = var1;
    }

    @Override
    public void vcraft$hidePageOverlay() {
        this.recipeBookPage.setInvisible();
    }

    @Redirect(method = "setVisible", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookPage;setInvisible()V"))
    private void vcraft$keepPageWhileClosing(RecipeBookPage var1) {
        if (this.xOffset != 86 || !Config.recipeBookAnimationEnabled()) {
            var1.setInvisible();
        }
    }
}
