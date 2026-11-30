package com.vcraft.reborn.client.motion.popup;

import com.vcraft.reborn.client.motion.Ease;
import com.vcraft.reborn.client.motion.MotionClock;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.mixin.client.AbstractContainerScreenAccessor;
import java.lang.ref.WeakReference;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractCommandBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.BookSignScreen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.client.gui.screens.inventory.JigsawBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.StructureBlockEditScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class ScreenPopups {
    private static final float BOOK_CENTER_Y = 98.0F;
    private static final float SIGN_CENTER_MAX_Y = 96.0F;
    private static final float EDITOR_CENTER_MAX_Y = 110.0F;
    private static WeakReference<Screen> previous = new WeakReference<>(null);

    private ScreenPopups() {
    }

    static ScreenMotion motion(Screen var0) {
        return ((ScreenMotionHost)var0).vcraft$motion();
    }

    public static void screenChanging(@Nullable Screen var0) {
        previous = new WeakReference<>(var0);
    }

    public static void firstInit(Screen var0) {
        if (Config.containerOpenAnimationEnabled()) {
            ScreenMotion var1 = motion(var0);
            long var2 = MotionClock.now();
            if (var0 instanceof AbstractContainerScreen var4) {
                if (!continuesFrom(var4)) {
                    var1.popup = new PopupScale(var2);
                }

                if (var0 instanceof EnchantmentScreen) {
                    var1.springStartMs = var2;
                }
            } else if (isEditor(var0)) {
                var1.popup = new PopupScale(var2);
                if (var0 instanceof AbstractSignEditScreen) {
                    var1.springStartMs = var2;
                }
            }
        }
    }

    private static boolean continuesFrom(AbstractContainerScreen<?> var0) {
        Screen var1 = previous.get();
        if (!(var1 instanceof AbstractContainerScreen var2)) {
            return false;
        } else {
            return var1 == var0 ? false : var1.getClass() == var0.getClass() || var2.getMenu().getClass() == var0.getMenu().getClass();
        }
    }

    private static boolean isEditor(Screen var0) {
        return var0 instanceof AbstractSignEditScreen
            || var0 instanceof AbstractCommandBlockEditScreen
            || isBook(var0)
            || var0 instanceof JigsawBlockEditScreen
            || var0 instanceof StructureBlockEditScreen;
    }

    private static boolean isBook(Screen var0) {
        return var0 instanceof BookEditScreen || var0 instanceof BookSignScreen || var0 instanceof BookViewScreen;
    }

    public static void recipeBookInit(AbstractRecipeBookScreen<?> var0) {
        ScreenMotion var1 = motion(var0);
        if (var1.recipeSlide == null) {
            var1.recipeSlide = new RecipeBookSlide();
        }

        var1.recipeSlide.sync(var0);
    }

    private static float popupScale(ScreenMotion var0, long var1) {
        PopupScale var3 = var0.popup;
        if (var3 == null) {
            return 1.0F;
        } else if (!var3.animating(var1)) {
            var0.popup = null;
            return 1.0F;
        } else {
            return var3.scale(var1);
        }
    }

    private static float panelOffset(Screen var0, ScreenMotion var1, long var2) {
        if (var1.recipeSlide != null && var0 instanceof AbstractRecipeBookScreen var4) {
            var1.recipeSlide.poll(var4, var2);
            return var1.recipeSlide.panelOffset(var4, var2);
        } else {
            return 0.0F;
        }
    }

    private static float centerX(Screen var0) {
        if (var0 instanceof AbstractContainerScreen) {
            AbstractContainerScreenAccessor var1 = (AbstractContainerScreenAccessor)var0;
            return var1.vcraft$getLeftPos() + var1.vcraft$getImageWidth() / 2.0F;
        } else {
            return var0.width / 2.0F;
        }
    }

    private static float centerY(Screen var0) {
        if (var0 instanceof AbstractContainerScreen) {
            AbstractContainerScreenAccessor var2 = (AbstractContainerScreenAccessor)var0;
            return var2.vcraft$getTopPos() + var2.vcraft$getImageHeight() / 2.0F;
        }

        if (isBook(var0)) {
            return 98.0F;
        }

        float var1 = var0 instanceof AbstractSignEditScreen ? 96.0F : 110.0F;
        return Math.min(var0.height / 2.0F, var1);
    }

    private static void push(GuiGraphicsExtractor var0, float var1, float var2, float var3, float var4) {
        Matrix3x2fStack var5 = var0.pose();
        var5.pushMatrix();
        var5.translate(var1 + var4, var2);
        var5.scale(var3, var3);
        var5.translate(-var1, -var2);
    }

    public static void beginBackground(Screen var0) {
        ScreenMotion var1 = motion(var0);
        var1.backgroundPass = true;
        var1.backgroundPushed = false;
        var1.previewOpened = false;
        if (var0 instanceof AbstractContainerScreen) {
            long var2 = MotionClock.now();
            float var4 = popupScale(var1, var2);
            float var5 = panelOffset(var0, var1, var2);
            if (var4 != 1.0F || var5 != 0.0F) {
                PreviewTransform.open(centerX(var0), centerY(var0), var4, var5);
                var1.previewOpened = true;
            }
        }
    }

    public static void backdropDrawn(Screen var0, GuiGraphicsExtractor var1, int var2, int var3, float var4) {
        ScreenMotion var5 = motion(var0);
        if (var5.backgroundPass && !var5.backgroundPushed) {
            long var6 = MotionClock.now();
            if (var0 instanceof AbstractRecipeBookScreen var8) {
                var5.bookDrawnUnder = drawBookUnder(var8, var5, var1, var2, var3, var4, var6);
            }

            float var11 = popupScale(var5, var6);
            float var9 = var0 instanceof AbstractContainerScreen ? panelOffset(var0, var5, var6) : 0.0F;
            if (var11 != 1.0F || var9 != 0.0F) {
                push(var1, centerX(var0), centerY(var0), var11, var9);
                var5.backgroundPushed = true;
            }
        }
    }

    public static void endBackground(Screen var0, GuiGraphicsExtractor var1) {
        ScreenMotion var2 = motion(var0);
        if (var2.backgroundPushed) {
            var1.pose().popMatrix();
        }

        if (var2.previewOpened) {
            PreviewTransform.close();
        }

        var2.backgroundPass = false;
        var2.backgroundPushed = false;
        var2.previewOpened = false;
    }

    private static boolean drawBookUnder(
        AbstractRecipeBookScreen<?> var0, ScreenMotion var1, GuiGraphicsExtractor var2, int var3, int var4, float var5, long var6
    ) {
        RecipeBookScreenAccess var8 = (RecipeBookScreenAccess)var0;
        RecipeBookSlide var9 = var1.recipeSlide;
        if (var9 != null && !var8.vcraft$recipeBookNarrow()) {
            var9.poll(var0, var6);
            float var10 = popupScale(var1, var6);
            if (!var9.moving() && var10 == 1.0F) {
                return false;
            }

            RecipeBookComponent var11 = var8.vcraft$recipeBook();
            boolean var12 = false;
            if (!var11.isVisible()) {
                if (!var9.closing()) {
                    return false;
                }

                ((RecipeBookComponentAccess)var11).vcraft$forceVisible(true);
                var12 = true;
            }

            try {
                float var13 = centerX(var0);
                float var14 = centerY(var0);
                int var15 = ((AbstractContainerScreenAccessor)var0).vcraft$getLeftPos();
                int var16 = Math.round(var13 + (var15 - var13) * var10 + var9.panelOffset(var0, var6)) - 1;
                if (var16 > 0) {
                    float var17 = var9.bookOffset(var6);
                    var2.enableScissor(0, 0, var16, var0.height);
                    push(var2, var13, var14, var10, var17);

                    try {
                        var11.extractRenderState(var2, Math.round(var3 - var17), var4, var5);
                    } finally {
                        var2.pose().popMatrix();
                        var2.disableScissor();
                    }
                }
            } finally {
                if (var12) {
                    ((RecipeBookComponentAccess)var11).vcraft$forceVisible(false);
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public static void beginForeground(Screen var0, GuiGraphicsExtractor var1) {
        ScreenMotion var2 = motion(var0);
        var2.foregroundPushed = false;
        if (!(var0 instanceof AbstractContainerScreen)) {
            float var3 = popupScale(var2, MotionClock.now());
            if (var3 != 1.0F) {
                push(var1, centerX(var0), centerY(var0), var3, 0.0F);
                var2.foregroundPushed = true;
            }
        }
    }

    public static void endForeground(Screen var0, GuiGraphicsExtractor var1) {
        ScreenMotion var2 = motion(var0);
        if (var2.foregroundPushed) {
            var2.foregroundPushed = false;
            var1.pose().popMatrix();
        }
    }

    public static void beginContents(AbstractContainerScreen<?> var0, GuiGraphicsExtractor var1) {
        ScreenMotion var2 = motion(var0);
        long var3 = MotionClock.now();
        float var5 = popupScale(var2, var3);
        float var6 = panelOffset(var0, var2, var3);
        var2.contentsPushed = var5 != 1.0F || var6 != 0.0F;
        boolean var7 = var2.contentsPushed;
        if (var2.contentsPushed) {
            push(var1, centerX(var0), centerY(var0), var5, var6);
        }
    }

    public static void endContents(AbstractContainerScreen<?> var0, GuiGraphicsExtractor var1) {
        ScreenMotion var2 = motion(var0);
        if (var2.contentsPushed) {
            var2.contentsPushed = false;
            var1.pose().popMatrix();
        }
    }

    public static int widgetMouseX(AbstractContainerScreen<?> var0, int var1) {
        float var2 = panelOffset(var0, motion(var0), MotionClock.now());
        return var2 == 0.0F ? var1 : Math.round(var1 - var2);
    }

    public static void drawEffects(AbstractContainerScreen<?> var0, GuiGraphicsExtractor var1, int var2, int var3, ScreenPopups.MouseDraw var4) {
        ScreenMotion var5 = motion(var0);
        long var6 = MotionClock.now();
        float var8 = popupScale(var5, var6);
        float var9 = panelOffset(var0, var5, var6);
        if (var8 == 1.0F && var9 == 0.0F) {
            var4.draw(var2, var3);
        } else {
            float var10 = centerX(var0);
            float var11 = centerY(var0);
            push(var1, var10, var11, var8, var9);

            try {
                var4.draw(Math.round(var10 + (var2 - var9 - var10) / var8), Math.round(var11 + (var3 - var11) / var8));
            } finally {
                var1.pose().popMatrix();
            }
        }
    }

    public static void merchantListStart(AbstractContainerScreen<?> var0, GuiGraphicsExtractor var1) {
        ScreenMotion var2 = motion(var0);
        float var3 = popupScale(var2, MotionClock.now());
        boolean var4 = var3 != 1.0F;
        var2.merchantPushed = var4;
        if (var2.merchantPushed) {
            push(var1, centerX(var0), centerY(var0), var3, 0.0F);
        }
    }

    public static void merchantListEnd(AbstractContainerScreen<?> var0, GuiGraphicsExtractor var1) {
        ScreenMotion var2 = motion(var0);
        if (var2.merchantPushed) {
            var2.merchantPushed = false;
            var1.pose().popMatrix();
        }
    }

    public static void recipeBookForeground(AbstractRecipeBookScreen<?> var0, GuiGraphicsExtractor var1, Runnable var2) {
        ScreenMotion var3 = motion(var0);
        if (var3.bookDrawnUnder) {
            var3.bookDrawnUnder = false;
        } else {
            float var4 = popupScale(var3, MotionClock.now());
            if (var4 != 1.0F && ((RecipeBookScreenAccess)var0).vcraft$recipeBookNarrow()) {
                push(var1, centerX(var0), centerY(var0), var4, 0.0F);

                try {
                    var2.run();
                } finally {
                    var1.pose().popMatrix();
                }
            } else {
                var2.run();
            }
        }
    }

    public static float springScale(Screen var0) {
        ScreenMotion var1 = motion(var0);
        if (var1.springStartMs < 0L) {
            return 1.0F;
        } else {
            long var2 = MotionClock.now() - var1.springStartMs;
            if (var2 >= 782.58) {
                var1.springStartMs = -1L;
                return 1.0F;
            } else {
                return Ease.popCurve(var2);
            }
        }
    }

    @FunctionalInterface
    public interface MouseDraw {
        void draw(int var1, int var2);
    }
}
