package com.vcraft.reborn.client.gui.living;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class LivingScreenState {
    private static final float MAX_FRAME_S = 0.05F;
    private static final float HOVER_GAIN = 0.22F;
    private static final float HOVER_RATE = 7.5F;
    private static final float CARRY_SCALE = 1.22F;
    private static final float LAG_S = 0.045F;
    private static final long GLIDE_NS = 150000000L;
    private static final long FLIGHT_NS = 140000000L;
    private static final int MAX_FLIGHTS = 12;
    private static final long WIGGLE_DELAY_NS = 120000000L;
    private static final double WIGGLE_LOOP_S = 1.15;
    private static final double WIGGLE_ACTIVE = 0.6;
    private static final float WIGGLE_RAD = 0.11F;
    private static final float WIGGLE_PULSE = 0.03F;
    private static final double WIGGLE_FADE_IN_S = 0.2;
    private final float[] shakeOut = new float[2];
    private long lastNs;
    private long nowNs;
    private float dt;
    private long frame;
    private float shakeX;
    private float shakeY;
    private boolean shaking;
    final Matrix3x2f backdropPose = new Matrix3x2f();
    boolean backgroundPass;
    boolean backgroundPushed;
    boolean backdropShielded;
    boolean contentsPushed;
    @Nullable
    Slot drawingSlot;
    private final IdentityHashMap<Slot, LivingScreenState.Hover> hovers = new IdentityHashMap<>();
    private int creativeIndex = -1;
    private float creativeProgress;
    private long creativeSeenFrame = -2L;
    private ItemStack carried = ItemStack.EMPTY;
    private long carriedSinceNs;
    private boolean spreadingLastFrame;
    private boolean positioned;
    private float itemX;
    private float itemY;
    private boolean gliding;
    private long glideStartNs;
    private float glideFromX;
    private float glideFromY;
    private final List<LivingScreenState.Flight> flights = new ArrayList<>();
    private final List<LivingScreenState.Flight> freshFlights = new ArrayList<>();
    private boolean flightsDrawn;
    @Nullable
    private Slot pickupSource;

    void begin(AbstractContainerScreen<?> var1, LivingScreenAccess var2, CreativeSlotView var3) {
        long var4 = System.nanoTime();
        this.dt = this.lastNs == 0L ? 0.0F : Math.min(0.05F, Math.max(0.0F, (float)(var4 - this.lastNs) / 1.0E9F));
        this.lastNs = var4;
        this.nowNs = var4;
        this.frame++;
        this.flightsDrawn = false;
        this.freshFlights.clear();
        this.pickupSource = null;
        this.hovers.values().removeIf(var1x -> var1x.frame < this.frame - 1L);
        if (this.creativeSeenFrame < this.frame - 1L) {
            this.creativeIndex = -1;
            this.creativeProgress = 0.0F;
        } else {
            this.creativeProgress = Math.min(1.0F, this.creativeProgress + 7.5F * this.dt);
        }

        Minecraft var6 = Minecraft.getInstance();
        double var7 = var6.mouseHandler.getScaledXPos(var6.getWindow());
        double var9 = var6.mouseHandler.getScaledYPos(var6.getWindow());
        this.updatePanel(var2, var7, var9);
        if (!LivingGuiSettings.inventory) {
            this.carried = ItemStack.EMPTY;
            this.positioned = false;
            this.gliding = false;
            this.flights.clear();
        } else {
            this.flights.removeIf(var2x -> var4 - var2x.startNs >= 140000000L);
            this.trackCarried(var1, var2, var3, var7, var9);
        }
    }

    private void updatePanel(LivingScreenAccess var1, double var2, double var4) {
        this.shaking = LivingGuiSettings.shake() && ScreenShake.offset(this.nowNs, this.shakeOut);
        this.shakeX = this.shaking ? this.shakeOut[0] : 0.0F;
        this.shakeY = this.shaking ? this.shakeOut[1] : 0.0F;
    }

    private void trackCarried(AbstractContainerScreen<?> var1, LivingScreenAccess var2, CreativeSlotView var3, double var4, double var6) {
        ItemStack var8 = var1.getMenu().getCarried();
        boolean var9 = LivingGuiSettings.motion() && motionAllowedInGameMode();
        float var10 = (float)var4 - 8.0F;
        float var11 = (float)var6 - 8.0F;
        if (!sameStack(this.carried, var8)) {
            ItemStack var12 = this.carried;
            boolean var13 = !var12.isEmpty() && !var8.isEmpty() && ItemStack.isSameItemSameComponents(var12, var8);
            if (!var13) {
                this.carriedSinceNs = this.nowNs;
            }

            if (var9) {
                Slot var15 = var2.vcraft$livingHoveredSlot();
                if (var12.isEmpty()) {
                    if (var15 != null) {
                        this.startGlide(slotScreenX(var2, var15), slotScreenY(var1, var2, var3, var15));
                        this.pickupSource = var15;
                    } else {
                        this.snap(var10, var11);
                    }
                } else {
                    int var16 = !var8.isEmpty() && var13 ? var12.getCount() - var8.getCount() : var12.getCount();
                    if (var16 > 0 && var15 != null && !this.spreadingLastFrame) {
                        this.launch(var1, var2, var3, var12.copyWithCount(var16), var15, var10, var11);
                    }

                    if (!var8.isEmpty() && !var13) {
                        if (var15 != null) {
                            this.startGlide(slotScreenX(var2, var15), slotScreenY(var1, var2, var3, var15));
                        } else {
                            this.snap(var10, var11);
                        }
                    }
                }
            }

            this.carried = var8.isEmpty() ? ItemStack.EMPTY : var8.copy();
        }

        this.spreadingLastFrame = var2.vcraft$livingSpreading();
        if (var9 && !this.carried.isEmpty()) {
            if (!this.positioned) {
                this.snap(var10, var11);
            }

            if (this.gliding) {
                float var18 = (float)(this.nowNs - this.glideStartNs) / 1.5E8F;
                if (var18 >= 1.0F) {
                    this.gliding = false;
                    this.itemX = var10;
                    this.itemY = var11;
                } else {
                    float var20 = easeOutCubic(var18);
                    this.itemX = this.glideFromX + (var10 - this.glideFromX) * var20;
                    this.itemY = this.glideFromY + (var11 - this.glideFromY) * var20;
                }
            } else {
                float var19 = 1.0F - (float)Math.exp(-this.dt / 0.045F);
                this.itemX = this.itemX + (var10 - this.itemX) * var19;
                this.itemY = this.itemY + (var11 - this.itemY) * var19;
            }
        } else {
            this.positioned = false;
            this.gliding = false;
        }
    }

    private void startGlide(float var1, float var2) {
        this.gliding = true;
        this.glideStartNs = this.nowNs;
        this.glideFromX = var1;
        this.glideFromY = var2;
        this.itemX = var1;
        this.itemY = var2;
        this.positioned = true;
    }

    private void snap(float var1, float var2) {
        this.gliding = false;
        this.itemX = var1;
        this.itemY = var2;
        this.positioned = true;
    }

    private void launch(AbstractContainerScreen<?> var1, LivingScreenAccess var2, CreativeSlotView var3, ItemStack var4, Slot var5, float var6, float var7) {
        float var8 = this.positioned ? this.itemX : var6;
        float var9 = this.positioned ? this.itemY : var7;
        LivingScreenState.Flight var10 = new LivingScreenState.Flight(
            var4, var5, var8, var9, slotScreenX(var2, var5), slotScreenY(var1, var2, var3, var5), this.nowNs
        );
        if (this.flights.size() >= 12) {
            this.flights.removeFirst();
        }

        this.flights.add(var10);
        this.freshFlights.add(var10);
    }

    private static float slotScreenX(LivingScreenAccess var0, Slot var1) {
        return var0.vcraft$livingLeft() + var1.x;
    }

    private static float slotScreenY(AbstractContainerScreen<?> var0, LivingScreenAccess var1, CreativeSlotView var2, Slot var3) {
        return var1.vcraft$livingTop() + var3.y + var2.drawnOffsetY(var0, var3);
    }

    private static boolean motionAllowedInGameMode() {
        Minecraft var0 = Minecraft.getInstance();
        if (var0.gameMode == null) {
            return false;
        }

        GameType var1 = var0.gameMode.getPlayerMode();
        return var1 == GameType.SURVIVAL || var1 == GameType.CREATIVE || var1 == GameType.ADVENTURE;
    }

    private static boolean sameStack(ItemStack var0, ItemStack var1) {
        return !var0.isEmpty() && !var1.isEmpty()
            ? var0.getCount() == var1.getCount() && ItemStack.isSameItemSameComponents(var0, var1)
            : var0.isEmpty() == var1.isEmpty();
    }

    List<LivingScreenState.Flight> freshFlights() {
        return this.freshFlights;
    }

    @Nullable
    Slot freshTarget() {
        return this.freshFlights.isEmpty() ? null : this.freshFlights.getLast().target;
    }

    @Nullable
    Slot pickupSource() {
        return this.pickupSource;
    }

    boolean awaitsFlight(@Nullable Slot var1) {
        if (var1 == null) {
            return false;
        }

        for (LivingScreenState.Flight var3 : this.flights) {
            if (var3.target == var1) {
                return true;
            }
        }

        return false;
    }

    @Nullable
    ItemStack heldContents(@Nullable Slot var1) {
        if (var1 == null) {
            return null;
        }

        for (LivingScreenState.Flight var3 : this.flights) {
            if (var3.target == var1) {
                return var3.under;
            }
        }

        return null;
    }

    boolean needsPanelTransform() {
        return this.shaking;
    }

    void applyPanelTransform(Matrix3x2fStack var1, LivingScreenAccess var2) {
        float var3 = var2.vcraft$livingLeft() + var2.vcraft$livingWidth() * 0.5F;
        float var4 = var2.vcraft$livingTop() + var2.vcraft$livingHeight() * 0.5F;
        var1.translate(var3 + this.shakeX, var4 + this.shakeY);
        var1.translate(-var3, -var4);
    }

    boolean pushSlotItem(
        Matrix3x2fStack var1, AbstractContainerScreen<?> var2, LivingScreenAccess var3, CreativeSlotView var4, ItemStack var5, int var6, int var7
    ) {
        Slot var8 = this.drawingSlot;
        if (var8 != null && !this.awaitsFlight(var8)) {
            float var9 = 1.0F;
            float var10 = 0.0F;
            if (LivingGuiSettings.zoom()) {
                boolean var11 = var4.looksHovered(var2, var8, var8 == var3.vcraft$livingHoveredSlot());
                int var12 = var4.shownItemIndex(var2, var8);
                var9 *= var12 >= 0 ? this.creativeHoverScale(var12, var11) : this.hoverScale(var8, var11);
            }

            if (LivingGuiSettings.wiggle()
                && !this.carried.isEmpty()
                && !var5.isEmpty()
                && this.nowNs - this.carriedSinceNs >= 120000000L
                && ItemStack.isSameItemSameComponents(var5, this.carried)) {
                double var21 = (this.nowNs - this.carriedSinceNs - 120000000L) / 1.0E9;
                double var13 = ((var8.x * 73 + var8.y * 151) * 73244475 >>> 8 & 65535) / 65536.0 * 1.15;
                double var15 = (var21 + var13) % 1.15 / 1.15;
                if (var15 < 0.6) {
                    double var17 = var15 / 0.6;
                    double var19 = Math.sin(Math.PI * var17) * Math.min(1.0, var21 / 0.2);
                    var10 = (float)(0.11F * var19 * Math.sin((Math.PI * 4) * var17));
                }
            }

            if (Math.abs(var9 - 1.0F) < 1.0E-4F && Math.abs(var10) < 1.0E-4F) {
                return false;
            }

            float var22 = var6 + 8.0F;
            float var23 = var7 + 8.0F;
            var1.pushMatrix();
            var1.translate(var22, var23);
            if (var10 != 0.0F) {
                var1.rotate(var10);
            }

            var1.scale(var9, var9);
            var1.translate(-var22, -var23);
            return true;
        } else {
            return false;
        }
    }

    private float hoverScale(Slot var1, boolean var2) {
        LivingScreenState.Hover var3 = this.hovers.get(var1);
        if (var3 == null) {
            if (!var2) {
                return 1.0F;
            }

            var3 = new LivingScreenState.Hover();
            this.hovers.put(var1, var3);
        }

        if (var3.frame != this.frame) {
            var3.frame = this.frame;
            var3.progress = clamp(var3.progress + (var2 ? 7.5F : -7.5F) * this.dt, 0.0F, 1.0F);
        }

        if (!var2 && var3.progress <= 0.0F) {
            this.hovers.remove(var1);
            return 1.0F;
        } else {
            return 1.0F + 0.22F * easeOutSoftBack(var3.progress);
        }
    }

    private float creativeHoverScale(int var1, boolean var2) {
        if (!var2) {
            return 1.0F;
        }

        if (var1 != this.creativeIndex) {
            this.creativeIndex = var1;
            this.creativeProgress = 0.0F;
        }

        this.creativeSeenFrame = this.frame;
        return 1.0F + 0.22F * easeOutSoftBack(this.creativeProgress);
    }

    boolean drawCarried(GuiGraphicsExtractor var1, ItemStack var2, @Nullable String var3) {
        this.drawFlights(var1);
        if (this.positioned && LivingGuiSettings.motion() && !var2.isEmpty()) {
            Matrix3x2fStack var4 = var1.pose();
            var4.pushMatrix();
            var4.translate(this.itemX + 8.0F, this.itemY + 8.0F);
            var4.scale(1.22F, 1.22F);
            var1.item(var2, -8, -8);
            var4.popMatrix();
            Font var5 = Minecraft.getInstance().font;
            var1.itemDecorations(var5, var2, Math.round(this.itemX), Math.round(this.itemY), var3);
            return true;
        } else {
            return false;
        }
    }

    void finish(GuiGraphicsExtractor var1) {
        if (!this.flightsDrawn && !this.flights.isEmpty()) {
            var1.nextStratum();
            this.drawFlights(var1);
        }

        this.drawingSlot = null;
    }

    private void drawFlights(GuiGraphicsExtractor var1) {
        this.flightsDrawn = true;
        if (!this.flights.isEmpty()) {
            Matrix3x2fStack var2 = var1.pose();
            Font var3 = Minecraft.getInstance().font;
            Iterator var4 = this.flights.iterator();

            while (var4.hasNext()) {
                LivingScreenState.Flight var5 = (LivingScreenState.Flight)var4.next();
                float var6 = (float)(this.nowNs - var5.startNs) / 1.4E8F;
                if (var6 >= 1.0F) {
                    var4.remove();
                } else {
                    float var7 = easeOutQuart(var6);
                    float var8 = var5.fromX + (var5.toX - var5.fromX) * var7;
                    float var9 = var5.fromY + (var5.toY - var5.fromY) * var7;
                    float var10 = 1.22F + -0.22000003F * var7;
                    var2.pushMatrix();
                    var2.translate(var8 + 8.0F, var9 + 8.0F);
                    var2.scale(var10, var10);
                    var1.item(var5.stack, -8, -8);
                    var2.popMatrix();
                    if (var5.stack.getCount() > 1) {
                        var2.pushMatrix();
                        var2.translate(var8, var9);
                        var1.itemDecorations(var3, var5.stack, 0, 0);
                        var2.popMatrix();
                    }
                }
            }
        }
    }

    private static float clamp(float var0, float var1, float var2) {
        return var0 < var1 ? var1 : Math.min(var0, var2);
    }

    private static float easeOutCubic(float var0) {
        float var1 = 1.0F - clamp(var0, 0.0F, 1.0F);
        return 1.0F - var1 * var1 * var1;
    }

    private static float easeOutQuart(float var0) {
        float var1 = 1.0F - clamp(var0, 0.0F, 1.0F);
        return 1.0F - var1 * var1 * var1 * var1;
    }

    private static float easeOutSoftBack(float var0) {
        float var1 = clamp(var0, 0.0F, 1.0F) - 1.0F;
        float var2 = 1.1F;
        return 1.0F + (var2 + 1.0F) * var1 * var1 * var1 + var2 * var1 * var1;
    }

    public static final class Flight {
        final ItemStack stack;
        final Slot target;
        final float fromX;
        final float fromY;
        final float toX;
        final float toY;
        final long startNs;
        @Nullable
        public ItemStack under;

        Flight(ItemStack var1, Slot var2, float var3, float var4, float var5, float var6, long var7) {
            this.stack = var1;
            this.target = var2;
            this.fromX = var3;
            this.fromY = var4;
            this.toX = var5;
            this.toY = var6;
            this.startNs = var7;
        }
    }

    private static final class Hover {
        float progress;
        long frame;
    }
}
