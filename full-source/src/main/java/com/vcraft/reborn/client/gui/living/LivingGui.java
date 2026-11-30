package com.vcraft.reborn.client.gui.living;

import com.vcraft.reborn.client.motion.slot.ContainerSlotMotion;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class LivingGui {
    private static volatile CreativeSlotView creativeSlotView = CreativeSlotView.PLAIN;

    private LivingGui() {
    }

    public static void useCreativeSlotView(@Nullable CreativeSlotView var0) {
        creativeSlotView = var0 == null ? CreativeSlotView.PLAIN : var0;
    }

    static LivingScreenState state(AbstractContainerScreen<?> var0) {
        return ((LivingScreenAccess)var0).vcraft$livingState();
    }

    public static void beginFrame(AbstractContainerScreen<?> var0) {
        LivingScreenAccess var1 = (LivingScreenAccess)var0;
        LivingScreenState var2 = var1.vcraft$livingState();
        var2.begin(var0, var1, creativeSlotView);
        if (var0 instanceof SlotAnimationHostAccess var3) {
            ContainerSlotMotion var4 = var3.vcraft$slotAnimations();

            for (LivingScreenState.Flight var6 : var2.freshFlights()) {
                var6.under = var4.getLastTrackedStack(var6.target);
            }

            var4.beginFrame(var0.getMenu(), var2.freshTarget(), var2.pickupSource());
        }
    }

    public static void endFrame(AbstractContainerScreen<?> var0, GuiGraphicsExtractor var1) {
        state(var0).finish(var1);
    }

    public static void discard(AbstractContainerScreen<?> var0) {
        ((LivingScreenAccess)var0).vcraft$livingDiscard();
    }

    public static boolean pushBackgroundTransform(AbstractContainerScreen<?> var0, GuiGraphicsExtractor var1) {
        LivingScreenAccess var2 = (LivingScreenAccess)var0;
        LivingScreenState var3 = var2.vcraft$livingState();
        var3.backgroundPass = true;
        var3.backgroundPushed = false;
        if (!var3.needsPanelTransform()) {
            return false;
        }

        Matrix3x2fStack var4 = var1.pose();
        var3.backdropPose.set(var4);
        var4.pushMatrix();
        var3.applyPanelTransform(var4, var2);
        var3.backgroundPushed = true;
        return true;
    }

    public static void popBackgroundTransform(AbstractContainerScreen<?> var0, GuiGraphicsExtractor var1, boolean var2) {
        LivingScreenState var3 = state(var0);
        var3.backgroundPass = false;
        var3.backgroundPushed = false;
        if (var2) {
            var1.pose().popMatrix();
        }
    }

    public static void shieldBackdrop(AbstractContainerScreen<?> var0, GuiGraphicsExtractor var1) {
        LivingScreenState var2 = state(var0);
        if (var2.backgroundPass && !var2.backdropShielded) {
            var2.backdropShielded = true;
            if (var2.backgroundPushed) {
                Matrix3x2fStack var3 = var1.pose();
                var3.pushMatrix();
                var3.set(var2.backdropPose);
            }
        }
    }

    public static void unshieldBackdrop(AbstractContainerScreen<?> var0, GuiGraphicsExtractor var1) {
        LivingScreenAccess var2 = (LivingScreenAccess)var0;
        LivingScreenState var3 = var2.vcraft$livingState();
        if (var3.backdropShielded) {
            var3.backdropShielded = false;
            if (var3.backgroundPushed) {
                var1.pose().popMatrix();
            }
        }
    }

    public static void pushContentsTransform(AbstractContainerScreen<?> var0, GuiGraphicsExtractor var1) {
        LivingScreenAccess var2 = (LivingScreenAccess)var0;
        LivingScreenState var3 = var2.vcraft$livingState();
        var3.contentsPushed = var3.needsPanelTransform();
        if (var3.contentsPushed) {
            Matrix3x2fStack var4 = var1.pose();
            var4.pushMatrix();
            var3.applyPanelTransform(var4, var2);
        }
    }

    public static void popContentsTransform(AbstractContainerScreen<?> var0, GuiGraphicsExtractor var1) {
        LivingScreenState var2 = state(var0);
        if (var2.contentsPushed) {
            var2.contentsPushed = false;
            var1.pose().popMatrix();
        }
    }

    public static void slotStarted(AbstractContainerScreen<?> var0, Slot var1) {
        state(var0).drawingSlot = var1;
    }

    public static void slotFinished(AbstractContainerScreen<?> var0) {
        state(var0).drawingSlot = null;
    }

    public static boolean pushSlotItemTransform(AbstractContainerScreen<?> var0, GuiGraphicsExtractor var1, ItemStack var2, int var3, int var4) {
        if (!LivingGuiSettings.inventory) {
            return false;
        }

        LivingScreenAccess var5 = (LivingScreenAccess)var0;
        return var5.vcraft$livingState().pushSlotItem(var1.pose(), var0, var5, creativeSlotView, var2, var3, var4);
    }

    public static void popSlotItemTransform(GuiGraphicsExtractor var0, boolean var1) {
        if (var1) {
            var0.pose().popMatrix();
        }
    }

    public static boolean isAwaitingFlight(AbstractContainerScreen<?> var0, @Nullable Slot var1) {
        return state(var0).awaitsFlight(var1);
    }

    @Nullable
    public static ItemStack heldContents(AbstractContainerScreen<?> var0, @Nullable Slot var1) {
        return state(var0).heldContents(var1);
    }

    public static boolean drawCarried(AbstractContainerScreen<?> var0, GuiGraphicsExtractor var1, ItemStack var2, @Nullable String var3) {
        return state(var0).drawCarried(var1, var2, var3);
    }

    public static void resultTaken(Player var0) {
        Minecraft var1 = Minecraft.getInstance();
        if (var0 != null && var0 == var1.player && var1.isSameThread()) {
            if (LivingGuiSettings.shake() && var1.gui.screen() instanceof AbstractContainerScreen) {
                ScreenShake.kick();
            }
        }
    }
}
