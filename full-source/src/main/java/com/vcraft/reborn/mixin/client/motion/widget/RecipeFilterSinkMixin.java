package com.vcraft.reborn.mixin.client.motion.widget;

import com.vcraft.reborn.client.motion.widget.WidgetPressAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(RecipeBookComponent.class)
public abstract class RecipeFilterSinkMixin {
    @Shadow
    protected CycleButton<Boolean> filterButton;

    @Inject(method = "initVisuals", at = @At("RETURN"))
    private void vcraft$sinkFilterButton(CallbackInfo var1) {
        if (this.filterButton != null) {
            ((WidgetPressAccess)this.filterButton).vcraft$setSinkWhileHeld(true);
        }
    }
}
