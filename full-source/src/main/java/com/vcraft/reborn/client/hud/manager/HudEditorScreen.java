package com.vcraft.reborn.client.hud.manager;

import com.vcraft.reborn.client.gui.scroll.Glide;
import com.vcraft.reborn.client.gui.scroll.PixelGrid;
import com.vcraft.reborn.client.gui.scroll.ScrollSettings;
import com.vcraft.reborn.client.hud.feed.FeedAmount;
import com.vcraft.reborn.client.hud.feed.PickupFeedWidget;
import com.vcraft.reborn.client.hud.util.HudDraw;
import com.vcraft.reborn.client.hud.widget.ResourceCounterWidget;
import com.vcraft.reborn.client.motion.MotionClock;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class HudEditorScreen extends Screen {
    private static final Logger LOGGER = LoggerFactory.getLogger("vcraft-reborn");
    private static final Identifier EXIT = ui("exit.png");
    private static final Identifier LEFT = ui("left.png");
    private static final Identifier RIGHT = ui("right.png");
    private static final Identifier CHEVRON = ui("dropdown_chevron.png");
    private static final Identifier CHEVRON_UP = ui("dropdown_chevron_up.png");
    private static final Identifier HANDLE_LEFT = ui("arrow_active_left.png");
    private static final Identifier HANDLE_RIGHT = ui("arrow_active.png");
    private static final Identifier TOGGLE_ON = ui("toggle_on.png");
    private static final Identifier TOGGLE_ON_HOVER = ui("toggle_on_hover.png");
    private static final Identifier TOGGLE_OFF = ui("toggle_off.png");
    private static final Identifier TOGGLE_OFF_HOVER = ui("toggle_off_hover.png");
    private static final long SLIDE_MS = 180L;
    private static final int HEADER = 28;
    private static final int PAD = 8;
    private static final int GLOBAL_TOP = 35;
    private static final int GLOBAL_HEIGHT = 28;
    private static final int VIEWPORT_TOP = 69;
    private static final int PANEL_GAP = 6;
    private static final int PANEL_COLLAPSED = 28;
    private static final int ROW_HEIGHT = 20;
    private static final int ROW_PITCH = 24;
    private static final int BODY_TOP = 34;
    private static final int WHEEL_STEP = 18;
    private static final int OUTLINE = -1;
    private static final int OUTLINE_SELECTED = -16711936;
    private static final int PANEL_FILL = -870573028;
    private static final int PANEL_OUTLINE = 1715749956;
    private static final int ACCENT = -11141240;
    private static final int DISABLED_ACCENT = -48060;
    private static final int HANDLE_SIZE = 6;
    private final Screen parent;
    private final List<HudEditorScreen.Panel> panels = new ArrayList<>();
    private final Set<String> expandedIds;
    private boolean sidebarOnLeft;
    private boolean sidebarOpen;
    private float openFraction;
    private long slideStartMs;
    private boolean sliding;
    private HudWidget selected;
    private HudWidget gestureWidget;
    private boolean resizing;
    private int resizeLeft;
    private int resizeTop;
    private int grabX;
    private int grabY;
    private double pressX;
    private double pressY;
    private boolean moved;
    private boolean wasSelectedWithSidebarOpen;
    private double targetScroll;
    private double smoothScroll;
    private boolean draggingScrollbar;
    private double scrollbarGrab;
    private boolean needsRebuild;
    private HudEditorScreen.LabelledToggle scaleToggle;

    public HudEditorScreen() {
        this(null);
    }

    public HudEditorScreen(Screen var1) {
        super(Component.translatable("nexora.hud.editor.title"));
        this.parent = var1;
        HudConfig var2 = HudConfig.get();
        this.sidebarOnLeft = var2.editorSidebarOnLeft;
        this.expandedIds = new LinkedHashSet<>(var2.editorExpandedWidgets);
    }

    private static Identifier ui(String var0) {
        return HudDraw.texture("hud/ui/" + var0);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        this.panels.clear();
        this.scaleToggle = this.addWidget(
            new HudEditorScreen.LabelledToggle(
                () -> "Scale with GUI scale: " + onOff(HudConfig.get().scaleWithGuiScale), () -> HudConfig.get().scaleWithGuiScale, () -> {
                    HudConfig var0 = HudConfig.get();
                    var0.scaleWithGuiScale = !var0.scaleWithGuiScale;
                    PickupFeedWidget.onConfigChanged();
                    var0.save();
                }
            )
        );

        for (HudWidget var2 : HudManager.getInstance().getWidgets()) {
            HudEditorScreen.Panel var3 = new HudEditorScreen.Panel(var2, this.expandedIds.contains(var2.getId()));
            this.panels.add(var3);
            this.buildPanel(var3);
        }

        this.needsRebuild = false;
    }

    private void requestRebuild() {
        this.needsRebuild = true;
    }

    private void buildPanel(HudEditorScreen.Panel var1) {
        HudWidget var2 = var1.widget;
        var1.toggle = this.addWidget(new HudEditorScreen.IconToggle(() -> var2.config().enabled, () -> {
            this.select(var2);
            var2.config().enabled = !var2.config().enabled;
            HudConfig.get().save();
        }));
        var1.expand = this.addWidget(new HudEditorScreen.ChevronButton(() -> var1.expanded, () -> {
            this.select(var2);
            this.setExpanded(var1, !var1.expanded);
        }));
        var1.body.clear();

        for (AbstractWidget var4 : this.bodyControls(var2)) {
            var1.body.add(this.addWidget(var4));
        }
    }

    private List<AbstractWidget> bodyControls(HudWidget var1) {
        String var2 = var1.getId();
        HudConfig.WidgetConfig var3 = var1.config();
        ArrayList var4 = new ArrayList();
        var4.add(
            this.slider(var1, 0.5, 3.0, 0.1, () -> var3.scale, var1x -> var3.scale = (float)var1x, var0 -> String.format(Locale.ROOT, "Scale: %.1fx", var0))
        );
        if (var2.equals("server_address")) {
            var4.add(
                this.slider(
                    var1,
                    0.25,
                    4.0,
                    0.05,
                    () -> var3.serverLogoScale,
                    var1x -> var3.serverLogoScale = (float)var1x,
                    var0 -> String.format(Locale.ROOT, "Server logo scale: %.2fx", var0)
                )
            );
        }

        var4.add(this.toggle(var1, () -> "Background: " + onOff(var3.showBackground), () -> {
            var3.showBackground = !var3.showBackground;
            this.requestRebuild();
        }));
        if (var2.equals("coordinates")) {
            var4.add(
                this.toggle(
                    var1,
                    () -> "Layout: " + (var3.coordinatesLayout() == HudConfig.CoordinatesLayout.VERTICAL ? "Vertical" : "Horizontal"),
                    () -> var3.coordinatesLayout = var3.coordinatesLayout() == HudConfig.CoordinatesLayout.VERTICAL
                        ? HudConfig.CoordinatesLayout.HORIZONTAL
                        : HudConfig.CoordinatesLayout.VERTICAL
                )
            );
        }

        if (var2.equals("auto_sprint")) {
            var4.add(this.autoSprintBox(var1, var3));
        }

        if (var3.showBackground) {
            var4.add(
                this.slider(
                    var1,
                    0.0,
                    255.0,
                    1.0,
                    () -> ARGB.alpha(var3.backgroundColor),
                    var1x -> var3.backgroundColor = ARGB.color((int)var1x, var3.backgroundColor & 16777215),
                    var0 -> "Background opacity: " + Math.round(var0 / 255.0 * 100.0) + "%"
                )
            );
        }

        if (var2.equals("item_pickup_display")) {
            this.addPickupControls(var1, var3, var4);
        }

        if (var1 instanceof ResourceCounterWidget var5) {
            this.addResourceControls(var5, var4);
        }

        boolean var7 = var2.equals("main_hand_item_info") || var2.equals("off_hand_item_info");
        if (var7) {
            var4.add(this.toggle(var1, () -> "Name: " + onOff(var3.heldItemDisplayName), () -> var3.heldItemDisplayName = !var3.heldItemDisplayName));
            var4.add(
                this.toggle(
                    var1,
                    () -> "Enchantments: " + onOff(var3.heldItemDisplayEnchantments),
                    () -> var3.heldItemDisplayEnchantments = !var3.heldItemDisplayEnchantments
                )
            );
        }

        if (var2.equals("effect_icons")) {
            var4.add(
                this.toggle(
                    var1,
                    () -> "Style: " + (var3.effectIconStyle() == HudConfig.EffectIconStyle.VANILLA ? "Vanilla" : "Nexora"),
                    () -> var3.effectIconStyle = var3.effectIconStyle() == HudConfig.EffectIconStyle.VANILLA
                        ? HudConfig.EffectIconStyle.VCRAFT
                        : HudConfig.EffectIconStyle.VANILLA
                )
            );
            var4.add(
                this.toggle(var1, () -> "Effect name: " + onOff(var3.effectIconDisplayName), () -> var3.effectIconDisplayName = !var3.effectIconDisplayName)
            );
        }

        if (var7 || var2.equals("armor_status")) {
            var4.add(
                this.toggle(
                    var1,
                    () -> "Durability: " + durabilityLabel(var3.armorDurabilityDisplay),
                    () -> var3.armorDurabilityDisplay = nextDurability(var3.armorDurabilityDisplay)
                )
            );
        }

        if (var2.equals("keystrokes")) {
            this.addKeystrokeControls(var1, var3, var4);
        }

        var4.add(this.button(var1, () -> "Reset", () -> {
            HudConfig.get().resetWidgetToDefault(var2);
            if (var2.equals("item_pickup_display")) {
                PickupFeedWidget.onConfigChanged();
            }

            this.requestRebuild();
        }));
        return var4;
    }

    private void addPickupControls(HudWidget var1, HudConfig.WidgetConfig var2, List<AbstractWidget> var3) {
        var3.add(
            this.pickupToggle(
                var1, () -> "Direction: " + slideLabel(var2.pickupSlideDirection), () -> var2.pickupSlideDirection = nextSlide(var2.pickupSlideDirection)
            )
        );
        var3.add(
            this.pickupToggle(
                var1,
                () -> "Stack: " + (var2.pickupStackDirection == HudConfig.PickupStackDirection.UP ? "Up" : "Down"),
                () -> var2.pickupStackDirection = var2.pickupStackDirection == HudConfig.PickupStackDirection.UP
                    ? HudConfig.PickupStackDirection.DOWN
                    : HudConfig.PickupStackDirection.UP
            )
        );
        var3.add(this.pickupToggle(var1, () -> "Sprite: " + onOff(var2.pickupDrawSprite), () -> var2.pickupDrawSprite = !var2.pickupDrawSprite));
        var3.add(this.pickupToggle(var1, () -> "Name: " + onOff(var2.pickupDisplayItemName), () -> var2.pickupDisplayItemName = !var2.pickupDisplayItemName));
        var3.add(
            this.pickupToggle(
                var1,
                () -> "Amount: " + FeedAmount.parse(var2.pickupDisplayAmount).label(),
                () -> var2.pickupDisplayAmount = FeedAmount.parse(var2.pickupDisplayAmount).next().name()
            )
        );
        var3.add(
            this.pickupToggle(var1, () -> "Inventory count: " + onOff(var2.pickupInventoryCount), () -> var2.pickupInventoryCount = !var2.pickupInventoryCount)
        );
        var3.add(
            this.pickupToggle(
                var1, () -> "Single count: " + onOff(var2.pickupDisplaySingleCount), () -> var2.pickupDisplaySingleCount = !var2.pickupDisplaySingleCount
            )
        );
    }

    private void addResourceControls(ResourceCounterWidget var1, List<AbstractWidget> var2) {
        var2.add(this.button(var1, () -> {
            ItemStack var1x = var1.heldStack();
            return var1x.isEmpty() ? "Add held item" : "Add: " + var1x.getHoverName().getString();
        }, () -> {
            if (var1.addHeldItem()) {
                this.requestRebuild();
            }
        }));

        for (String var4 : var1.trackedItemIds()) {
            var2.add(this.button(var1, () -> "Remove: " + var1.displayName(var4).getString(), () -> {
                var1.removeItem(var4);
                this.requestRebuild();
            }));
        }
    }

    private void addKeystrokeControls(HudWidget var1, HudConfig.WidgetConfig var2, List<AbstractWidget> var3) {
        var3.add(this.toggle(var1, () -> "Rainbow: " + onOff(var2.keystrokesRainbow), () -> {
            var2.keystrokesRainbow = !var2.keystrokesRainbow;
            this.requestRebuild();
        }));
        var3.add(this.colorSlider(var1, var2, "Text red: ", 16));
        var3.add(this.colorSlider(var1, var2, "Text green: ", 8));
        var3.add(this.colorSlider(var1, var2, "Text blue: ", 0));
        var3.add(
            this.slider(
                var1,
                0.0,
                255.0,
                1.0,
                () -> ARGB.alpha(var2.textColor),
                var1x -> var2.textColor = ARGB.color((int)var1x, var2.textColor & 16777215),
                var0 -> "Text opacity: " + Math.round(var0 / 255.0 * 100.0) + "%"
            )
        );
        if (var2.keystrokesRainbow) {
            var3.add(
                this.slider(
                    var1,
                    0.1,
                    5.0,
                    0.1,
                    () -> var2.keystrokesRainbowSpeed,
                    var1x -> var2.keystrokesRainbowSpeed = (float)var1x,
                    var0 -> String.format(Locale.ROOT, "Rainbow speed: %.1fx", var0)
                )
            );
            var3.add(
                this.slider(
                    var1,
                    0.25,
                    4.0,
                    0.25,
                    () -> var2.keystrokesRainbowScale,
                    var1x -> var2.keystrokesRainbowScale = (float)var1x,
                    var0 -> String.format(Locale.ROOT, "Rainbow scale: %.2fx", var0)
                )
            );
        }
    }

    private AbstractWidget colorSlider(HudWidget var1, HudConfig.WidgetConfig var2, String var3, int var4) {
        return this.slider(
            var1,
            0.0,
            255.0,
            1.0,
            () -> var2.textColor >>> var4 & 0xFF,
            var2x -> var2.textColor = var2.textColor & ~(255 << var4) | ((int)var2x & 0xFF) << var4,
            var1x -> var3 + (int)var1x
        );
    }

    private EditBox autoSprintBox(HudWidget var1, HudConfig.WidgetConfig var2) {
        EditBox var3 = new EditBox(this.font, 0, 0, 100, 20, Component.literal("Auto Sprint text"));
        var3.setMaxLength(64);
        var3.setHint(Component.literal("Auto Sprint text"));
        var3.setValue(var2.autoSprintText == null ? "Sprint (Toggled)" : var2.autoSprintText);
        var3.moveCursorToStart(false);
        var3.setResponder(var3x -> {
            this.select(var1);
            var2.autoSprintText = var3x;
            HudConfig.get().save();
        });
        return var3;
    }

    private AbstractWidget toggle(HudWidget var1, Supplier<String> var2, Runnable var3) {
        return this.button(var1, var2, var3);
    }

    private AbstractWidget pickupToggle(HudWidget var1, Supplier<String> var2, Runnable var3) {
        return this.button(var1, var2, () -> {
            var3.run();
            PickupFeedWidget.onConfigChanged();
        });
    }

    private AbstractWidget button(HudWidget var1, Supplier<String> var2, Runnable var3) {
        return new HudEditorScreen.LiveButton(var2, () -> {
            this.select(var1);
            var3.run();
            HudConfig.get().save();
        });
    }

    private AbstractWidget slider(HudWidget var1, double var2, double var4, double var6, DoubleSupplier var8, DoubleConsumer var9, DoubleFunction<String> var10) {
        return new HudEditorScreen.ValueSlider(this, this, var1, var2, var4, var6, var8, var9, var10);
    }

    private static String onOff(boolean var0) {
        return var0 ? "On" : "Off";
    }

    private static String slideLabel(HudConfig.PickupSlideDirection var0) {
        if (var0 == null) {
            return "Right";
        }

        return switch (var0) {
            case LEFT -> "Left";
            case RIGHT -> "Right";
            case UP -> "Up";
            case DOWN -> "Down";
        };
    }

    private static HudConfig.PickupSlideDirection nextSlide(HudConfig.PickupSlideDirection var0) {
        if (var0 == null) {
            return HudConfig.PickupSlideDirection.LEFT;
        }

        return switch (var0) {
            case LEFT -> HudConfig.PickupSlideDirection.UP;
            case RIGHT -> HudConfig.PickupSlideDirection.LEFT;
            case UP -> HudConfig.PickupSlideDirection.DOWN;
            case DOWN -> HudConfig.PickupSlideDirection.RIGHT;
        };
    }

    private static String durabilityLabel(HudConfig.ArmorDurabilityDisplay var0) {
        if (var0 == null) {
            return "Amount";
        }

        return switch (var0) {
            case AMOUNT -> "Amount";
            case PERCENT -> "Percent";
            case NONE -> "None";
        };
    }

    private static HudConfig.ArmorDurabilityDisplay nextDurability(HudConfig.ArmorDurabilityDisplay var0) {
        if (var0 == null) {
            return HudConfig.ArmorDurabilityDisplay.PERCENT;
        }

        return switch (var0) {
            case AMOUNT -> HudConfig.ArmorDurabilityDisplay.PERCENT;
            case PERCENT -> HudConfig.ArmorDurabilityDisplay.NONE;
            case NONE -> HudConfig.ArmorDurabilityDisplay.AMOUNT;
        };
    }

    private int sidebarWidth() {
        return Math.round(this.width * 0.35F);
    }

    private int sidebarLeft() {
        return this.sidebarOnLeft ? 0 : this.width - this.sidebarWidth();
    }

    private int sidebarRight() {
        return this.sidebarLeft() + this.sidebarWidth();
    }

    private int viewportLeft() {
        return this.sidebarLeft() + 8;
    }

    private int viewportWidth() {
        return this.sidebarWidth() - 16;
    }

    private int viewportHeight() {
        return Math.max(0, this.height - 69);
    }

    private float slideOffset() {
        float var1 = (1.0F - this.openFraction) * this.sidebarWidth() * (this.sidebarOnLeft ? -1.0F : 1.0F);
        return PixelGrid.snap(var1);
    }

    private boolean sidebarVisible() {
        return this.sidebarOpen || this.sliding;
    }

    private boolean sidebarFullyOpen() {
        return this.sidebarOpen && !this.sliding;
    }

    private int closeBoxX() {
        return this.sidebarRight() - 8 - 16;
    }

    private int titleX() {
        return this.sidebarLeft() + (this.sidebarWidth() - this.font.width("Nexora HUD")) / 2;
    }

    private int moveBoxX() {
        return this.sidebarOnLeft
            ? Math.min(this.titleX() + this.font.width("Nexora HUD") + 7, this.closeBoxX() - 7 - 16)
            : Math.max(this.sidebarLeft() + 8, this.titleX() - 7 - 16);
    }

    private int scrollbarX() {
        return this.sidebarRight() - 5;
    }

    private double contentHeight(boolean var1) {
        double var2 = 0.0;

        for (HudEditorScreen.Panel var5 : this.panels) {
            var2 += (var1 ? var5.targetHeight() : var5.currentHeight()) + 6.0F;
        }

        return var2;
    }

    private double maxScroll(boolean var1) {
        return Math.max(0.0, this.contentHeight(var1) - this.viewportHeight());
    }

    private int handleX() {
        return this.sidebarOnLeft ? 2 : this.width - 24;
    }

    private int handleY() {
        return (this.height - 15) / 2;
    }

    private float handleBob() {
        double var1 = MotionClock.now() % 1400L / 1400.0 * Math.PI * 2.0;
        float var3 = PixelGrid.snap(Math.sin(var1) * 3.0);
        return this.sidebarOnLeft ? var3 : -var3;
    }

    private void setSidebarOpen(boolean var1) {
        if (var1 != this.sidebarOpen) {
            float var2 = var1 ? this.openFraction : 1.0F - this.openFraction;
            float var3 = 1.0F - (float)Math.cbrt(1.0F - Mth.clamp(var2, 0.0F, 1.0F));
            this.slideStartMs = MotionClock.now() - (long)(var3 * 180.0F);
            this.sidebarOpen = var1;
            this.sliding = true;
            if (!var1) {
                this.selected = null;
                this.gestureWidget = null;
            }
        }
    }

    private void updateAnimations() {
        if (this.sliding) {
            float var1 = (float)(MotionClock.now() - this.slideStartMs) / 180.0F;
            if (var1 >= 1.0F) {
                this.sliding = false;
                this.openFraction = this.sidebarOpen ? 1.0F : 0.0F;
            } else {
                float var2 = 1.0F - Math.max(0.0F, var1);
                float var3 = 1.0F - var2 * var2 * var2;
                this.openFraction = this.sidebarOpen ? var3 : 1.0F - var3;
            }
        }

        double var7 = ScrollSettings.smoothness();

        for (HudEditorScreen.Panel var4 : this.panels) {
            float var5 = var4.expanded ? 1.0F : 0.0F;
            float var6 = (float)Glide.follow(var4.progress, var5, var7, 0.001);
            var4.progress = Math.abs(var6 - var5) < 0.01F ? var5 : var6;
        }

        this.targetScroll = Glide.clamp(this.targetScroll, 0.0, this.maxScroll(true));
        double var9 = Glide.follow(this.smoothScroll, this.targetScroll, var7, PixelGrid.epsilon());
        this.smoothScroll = Math.abs(var9 - this.targetScroll) < 0.25 ? this.targetScroll : var9;
        this.smoothScroll = Glide.clamp(this.smoothScroll, 0.0, Math.max(this.maxScroll(false), 0.0));
    }

    private void setExpanded(HudEditorScreen.Panel var1, boolean var2) {
        var1.expanded = var2;
        if (var2) {
            this.expandedIds.add(var1.widget.getId());
        } else {
            this.expandedIds.remove(var1.widget.getId());
        }

        HudConfig.get().editorExpandedWidgets = new LinkedHashSet<>(this.expandedIds);
    }

    private void focusPanel(HudEditorScreen.Panel var1) {
        if (!var1.expanded) {
            this.setExpanded(var1, true);
        }

        double var2 = 0.0;

        for (HudEditorScreen.Panel var5 : this.panels) {
            if (var5 == var1) {
                break;
            }

            var2 += var5.targetHeight() + 6.0F;
        }

        double var6 = var2 + var1.targetHeight() / 2.0 - this.viewportHeight() / 2.0;
        this.targetScroll = Glide.clamp(var6, 0.0, this.maxScroll(true));
    }

    private HudEditorScreen.Panel panelOf(HudWidget var1) {
        for (HudEditorScreen.Panel var3 : this.panels) {
            if (var3.widget == var1) {
                return var3;
            }
        }

        return null;
    }

    private void select(HudWidget var1) {
        this.selected = var1;
    }

    private void layoutControls(int var1, int var2) {
        boolean var3 = this.sidebarVisible();
        boolean var4 = this.sidebarFullyOpen();
        int var5 = this.viewportLeft();
        int var6 = this.viewportWidth();
        byte var7 = 69;
        int var8 = this.height;
        int var9 = var5;
        this.scaleToggle.setRectangle(var6 - 20, 20, var9 + 10, 39);
        this.scaleToggle.visible = var3;
        this.scaleToggle.active = var4;
        double var10 = var7 - this.smoothScroll;

        for (HudEditorScreen.Panel var13 : this.panels) {
            int var14 = (int)Math.round(var10);
            float var15 = var13.currentHeight();
            var13.top = var14;
            var13.height = var15;
            boolean var16 = var3 && var14 + 6 + 16 > var7 && var14 + 6 < var8;
            var13.toggle.setRectangle(30, 16, var5 + 8, var14 + 6);
            var13.toggle.visible = var16;
            var13.toggle.active = var4 && var16;
            var13.expand.setRectangle(16, 16, var5 + var6 - 24, var14 + 6);
            var13.expand.visible = var16;
            var13.expand.active = var4 && var16;
            int var17 = Math.max(var7, var14 + 28);
            int var18 = (int)Math.min(var8, var14 + var15);
            int var19 = var14 + 34;

            for (AbstractWidget var21 : var13.body) {
                var21.setRectangle(var6 - 20, 20, var5 + 10, var19);
                boolean var22 = var3 && var13.expanded && var19 + 20 > var17 && var19 < var18;
                var21.visible = var22;
                var21.active = var4 && var22;
                boolean var23 = var21.active;
                if (var21 instanceof HudEditorScreen.LiveButton var24) {
                    var24.refresh();
                }

                if (var21 instanceof EditBox var25) {
                    if (!var25.active && var25.isFocused()) {
                        var25.setFocused(false);
                    }

                    if (!var25.isFocused()) {
                        var25.moveCursorToStart(false);
                    }
                }

                var19 += 24;
            }

            var10 += var15 + 6.0F;
        }

        this.scaleToggle.refresh();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
        if (this.needsRebuild) {
            this.rebuildWidgets();
        }

        this.updateAnimations();
        this.layoutControls(var2, var3);
        this.drawCanvas(var1);
        if (this.sidebarVisible()) {
            Matrix3x2fStack var5 = var1.pose();
            var5.pushMatrix();
            var5.translate(this.slideOffset(), 0.0F);
            int var6 = Math.round(var2 - this.slideOffset());
            this.drawSidebar(var1, var6, var3, var4);
            var5.popMatrix();
        }

        if (!this.sidebarOpen || this.sliding) {
            this.drawHandle(var1);
        }
    }

    private void drawCanvas(GuiGraphicsExtractor var1) {
        Matrix3x2fStack var2 = var1.pose();

        for (HudWidget var4 : HudManager.getInstance().getWidgets()) {
            if (var4.config().enabled) {
                boolean var5 = false;

                try {
                    var2.pushMatrix();
                    var5 = true;
                    var2.translate(var4.screenX(this.width), var4.screenY(this.height));
                    float var6 = var4.effectiveScale();
                    var2.scale(var6, var6);
                    var4.extractEditorRenderState(var1, DeltaTracker.ZERO);
                } catch (VirtualMachineError var11) {
                    throw var11;
                } catch (Throwable var12) {
                    LOGGER.debug("HUD editor preview of '{}' failed", var4.getId(), var12);
                } finally {
                    if (var5) {
                        var2.popMatrix();
                    }
                }

                int[] var14 = this.bounds(var4);
                boolean var7 = var4 == this.selected;
                var1.outline(var14[0] - 2, var14[1] - 2, var14[2] - var14[0] + 4, var14[3] - var14[1] + 4, var7 ? -16711936 : -1);
                if (var7) {
                    var1.fill(var14[2] - 4, var14[3] - 4, var14[2] - 4 + 6, var14[3] - 4 + 6, -16711936);
                }
            }
        }
    }

    private int[] bounds(HudWidget var1) {
        float var2 = var1.effectiveScale();
        int var3 = var1.screenX(this.width) + Math.round(var1.editorBoundsX() * var2);
        int var4 = var1.screenY(this.height) + Math.round(var1.editorBoundsY() * var2);
        return new int[]{var3, var4, var3 + var1.scaledWidth(), var4 + var1.scaledHeight()};
    }

    private void drawSidebar(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
        int var5 = this.sidebarLeft();
        int var6 = this.sidebarWidth();
        int var7 = var5 + var6;
        var1.fill(var5, 0, var7, this.height, -535818224);
        var1.outline(var5, 0, var6, this.height, -2008791996);
        var1.text(this.font, "Nexora HUD", this.titleX(), 9, -1, true);
        HudDraw.icon(var1, EXIT, this.closeBoxX() + 2, 8, 12, 12);
        HudDraw.icon(var1, this.sidebarOnLeft ? RIGHT : LEFT, this.moveBoxX() + 2, 6, 12, 12);
        var1.fill(var5, 27, var7, 28, 1144666682);
        var1.fill(var5, 28, var7, 29, -1442511611);
        int var8 = this.viewportLeft();
        int var9 = this.viewportWidth();
        var1.fill(var8, 35, var8 + var9, 63, -870573028);
        var1.outline(var8, 35, var9, 28, 1715749956);
        this.scaleToggle.extractRenderState(var1, var2, var3, var4);
        byte var10 = 69;
        int var11 = this.height;
        var1.enableScissor(var8, var10, var8 + var9, var11);

        try {
            for (HudEditorScreen.Panel var13 : this.panels) {
                this.drawPanel(var1, var13, var2, var3, var4);
            }
        } finally {
            var1.disableScissor();
        }

        this.drawScrollbar(var1);
    }

    private void drawPanel(GuiGraphicsExtractor var1, HudEditorScreen.Panel var2, int var3, int var4, float var5) {
        int var7 = this.viewportLeft();
        int var8 = this.viewportWidth();
        int var9 = var2.top;
        int var10 = Math.round(var9 + var2.height);
        if (var10 >= 69 && var9 <= this.height) {
            boolean var11 = var2.widget.config().enabled;
            boolean var12 = var2.widget == this.selected;
            int var13 = -870573028;
            int var14 = 1715749956;
            if (var12) {
                var13 = var11 ? -584829916 : -583393248;
                var14 = var11 ? -11141240 : -48060;
            }

            var1.fill(var7, var9, var7 + var8, var10, var13);
            var1.outline(var7, var9, var8, var10 - var9, var14);
            byte var15 = 69;
            var1.enableScissor(var7, Math.max(var15, var9), var7 + var8, Math.min(this.height, var9 + 28));

            try {
                var2.toggle.extractRenderState(var1, var3, var4, var5);
                var2.expand.extractRenderState(var1, var3, var4, var5);
                int var6 = var7 + var8 - 32;
                String var16 = this.ellipsize(var2.widget.getDisplayName(), var6 - (var7 + 46));
                var1.text(this.font, var16, var7 + 46, var9 + 9, var11 ? -1 : -5592406, true);
            } finally {
                var1.disableScissor();
            }

            if (var2.progress > 0.0F && !var2.body.isEmpty()) {
                int var26 = Math.max(var15, var9 + 28);
                int var27 = Math.min(this.height, var10);
                if (var27 > var26) {
                    var1.enableScissor(var7, var26, var7 + var8, var27);

                    try {
                        for (AbstractWidget var18 : var2.body) {
                            var18.extractRenderState(var1, var3, var4, var5);
                        }
                    } finally {
                        var1.disableScissor();
                    }
                }
            }

            if (var12) {
                var1.outline(var7, var9, var8, var10 - var9, var14);
            }
        }
    }

    private String ellipsize(String var1, int var2) {
        if (this.font.width(var1) <= var2) {
            return var1;
        }

        String var3 = "...";
        return this.font.plainSubstrByWidth(var1, Math.max(0, var2 - this.font.width(var3))) + var3;
    }

    private void drawScrollbar(GuiGraphicsExtractor var1) {
        double var3 = this.contentHeight(false);
        int var2;
        if (!(var3 <= (var2 = this.viewportHeight())) && var2 > 0) {
            int var5 = this.scrollbarX();
            var1.fill(var5, 69, var5 + 2, this.height, 1430537284);
            int var6 = thumbHeight(var3, var2);
            int var7 = this.thumbY(var3, var2, var6);
            var1.fill(var5 - 1, var7, var5 + 3, var7 + var6, -5592406);
        }
    }

    private static int thumbHeight(double var0, int var2) {
        return (int)Math.max(18.0, (double)var2 * var2 / var0);
    }

    private int thumbY(double var1, int var3, int var4) {
        double var5 = Math.max(1.0, var1 - var3);
        return 69 + (int)Math.round((var3 - var4) * (this.smoothScroll / var5));
    }

    private void drawHandle(GuiGraphicsExtractor var1) {
        int var2 = Math.round(this.handleX() + this.handleBob());
        HudDraw.icon(var1, this.sidebarOnLeft ? HANDLE_LEFT : HANDLE_RIGHT, var2, this.handleY(), 22, 15);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
        if (var1.button() != 0 && var1.button() != 1) {
            return super.mouseClicked(var1, var2);
        }

        double var3 = var1.x();
        double var5 = var1.y();
        if ((!this.sidebarOpen || this.sliding) && inside(var3, var5, this.handleX(), this.handleY(), 22, 15)) {
            this.setSidebarOpen(!this.sidebarOpen);
            return true;
        }

        if (this.sidebarFullyOpen() && var3 >= this.sidebarLeft() && var3 < this.sidebarRight()) {
            if (inside(var3, var5, this.closeBoxX(), 6, 16, 16)) {
                this.setSidebarOpen(false);
                return true;
            }

            if (inside(var3, var5, this.moveBoxX(), 4, 16, 16)) {
                this.sidebarOnLeft = !this.sidebarOnLeft;
                HudConfig.get().editorSidebarOnLeft = this.sidebarOnLeft;
                return true;
            }

            if (var5 < 29.0) {
                return true;
            }

            int var8 = this.scrollbarX();
            double var9 = this.contentHeight(false);
            int var11 = this.viewportHeight();
            if (var9 > var11 && var3 >= var8 - 6 && var3 < var8 + 8 && var5 >= 69.0) {
                int var19 = thumbHeight(var9, var11);
                int var13 = this.thumbY(var9, var11, var19);
                this.draggingScrollbar = true;
                this.scrollbarGrab = var5 >= var13 && var5 < var13 + var19 ? var5 - var13 : var19 / 2.0;
                this.dragScrollbar(var5);
                return true;
            }
        }

        if (super.mouseClicked(var1, var2)) {
            return true;
        }

        if (this.sidebarFullyOpen() && var3 >= this.sidebarLeft() && var3 < this.sidebarRight()) {
            if (var5 >= 69.0) {
                for (HudEditorScreen.Panel var16 : this.panels) {
                    if (var5 >= var16.top && var5 < var16.top + var16.height) {
                        this.select(var16.widget);
                        if (var5 < var16.top + 28) {
                            this.setExpanded(var16, !var16.expanded);
                        } else {
                            this.focusPanel(var16);
                        }
                        break;
                    }
                }
            }

            return true;
        } else {
            List var7 = HudManager.getInstance().getWidgets();

            for (int var15 = var7.size() - 1; var15 >= 0; var15--) {
                HudWidget var17 = (HudWidget)var7.get(var15);
                if (var17.config().enabled) {
                    int[] var10 = this.bounds(var17);
                    boolean var18 = var3 >= var10[2] - 6 && var3 < var10[2] + 2 && var5 >= var10[3] - 6 && var5 < var10[3] + 2;
                    boolean var12 = var3 >= var10[0] - 2 && var3 < var10[2] + 2 && var5 >= var10[1] - 2 && var5 < var10[3] + 2;
                    if (var18 || var12) {
                        this.wasSelectedWithSidebarOpen = this.selected == var17 && this.sidebarOpen;
                        this.select(var17);
                        this.gestureWidget = var17;
                        this.resizing = var18;
                        this.resizeLeft = var10[0];
                        this.resizeTop = var10[1];
                        this.grabX = (int)var3 - var17.screenX(this.width);
                        this.grabY = (int)var5 - var17.screenY(this.height);
                        this.pressX = var3;
                        this.pressY = var5;
                        this.moved = false;
                        return true;
                    }
                }
            }

            this.selected = null;
            return true;
        }
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent var1, double var2, double var4) {
        if (this.draggingScrollbar) {
            this.dragScrollbar(var1.y());
            return true;
        }

        if (this.gestureWidget == null) {
            return super.mouseDragged(var1, var2, var4);
        }

        double var6 = var1.x();
        double var8 = var1.y();
        if (Math.abs(var6 - this.pressX) > 2.0 || Math.abs(var8 - this.pressY) > 2.0) {
            this.moved = true;
        }

        if (this.resizing) {
            this.resize(this.gestureWidget, var6, var8);
        } else {
            this.drag(this.gestureWidget, (int)var6 - this.grabX, (int)var8 - this.grabY);
        }

        return true;
    }

    private void dragScrollbar(double var1) {
        double var3 = this.contentHeight(false);
        int var5 = this.viewportHeight();
        int var6 = thumbHeight(var3, var5);
        double var7 = Math.max(1.0, var5 - var6);
        double var9 = (var1 - this.scrollbarGrab - 69.0) / var7;
        this.targetScroll = Glide.clamp(var9 * this.maxScroll(false), 0.0, this.maxScroll(true));
    }

    private void drag(HudWidget var1, int var2, int var3) {
        HudConfig.WidgetConfig var4 = var1.config();
        var4.posX = var1.posXFromScreenX(var2, this.width);
        var4.posY = var1.posYFromScreenY(var3, this.height);
        int[] var5 = this.bounds(var1);
        int var6 = 0;
        int var7 = 0;
        if (var5[0] < 0) {
            var6 = -var5[0];
        } else if (var5[2] > this.width) {
            var6 = this.width - var5[2];
        }

        if (var5[1] < 0) {
            var7 = -var5[1];
        } else if (var5[3] > this.height) {
            var7 = this.height - var5[3];
        }

        if (var6 != 0) {
            var4.posX = var1.posXFromScreenX(var1.screenX(this.width) + var6, this.width);
        }

        if (var7 != 0) {
            var4.posY = var1.posYFromScreenY(var1.screenY(this.height) + var7, this.height);
        }
    }

    private void resize(HudWidget var1, double var2, double var4) {
        double var6 = (var2 - this.resizeLeft) / Math.max(1, var1.editorBoundsWidth());
        double var8 = (var4 - this.resizeTop) / Math.max(1, var1.editorBoundsHeight());
        float var10 = HudWidget.configScaleFromEffectiveScale((float)Math.max(var6, var8));
        var10 = Mth.clamp(var10, 0.5F, 3.0F);
        var1.config().scale = Math.round(var10 * 10.0F) / 10.0F;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent var1) {
        boolean var2 = super.mouseReleased(var1);
        if (this.draggingScrollbar) {
            this.draggingScrollbar = false;
            return true;
        }

        if (this.gestureWidget != null) {
            HudWidget var3 = this.gestureWidget;
            this.gestureWidget = null;
            if (!this.moved) {
                if (this.wasSelectedWithSidebarOpen) {
                    this.setSidebarOpen(false);
                } else {
                    this.select(var3);
                    this.setSidebarOpen(true);
                    HudEditorScreen.Panel var4 = this.panelOf(var3);
                    if (var4 != null) {
                        this.focusPanel(var4);
                    }
                }
            }

            HudConfig.get().save();
            return true;
        } else {
            return var2;
        }
    }

    @Override
    public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
        if (this.sidebarVisible() && var1 >= this.sidebarLeft() && var1 < this.sidebarRight()) {
            this.targetScroll = Glide.clamp(this.targetScroll - var7 * 18.0, 0.0, this.maxScroll(true));
            return true;
        } else {
            return super.mouseScrolled(var1, var3, var5, var7);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent var1) {
        if (var1.key() == 41 && this.sidebarOpen) {
            this.setSidebarOpen(false);
            return true;
        } else {
            return super.keyPressed(var1);
        }
    }

    @Override
    public void onClose() {
        HudConfig var1 = HudConfig.get();
        var1.editorSidebarOnLeft = this.sidebarOnLeft;
        var1.editorExpandedWidgets = new LinkedHashSet<>(this.expandedIds);
        var1.save();
        this.minecraft.gui.setScreen(this.parent);
    }

    private static boolean inside(double var0, double var2, int var4, int var5, int var6, int var7) {
        return var0 >= var4 && var0 < var4 + var6 && var2 >= var5 && var2 < var5 + var7;
    }

    private static final class ChevronButton extends AbstractButton {
        private final BooleanSupplier expanded;
        private final Runnable action;

        ChevronButton(BooleanSupplier var1, Runnable var2) {
            super(0, 0, 16, 16, Component.literal("Expand"));
            this.expanded = var1;
            this.action = var2;
        }

        @Override
        public void onPress(InputWithModifiers var1) {
            this.action.run();
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
            HudDraw.icon(var1, this.expanded.getAsBoolean() ? HudEditorScreen.CHEVRON_UP : HudEditorScreen.CHEVRON, this.getX() + 4, this.getY() + 4, 8, 8);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput var1) {
            this.defaultButtonNarrationText(var1);
        }
    }

    private static final class IconToggle extends AbstractButton {
        private final BooleanSupplier state;
        private final Runnable action;

        IconToggle(BooleanSupplier var1, Runnable var2) {
            super(0, 0, 30, 16, Component.literal("Enabled"));
            this.state = var1;
            this.action = var2;
        }

        @Override
        public void onPress(InputWithModifiers var1) {
            this.action.run();
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
            boolean var5 = this.isHoveredOrFocused();
            Identifier var6 = this.state.getAsBoolean()
                ? (var5 ? HudEditorScreen.TOGGLE_ON_HOVER : HudEditorScreen.TOGGLE_ON)
                : (var5 ? HudEditorScreen.TOGGLE_OFF_HOVER : HudEditorScreen.TOGGLE_OFF);
            HudDraw.icon(var1, var6, this.getX(), this.getY(), 30, 16);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput var1) {
            this.defaultButtonNarrationText(var1);
        }
    }

    private static final class LabelledToggle extends AbstractButton {
        private final Supplier<String> label;
        private final BooleanSupplier state;
        private final Runnable action;

        LabelledToggle(Supplier<String> var1, BooleanSupplier var2, Runnable var3) {
            super(0, 0, 100, 20, Component.literal((String)var1.get()));
            this.label = var1;
            this.state = var2;
            this.action = var3;
        }

        void refresh() {
            String var1 = this.label.get();
            if (!var1.equals(this.getMessage().getString())) {
                this.setMessage(Component.literal(var1));
            }
        }

        @Override
        public void onPress(InputWithModifiers var1) {
            this.action.run();
            this.refresh();
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
            Font var5 = Minecraft.getInstance().font;
            int var6 = this.getX();
            int var7 = this.getY();
            int var8 = this.getWidth();
            int var9 = this.getHeight();
            var1.fill(var6, var7, var6 + var8, var7 + var9, this.isHovered() ? -1439682512 : -1440735200);
            var1.outline(var6, var7, var8, var9, -16777216);
            boolean var10 = this.state.getAsBoolean();
            Identifier var11 = var10
                ? (this.isHoveredOrFocused() ? HudEditorScreen.TOGGLE_ON_HOVER : HudEditorScreen.TOGGLE_ON)
                : (this.isHoveredOrFocused() ? HudEditorScreen.TOGGLE_OFF_HOVER : HudEditorScreen.TOGGLE_OFF);
            int var12 = var6 + var8 - 8 - 30;
            HudDraw.icon(var1, var11, var12, var7 + (var9 - 16) / 2, 30, 16);
            String var13 = this.getMessage().getString();
            int var14 = var12 - 4 - (var6 + 8);
            if (var5.width(var13) > var14) {
                var13 = var5.plainSubstrByWidth(var13, Math.max(0, var14 - var5.width("..."))) + "...";
            }

            var1.text(var5, var13, var6 + 8, var7 + (var9 - 8) / 2, this.active ? -1 : -5592406, true);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput var1) {
            this.defaultButtonNarrationText(var1);
        }
    }

    private static final class LiveButton extends AbstractButton {
        private final Supplier<String> label;
        private final Runnable action;
        private final Button look;

        LiveButton(Supplier<String> var1, Runnable var2) {
            super(0, 0, 100, 20, Component.literal((String)var1.get()));
            this.label = var1;
            this.action = var2;
            this.look = Button.builder(Component.literal((String)var1.get()), var0 -> {}).bounds(0, 0, 100, 20).build();
        }

        void refresh() {
            String var1 = this.label.get();
            if (!var1.equals(this.getMessage().getString())) {
                this.setMessage(Component.literal(var1));
            }
        }

        @Override
        public void onPress(InputWithModifiers var1) {
            this.action.run();
            this.refresh();
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
            this.look.setRectangle(this.getWidth(), this.getHeight(), this.getX(), this.getY());
            this.look.setMessage(this.getMessage());
            this.look.active = this.active;
            this.look.setFocused(this.isFocused());
            this.look.visible = true;
            this.look.extractRenderState(var1, this.isHovered() ? var2 : -1, this.isHovered() ? var3 : -1, var4);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput var1) {
            this.defaultButtonNarrationText(var1);
        }
    }

    private static final class Panel {
        final HudWidget widget;
        final List<AbstractWidget> body = new ArrayList<>();
        boolean expanded;
        float progress;
        HudEditorScreen.IconToggle toggle;
        HudEditorScreen.ChevronButton expand;
        int top;
        float height = 28.0F;

        Panel(HudWidget var1, boolean var2) {
            this.widget = var1;
            this.expanded = var2;
            this.progress = var2 ? 1.0F : 0.0F;
        }

        float expandedHeight() {
            return 36 + this.body.size() * 24;
        }

        float targetHeight() {
            return this.expanded ? this.expandedHeight() : 28.0F;
        }

        float currentHeight() {
            return Mth.lerp(this.progress, 28.0F, this.expandedHeight());
        }
    }

    private final class ValueSlider extends AbstractSliderButton {
        private final HudWidget widget;
        private final double min;
        private final double max;
        private final double step;
        private final DoubleConsumer setter;
        private final DoubleFunction<String> label;
        final HudEditorScreen this$0;

        ValueSlider(
            HudEditorScreen nullx,
            HudEditorScreen nullxx,
            HudWidget nullxxx,
            double nullxxxx,
            double nullxxxxx,
            double nullxxxxxx,
            DoubleSupplier nullxxxxxxx,
            DoubleConsumer nullxxxxxxxx,
            DoubleFunction<String> nullxxxxxxxxx
        ) {
            HudEditorScreen var14 = nullxx;
            Objects.requireNonNull(var14);
            this.this$0 = var14;
            Objects.requireNonNull(nullx);
            super(0, 0, 100, 20, Component.empty(), (Mth.clamp(nullxxxxxxx.getAsDouble(), nullxxxx, nullxxxxx) - nullxxxx) / (nullxxxxx - nullxxxx));
            this.widget = nullxxx;
            this.min = nullxxxx;
            this.max = nullxxxxx;
            this.step = nullxxxxxx;
            this.setter = nullxxxxxxxx;
            this.label = nullxxxxxxxxx;
            this.updateMessage();
        }

        private double current() {
            double var1 = this.min + this.value * (this.max - this.min);
            double var3 = this.min + Math.round((var1 - this.min) / this.step) * this.step;
            return Mth.clamp(Math.round(var3 * 1000.0) / 1000.0, this.min, this.max);
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.literal(this.label.apply(this.current())));
        }

        @Override
        protected void applyValue() {
            this.this$0.select(this.widget);
            this.setter.accept(this.current());
        }

        @Override
        public void onClick(MouseButtonEvent var1, boolean var2) {
            this.this$0.select(this.widget);
            super.onClick(var1, var2);
        }

        @Override
        public void onRelease(MouseButtonEvent var1) {
            super.onRelease(var1);
            HudConfig.get().save();
        }
    }
}
