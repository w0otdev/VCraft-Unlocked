package com.vcraft.reborn.client.motion.slot;

import com.vcraft.reborn.client.motion.MotionClock;
import com.vcraft.reborn.client.performance.Config;
import java.util.IdentityHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.ItemPickerMenu;
import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class ContainerSlotMotion {
    private static final long OPEN_GRACE_MS = 50L;
    private final IdentityHashMap<Slot, ContainerSlotMotion.Tracked> tracked = new IdentityHashMap<>();
    private long firstFrameMs = -1L;
    private long frame;

    public void beginFrame(AbstractContainerMenu var1, @Nullable Slot var2, @Nullable Slot var3) {
        long var6 = MotionClock.now();
        this.frame++;
        NonNullList var8 = var1.slots;
        int var9 = var8.size();
        ItemStack[] var10 = new ItemStack[var9];
        ItemStack[] var11 = new ItemStack[var9];
        SlotMotion[] var12 = new SlotMotion[var9];
        int var13 = -1;
        int var14 = -1;

        for (int var5 = 0; var5 < var9; var5++) {
            Slot var15 = (Slot)var8.get(var5);
            ItemStack var16 = var15.getItem();
            ContainerSlotMotion.Tracked var17 = this.tracked.get(var15);
            if (var17 == null) {
                var17 = new ContainerSlotMotion.Tracked(var16.copy());
                this.tracked.put(var15, var17);
            }

            var17.seenFrame = this.frame;
            var10[var5] = var17.last;
            var11[var5] = var16;
            var12[var5] = var17.motion;
            if (var15 == var2) {
                var13 = var5;
            }

            if (var15 == var3) {
                var14 = var5;
            }
        }

        this.tracked.values().removeIf(var1x -> var1x.seenFrame != this.frame);
        boolean var21 = this.firstFrameMs < 0L;
        if (var21) {
            this.firstFrameMs = var6;
        }

        boolean var4 = !var21 && var6 - this.firstFrameMs >= 50L && Config.particleEffectEnabled("inventory_item_bounce") && !browsingCreativeTabs(var1);
        if (var4) {
            SlotChanges.apply(var10, var11, var12, var13, var14, var6);
        } else {
            for (SlotMotion var20 : var12) {
                var20.clear();
            }
        }

        for (int var23 = 0; var23 < var9; var23++) {
            if (!ItemStack.matches(var10[var23], var11[var23])) {
                this.tracked.get(var8.get(var23)).last = var11[var23].copy();
            }
        }
    }

    private static boolean browsingCreativeTabs(AbstractContainerMenu var0) {
        CreativeModeInventoryScreen var1;
        Screen var2;
        return var0 instanceof ItemPickerMenu
            && (var2 = Minecraft.getInstance().gui.screen()) instanceof CreativeModeInventoryScreen
            && !(var1 = (CreativeModeInventoryScreen)var2).isInventoryOpen();
    }

    public boolean renderSlotItem(GuiGraphicsExtractor var1, @Nullable Slot var2, ItemStack var3, int var4, int var5, int var6, boolean var7) {
        ContainerSlotMotion.Tracked var8 = var2 == null ? null : this.tracked.get(var2);
        if (var8 == null) {
            return false;
        }

        SlotMotion var10 = var8.motion;
        long var11 = MotionClock.now();
        if (!var10.active(var11)) {
            return false;
        }

        drawGhost(var1, var10, var4, var5, var6, var7, var11);
        if (!var3.isEmpty()) {
            float var13 = var10.bumpScale(var11) * var10.popScale(var11);
            Matrix3x2fStack var14 = var1.pose();
            var14.pushMatrix();
            scaleAround(var14, var4 + 8.0F, var5 + 8.0F, var13);
            drawItem(var1, var3, var4, var5, var6, var7);
            PotionOverlayIcons.draw(var1, var3, var4, var5);
            var14.popMatrix();
        }

        return true;
    }

    public boolean renderGhostIfPresent(GuiGraphicsExtractor var1, @Nullable Slot var2, int var3, int var4, int var5, boolean var6) {
        ContainerSlotMotion.Tracked var7 = var2 == null ? null : this.tracked.get(var2);
        return var7 != null && drawGhost(var1, var7.motion, var3, var4, var5, var6, MotionClock.now());
    }

    public ItemStack getLastTrackedStack(@Nullable Slot var1) {
        ContainerSlotMotion.Tracked var2 = var1 == null ? null : this.tracked.get(var1);
        return var2 == null ? ItemStack.EMPTY : var2.last;
    }

    public void reset() {
        this.tracked.clear();
        this.firstFrameMs = -1L;
    }

    private static boolean drawGhost(GuiGraphicsExtractor var0, SlotMotion var1, int var2, int var3, int var4, boolean var5, long var6) {
        float var8 = var1.ghostScale(var6);
        if (var8 <= 0.0F) {
            return false;
        }

        Matrix3x2fStack var9 = var0.pose();
        var9.pushMatrix();
        scaleAround(var9, var2 + 8.0F, var3 + 8.0F, var8);
        drawItem(var0, var1.ghostStack(), var2, var3, var4, var5);
        var9.popMatrix();
        return true;
    }

    private static void drawItem(GuiGraphicsExtractor var0, ItemStack var1, int var2, int var3, int var4, boolean var5) {
        if (var5) {
            var0.fakeItem(var1, var2, var3, var4);
        } else {
            var0.item(var1, var2, var3, var4);
        }
    }

    static void scaleAround(Matrix3x2fStack var0, float var1, float var2, float var3) {
        var0.translate(var1, var2);
        var0.scale(var3, var3);
        var0.translate(-var1, -var2);
    }

    private static final class Tracked {
        ItemStack last;
        final SlotMotion motion = new SlotMotion();
        long seenFrame;

        Tracked(ItemStack var1) {
            this.last = var1;
        }
    }
}
