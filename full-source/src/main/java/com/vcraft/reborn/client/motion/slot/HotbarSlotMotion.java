package com.vcraft.reborn.client.motion.slot;

import com.vcraft.reborn.client.motion.Ease;
import com.vcraft.reborn.client.motion.MotionClock;
import com.vcraft.reborn.client.performance.Config;
import java.util.Arrays;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class HotbarSlotMotion {
    private static final Logger LOGGER = LoggerFactory.getLogger("vcraft-reborn");
    private static final HotbarSlotMotion INSTANCE = new HotbarSlotMotion();
    private static final int HOTBAR = 9;
    private static final int OFFHAND = 9;
    private static final float SELECTED_SCALE = 1.3F;
    private static final long ZOOM_MS = 250L;
    private static final float WOBBLE_DEGREES = 9.0F;
    private static final long WOBBLE_TIP_MS = 70L;
    private static final long WOBBLE_SETTLE_MS = 1000L;
    private static final int RESTLESS_FRAMES = 12;
    private static final float MAX_SCALE = 2.5F;
    private final ItemStack[] last = new ItemStack[10];
    private final ItemStack[] current = new ItemStack[10];
    private final SlotMotion[] motions = new SlotMotion[10];
    private final float[] zoomFrom = new float[9];
    private final float[] zoomTo = new float[9];
    private long zoomStartMs = -1L;
    private int selected = -1;
    private int wobbleSlot = -1;
    private long wobbleStartMs;
    private final int[] changedFrames = new int[10];
    private final boolean[] restless = new boolean[10];
    private final Matrix3x2f poseBefore = new Matrix3x2f();
    private UUID playerId;
    private boolean primed;
    private boolean broken;

    private HotbarSlotMotion() {
        for (int var1 = 0; var1 < this.motions.length; var1++) {
            this.motions[var1] = new SlotMotion();
        }

        this.clearAll();
    }

    public static HotbarSlotMotion getInstance() {
        return INSTANCE;
    }

    private void clearAll() {
        Arrays.fill(this.last, ItemStack.EMPTY);

        for (SlotMotion var4 : this.motions) {
            var4.clear();
        }

        Arrays.fill(this.zoomFrom, 1.0F);
        Arrays.fill(this.zoomTo, 1.0F);
        Arrays.fill(this.changedFrames, 0);
        Arrays.fill(this.restless, false);
        this.zoomStartMs = -1L;
        this.selected = -1;
        this.wobbleSlot = -1;
        this.primed = false;
    }

    public void beginFrame(Player var1) {
        if (var1 != null && Minecraft.getInstance().level != null) {
            if (!var1.getUUID().equals(this.playerId)) {
                this.clearAll();
                this.playerId = var1.getUUID();
            }

            long var4 = MotionClock.now();
            Inventory var6 = var1.getInventory();

            for (int var3 = 0; var3 < 9; var3++) {
                this.current[var3] = var6.getItem(var3);
            }

            this.current[9] = var1.getOffhandItem();
            int var13 = var6.getSelectedSlot();
            boolean var7 = Config.hotbarSlotAnimationEnabled();
            if (this.primed && var7) {
                SlotChanges.apply(this.last, this.current, this.motions, -1, -1, var4);
            } else {
                for (SlotMotion var11 : this.motions) {
                    var11.clear();
                }
            }

            for (int var2 = 0; var2 < this.last.length; var2++) {
                if (!ItemStack.matches(this.last[var2], this.current[var2])) {
                    this.last[var2] = this.current[var2].copy();
                    this.trackRestless(var2);
                } else {
                    this.changedFrames[var2] = 0;
                    this.restless[var2] = false;
                }

                if (this.restless[var2]) {
                    this.motions[var2].clear();
                }
            }

            if (var13 != this.selected) {
                if (this.primed && var7) {
                    for (int var12 = 0; var12 < 9; var12++) {
                        this.zoomFrom[var12] = this.zoom(var12, var4);
                        this.zoomTo[var12] = var12 == var13 ? 1.3F : 1.0F;
                    }

                    this.zoomStartMs = var4;
                    this.wobbleSlot = var13;
                    this.wobbleStartMs = var4;
                } else {
                    this.snapZoom(var13);
                }

                this.selected = var13;
            }

            if (!var7) {
                this.snapZoom(var13);
            }

            this.primed = true;
        } else {
            this.clearAll();
            this.playerId = null;
        }
    }

    private void trackRestless(int var1) {
        if (this.changedFrames[var1] < 12) {
            int var2 = var1;
            this.changedFrames[var2]++;
        } else {
            if (!this.restless[var1]) {
                this.restless[var1] = true;
                LOGGER.warn(
                    "[Nexora] Hotbar slot {} changes every frame ({}); drawing it without animation",
                    var1 == 9 ? "offhand" : Integer.toString(var1 + 1),
                    this.current[var1].getItem()
                );
            }
        }
    }

    private void snapZoom(int var1) {
        for (int var2 = 0; var2 < 9; var2++) {
            this.zoomTo[var2] = var2 == var1 ? 1.3F : 1.0F;
            this.zoomFrom[var2] = this.zoomTo[var2];
        }

        this.zoomStartMs = -1L;
        this.wobbleSlot = -1;
    }

    private float zoom(int var1, long var2) {
        if (this.zoomStartMs < 0L) {
            return this.zoomTo[var1];
        }

        float var4 = (float)(var2 - this.zoomStartMs) / 250.0F;
        return var4 >= 1.0F ? this.zoomTo[var1] : this.zoomFrom[var1] + (this.zoomTo[var1] - this.zoomFrom[var1]) * Ease.outQuint(var4);
    }

    private float wobble(int var1, long var2) {
        if (var1 != this.wobbleSlot) {
            return 0.0F;
        }

        long var5 = var2 - this.wobbleStartMs;
        float var4;
        if (var5 < 70L) {
            var4 = 9.0F * Ease.outCubic((float)var5 / 70.0F);
        } else {
            float var7 = (float)(var5 - 70L) / 1000.0F;
            if (var7 >= 1.0F) {
                this.wobbleSlot = -1;
                return 0.0F;
            }

            var4 = 9.0F * (1.0F - Ease.outElastic(var7));
        }

        return (float)Math.toRadians(var4);
    }

    public void renderHotbarSlot(
        GuiGraphicsExtractor var1, DeltaTracker var2, Player var3, ItemStack var4, int var5, int var6, int var7, int var8, Runnable var9
    ) {
        if (var7 >= 0 && var7 < 9) {
            long var10 = MotionClock.now();
            this.renderSlot(var1, var2, var3, var4, var5, var6, var7, var8, this.zoom(var7, var10), this.wobble(var7, var10), var9, var10);
        } else {
            var9.run();
        }
    }

    public void renderOffhandSlot(GuiGraphicsExtractor var1, DeltaTracker var2, Player var3, ItemStack var4, int var5, int var6, int var7, Runnable var8) {
        this.renderSlot(var1, var2, var3, var4, var5, var6, 9, var7, 1.0F, 0.0F, var8, MotionClock.now());
    }

    public void renderOffhandGhost(GuiGraphicsExtractor var1, Player var2) {
        if (Config.hotbarSlotAnimationEnabled() && !this.broken && !this.restless[9]) {
            SlotMotion var3 = this.motions[9];
            long var4 = MotionClock.now();
            float var6 = var3.ghostScale(var4);
            if (!(var6 <= 0.0F)) {
                int var7 = var1.guiWidth() / 2;
                boolean var8 = var2.getMainArm().getOpposite() == HumanoidArm.LEFT;
                int var9 = var8 ? var7 - 91 - 26 : var7 + 91 + 10;
                int var10 = var1.guiHeight() - 16 - 3;
                Matrix3x2fStack var11 = var1.pose();
                this.poseBefore.set(var11);

                try {
                    drawGhost(var1, var3.ghostStack(), var9, var10, 0, var6);
                } catch (RuntimeException var13) {
                    var11.set(this.poseBefore);
                    this.fail("the offhand ghost draw failed", var13);
                }
            }
        }
    }

    private void renderSlot(
        GuiGraphicsExtractor var1,
        DeltaTracker var2,
        Player var3,
        ItemStack var4,
        int var5,
        int var6,
        int var7,
        int var8,
        float var9,
        float var10,
        Runnable var11,
        long var12
    ) {
        boolean var14 = PotionOverlayIcons.hasOverlay(var4);
        if (Config.hotbarSlotAnimationEnabled() && !this.broken && !this.restless[var7]) {
            SlotMotion var15 = this.motions[var7];
            float var16 = var15.ghostScale(var12);
            float var17 = var9 * var15.bumpScale(var12) * var15.popScale(var12);
            if (var16 <= 0.0F && var17 == 1.0F && var10 == 0.0F && !var14) {
                var11.run();
            } else if (sane(var17, 2.5F) && sane(var16 * var9, 2.5F) && Math.abs(var10) <= 0.5F) {
                Matrix3x2fStack var18 = var1.pose();
                this.poseBefore.set(var18);

                try {
                    this.drawAnimated(var1, var2, var3, var4, var5, var6, var8, var9, var10, var17, var16, var14, var15);
                } catch (RuntimeException var20) {
                    var18.set(this.poseBefore);
                    this.fail("the animated hotbar draw failed", var20);
                    var11.run();
                    return;
                }

                if (!var18.equals(this.poseBefore, 1.0E-4F)) {
                    var18.set(this.poseBefore);
                    this.fail("the GUI transform was left changed after a hotbar item", null);
                }
            } else {
                var11.run();
            }
        } else {
            var11.run();
            if (var14) {
                PotionOverlayIcons.draw(var1, var4, var5, var6);
            }
        }
    }

    private static boolean sane(float var0, float var1) {
        return var0 >= 0.0F && var0 <= var1;
    }

    private void fail(String var1, RuntimeException var2) {
        this.broken = true;
        LOGGER.warn(
            "[Nexora] Hotbar slot animation turned off for this session: {}. Another mod may draw the hotbar too; the hotbar now draws plainly.", var1, var2
        );
    }

    private void drawAnimated(
        GuiGraphicsExtractor var1,
        DeltaTracker var2,
        Player var3,
        ItemStack var4,
        int var5,
        int var6,
        int var7,
        float var8,
        float var9,
        float var10,
        float var11,
        boolean var12,
        SlotMotion var13
    ) {
        if (var11 > 0.0F) {
            drawGhost(var1, var13.ghostStack(), var5, var6, var7, var11 * var8);
        }

        if (!var4.isEmpty()) {
            Matrix3x2fStack var14 = var1.pose();
            var14.pushMatrix();

            try {
                float var15 = var5 + 8.0F;
                float var16 = var6 + 8.0F;
                var14.translate(var15, var16);
                if (var9 != 0.0F) {
                    var14.rotate(var9);
                }

                var14.scale(var10, var10);
                var14.translate(-var15, -var16);
                float var17 = var4.getPopTime() - var2.getGameTimeDeltaPartialTick(false);
                if (var17 > 0.0F) {
                    float var18 = 1.0F + var17 / 5.0F;
                    var14.translate(var5 + 8.0F, var6 + 12.0F);
                    var14.scale(1.0F / var18, (var18 + 1.0F) / 2.0F);
                    var14.translate(-(var5 + 8.0F), -(var6 + 12.0F));
                }

                var1.item(var3, var4, var5, var6, var7);
                PotionOverlayIcons.draw(var1, var4, var5, var6);
            } finally {
                var14.popMatrix();
            }

            var1.itemDecorations(Minecraft.getInstance().font, var4, var5, var6);
        }
    }

    private static void drawGhost(GuiGraphicsExtractor var0, ItemStack var1, int var2, int var3, int var4, float var5) {
        Matrix3x2fStack var6 = var0.pose();
        var6.pushMatrix();

        try {
            ContainerSlotMotion.scaleAround(var6, var2 + 8.0F, var3 + 8.0F, var5);
            var0.item(var1, var2, var3, var4);
        } finally {
            var6.popMatrix();
        }
    }
}
