package com.vcraft.reborn.client.motion.popup;

import com.vcraft.reborn.client.motion.Ease;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.mixin.client.AbstractContainerScreenAccessor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;

@Environment(EnvType.CLIENT)
final class RecipeBookSlide {
    private static final long DURATION_MS = 400L;
    private static final int WIDE_BOOK_OFFSET = 86;
    private static final int TUCK_PX = 32;
    private RecipeBookSlide.Phase phase = RecipeBookSlide.Phase.NONE;
    private long startMs;
    private float panelFrom;
    private float bookFrom;
    private float bookTo;
    private boolean lastVisible;

    void sync(AbstractRecipeBookScreen<?> var1) {
        this.finishPhase(var1);
        this.lastVisible = ((RecipeBookScreenAccess)var1).vcraft$recipeBook().isVisible();
    }

    void poll(AbstractRecipeBookScreen<?> var1, long var2) {
        RecipeBookScreenAccess var4 = (RecipeBookScreenAccess)var1;
        boolean var5 = var4.vcraft$recipeBook().isVisible();
        if (var5 != this.lastVisible) {
            this.lastVisible = var5;
            if (Config.recipeBookAnimationEnabled() && !var4.vcraft$recipeBookNarrow()) {
                this.start(var1, var5, var2);
            } else {
                this.finishPhase(var1);
            }
        }

        if (this.phase != RecipeBookSlide.Phase.NONE && var2 - this.startMs >= 400L) {
            this.finishPhase(var1);
        }
    }

    private void start(AbstractRecipeBookScreen<?> var1, boolean var2, long var3) {
        AbstractContainerScreenAccessor var5 = (AbstractContainerScreenAccessor)var1;
        int var6 = var1.width;
        int var7 = var5.vcraft$getImageWidth();
        int var8 = (var6 - var7) / 2;
        int var9 = 177 + (var6 - var7 - 200) / 2;
        int var10 = (var6 - 147) / 2 - 86;
        this.startMs = var3;
        if (var2) {
            this.phase = RecipeBookSlide.Phase.OPENING;
            this.panelFrom = var8 - var5.vcraft$getLeftPos();
            this.bookFrom = var8 - var10;
            this.bookTo = 0.0F;
        } else {
            this.phase = RecipeBookSlide.Phase.CLOSING;
            this.panelFrom = var9 - var5.vcraft$getLeftPos();
            this.bookFrom = 0.0F;
            this.bookTo = var8 - var10 + 32;
        }
    }

    private void finishPhase(AbstractRecipeBookScreen<?> var1) {
        RecipeBookComponent var2;
        if (this.phase == RecipeBookSlide.Phase.CLOSING && !(var2 = ((RecipeBookScreenAccess)var1).vcraft$recipeBook()).isVisible()) {
            ((RecipeBookComponentAccess)var2).vcraft$hidePageOverlay();
        }

        this.phase = RecipeBookSlide.Phase.NONE;
    }

    boolean moving() {
        return this.phase != RecipeBookSlide.Phase.NONE;
    }

    boolean closing() {
        return this.phase == RecipeBookSlide.Phase.CLOSING;
    }

    float panelOffset(AbstractRecipeBookScreen<?> var1, long var2) {
        if (this.phase == RecipeBookSlide.Phase.NONE) {
            return 0.0F;
        }

        float var4 = this.panelFrom * (1.0F - this.eased(var2));
        return var1 instanceof InventoryScreen ? Math.round(var4) : var4;
    }

    float bookOffset(long var1) {
        return this.phase == RecipeBookSlide.Phase.NONE ? 0.0F : this.bookFrom + (this.bookTo - this.bookFrom) * this.eased(var1);
    }

    private float eased(long var1) {
        return Ease.outExpo((float)(var1 - this.startMs) / 400.0F);
    }

    private enum Phase {
        NONE,
        OPENING,
        CLOSING;
    }
}
