package com.vcraft.reborn.mixin.client.motion.popup;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vcraft.reborn.client.motion.popup.RecipeBookScreenAccess;
import com.vcraft.reborn.client.motion.popup.ScreenPopups;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(AbstractRecipeBookScreen.class)
public abstract class RecipeBookScreenPopupMixin implements RecipeBookScreenAccess {
    @Shadow
    @Final
    private RecipeBookComponent<?> recipeBookComponent;
    @Shadow
    private boolean widthTooNarrow;

    @Override
    public RecipeBookComponent<?> vcraft$recipeBook() {
        return this.recipeBookComponent;
    }

    @Override
    public boolean vcraft$recipeBookNarrow() {
        return this.widthTooNarrow;
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void vcraft$popupRecipeInit(CallbackInfo var1) {
        ScreenPopups.recipeBookInit((AbstractRecipeBookScreen<?>)this);
    }

    @WrapOperation(
        method = "extractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"
        )
    )
    private void vcraft$popupRecipeBook(RecipeBookComponent<?> var1, GuiGraphicsExtractor var2, int var3, int var4, float var5, Operation<Void> var6) {
        ScreenPopups.recipeBookForeground((AbstractRecipeBookScreen<?>)this, var2, () -> var6.call(var1, var2, var3, var4, var5));
    }

    @WrapOperation(
        method = "extractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractRecipeBookScreen;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"
        )
    )
    private void vcraft$popupNarrowBackground(AbstractRecipeBookScreen<?> var1, GuiGraphicsExtractor var2, int var3, int var4, float var5, Operation<Void> var6) {
        ScreenPopups.beginBackground(var1);

        try {
            var6.call(var1, var2, var3, var4, var5);
        } finally {
            ScreenPopups.endBackground(var1, var2);
        }
    }
}
