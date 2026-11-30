package com.vcraft.reborn.client.performance.ui;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.vcraft.reborn.client.hud.manager.HudKeybindings;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.performance.Keybindings;
import com.vcraft.reborn.client.performance.config.Category;
import com.vcraft.reborn.client.performance.config.OptionEntry;
import com.vcraft.reborn.client.performance.config.Options;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class ConfigScreen extends Screen {
    private static final int SCROLL_STEP = 32;
    private static final double SCROLL_SHARPNESS = 16.0;
    private static final int TOOLTIP_WIDTH = 220;
    private static final int SEARCH_HEIGHT = 18;
    private final Screen parent;
    private final Config config = Config.get();
    private final Options options = new Options(this.config);
    private final List<ConfigScreen.Row> rows = new ArrayList<>();
    private EditBox searchBox;
    private String query = "";
    private Category category;
    private int scrollTarget;
    private double scrollShown;
    private int appliedOffset;
    private long lastFrameNanos;
    private OptionEntry.KeybindTarget awaiting = OptionEntry.KeybindTarget.NONE;

    private ConfigScreen(Screen var1) {
        super(Component.literal("Nexora Settings"));
        this.parent = var1;
        this.category = Category.byName(this.config.lastConfigCategory);
        this.scrollTarget = Math.max(0, this.config.lastConfigScrollOffset);
        this.scrollShown = this.scrollTarget;
        this.appliedOffset = this.scrollTarget;
    }

    public static Screen createScreen(Screen var0) {
        return new ConfigScreen(var0);
    }

    private ScreenLayout layout() {
        return new ScreenLayout(this.width, this.height);
    }

    private Clip rowsClip(ScreenLayout var1) {
        return new Clip(var1.rowX(), var1.rowsStartY(), var1.rowX() + var1.rowWidth(), var1.panelBottom() - 4);
    }

    private List<OptionEntry> entriesOf(Category var1) {
        return var1 == Category.SETTINGS ? this.options.settingsEntries(this.awaiting) : this.options.entriesFor(var1);
    }

    private boolean searching() {
        return !this.query.isBlank();
    }

    private List<ConfigScreen.Listed> listed() {
        ArrayList var1 = new ArrayList();
        if (!this.searching()) {
            for (OptionEntry var11 : this.entriesOf(this.category)) {
                var1.add(new ConfigScreen.Listed(var11, this.category));
            }

            return var1;
        } else {
            String var2 = this.query.strip().toLowerCase(Locale.ROOT);

            for (Category var6 : Category.values()) {
                for (OptionEntry var8 : this.entriesOf(var6)) {
                    String var9 = var8.summary().get();
                    if (var8.title().toLowerCase(Locale.ROOT).contains(var2) || var9 != null && var9.toLowerCase(Locale.ROOT).contains(var2)) {
                        var1.add(new ConfigScreen.Listed(var8, var6));
                    }
                }
            }

            return var1;
        }
    }

    private int searchWidth(ScreenLayout var1) {
        return Math.max(90, Math.min(160, var1.rightWidth() / 3));
    }

    private void onSearchChanged(String var1) {
        if (!var1.equals(this.query)) {
            this.query = var1;
            this.scrollTarget = 0;
            this.scrollShown = 0.0;
            this.appliedOffset = 0;
            this.rebuildWidgets();
            this.setFocused(this.searchBox);
        }
    }

    @Override
    protected void init() {
        ScreenLayout var1 = this.layout();
        Clip var2 = this.rowsClip(var1);
        this.rows.clear();
        this.addRenderableWidget(new FlatButton(var1.rightX() + var1.rightWidth() - 26, 35, 18, 18, Component.literal("x"), this::onClose, false, false));
        int var3 = this.searchWidth(var1);
        int var4 = var1.rightX() + var1.rightWidth() - 26 - 8 - var3;
        if (this.searchBox == null) {
            this.searchBox = new EditBox(this.font, var4, 35, var3, 18, Component.literal("Search settings"));
            this.searchBox.setHint(Component.literal("Search settings..."));
            this.searchBox.setMaxLength(40);
            this.searchBox.setResponder(this::onSearchChanged);
        } else {
            this.searchBox.setX(var4);
            this.searchBox.setY(35);
            this.searchBox.setWidth(var3);
        }

        this.addRenderableWidget(this.searchBox);
        byte var5 = 76;

        for (Category var9 : Category.values()) {
            this.addRenderableWidget(
                new FlatButton(
                    var1.contentX() + 10,
                    var5,
                    var1.sidebarWidth() - 20,
                    18,
                    Component.literal(var9.title()),
                    () -> this.selectCategory(var9),
                    true,
                    !this.searching() && var9 == this.category
                )
            );
            var5 += 20;
        }

        List var15 = this.listed();
        this.clampScroll(var15.size(), var2);
        int var16 = var1.rightX() + var1.rightWidth() - 12 - 10 - var1.optionButtonWidth();

        for (int var17 = 0; var17 < var15.size(); var17++) {
            OptionEntry var18 = ((ConfigScreen.Listed)var15.get(var17)).entry();
            int var10 = this.rowTop(var1, var17);

            AbstractWidget var11 = switch (var18.controlType()) {
                case ACTION -> {
                    FlatButton var20 = new FlatButton(
                            var16,
                            var10 + 11,
                            var1.optionButtonWidth(),
                            18,
                            Component.literal(var18.buttonLabel().get()),
                            () -> this.runAction(var18),
                            true,
                            var18.highlighted().getAsBoolean()
                        )
                        .setClip(var2);
                    var20.active = var18.buttonEnabled().getAsBoolean();
                    yield var20;
                }
                case TOGGLE -> {
                    int var19 = var16 + var1.optionButtonWidth() - 30;
                    int var13 = var10 + 12;
                    ToggleIconButton var14 = new ToggleIconButton(var19, var13, () -> this.runToggle(var18), var18.toggleState()).setClip(var2);
                    var14.active = var18.buttonEnabled().getAsBoolean();
                    yield var14;
                }
                case SLIDER -> {
                    Slider var12 = new Slider(
                            var16, var10 + 10, var1.optionButtonWidth(), 20, var18.buttonLabel(), var18.sliderValue(), var18.sliderAction(), this.config::save
                        )
                        .setClip(var2);
                    var12.active = var18.buttonEnabled().getAsBoolean();
                    yield var12;
                }
            };
            this.rows.add(new ConfigScreen.Row(var18, ((ConfigScreen.Listed)var15.get(var17)).from(), this.addRenderableWidget(var11), var11.getY() - var10));
        }
    }

    private int rowTop(ScreenLayout var1, int var2) {
        return var1.rowsStartY() + var2 * 45 - this.appliedOffset;
    }

    private void selectCategory(Category var1) {
        this.category = var1;
        this.awaiting = OptionEntry.KeybindTarget.NONE;
        if (this.searchBox != null && this.searching()) {
            this.query = "";
            this.searchBox.setValue("");
        }

        this.scrollTarget = 0;
        this.scrollShown = 0.0;
        this.appliedOffset = 0;
        this.rebuildWidgets();
    }

    private void runAction(OptionEntry var1) {
        if (var1.isKeybind()) {
            this.awaiting = var1.keybindTarget();
        } else {
            var1.action().run();
            this.config.save();
        }

        this.rebuildWidgets();
    }

    private void runToggle(OptionEntry var1) {
        var1.action().run();
        this.config.save();
        this.rebuildWidgets();
    }

    private int maxScroll(int var1, Clip var2) {
        int var3 = var1 * 40 + Math.max(0, var1 - 1) * 5;
        return Math.max(0, var3 - (var2.bottom() - var2.top()));
    }

    private void clampScroll(int var1, Clip var2) {
        int var3 = this.maxScroll(var1, var2);
        this.scrollTarget = Math.max(0, Math.min(var3, this.scrollTarget));
        if (this.scrollShown > var3) {
            this.scrollShown = var3;
            this.appliedOffset = (int)Math.round(this.scrollShown);
        }
    }

    @Override
    public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
        Clip var9 = this.rowsClip(this.layout());
        if (!var9.contains(var1, var3)) {
            return super.mouseScrolled(var1, var3, var5, var7);
        }

        this.scrollTarget = this.scrollTarget - (int)Math.round(var7 * 32.0);
        this.clampScroll(this.rows.size(), var9);
        return true;
    }

    private void animateScroll() {
        long var1 = System.nanoTime();
        double var3 = this.lastFrameNanos == 0L ? 0.0 : Math.min(0.05, (var1 - this.lastFrameNanos) / 1.0E9);
        this.lastFrameNanos = var1;
        double var5 = this.scrollTarget - this.scrollShown;
        this.scrollShown = Math.abs(var5) < 0.1 ? this.scrollTarget : (this.scrollShown = this.scrollShown + var5 * (1.0 - Math.exp(-16.0 * var3)));
        int var7 = (int)Math.round(this.scrollShown);
        if (var7 != this.appliedOffset) {
            this.appliedOffset = var7;
            ScreenLayout var8 = this.layout();

            for (int var9 = 0; var9 < this.rows.size(); var9++) {
                ConfigScreen.Row var10 = this.rows.get(var9);
                var10.control().setY(this.rowTop(var8, var9) + var10.controlOffsetY());
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
        if (super.mouseClicked(var1, var2)) {
            return true;
        } else if (var1.button() != 1) {
            return false;
        } else {
            int var4 = this.rowAt(var1.x(), var1.y());
            OptionEntry var3;
            if (var4 >= 0 && (var3 = this.rows.get(var4).entry()).controlType() == OptionEntry.ControlType.TOGGLE && var3.buttonEnabled().getAsBoolean()) {
                this.runToggle(var3);
                return true;
            } else {
                return false;
            }
        }
    }

    private int rowAt(double var1, double var3) {
        ScreenLayout var5 = this.layout();
        if (!this.rowsClip(var5).contains(var1, var3)) {
            return -1;
        }

        for (int var6 = 0; var6 < this.rows.size(); var6++) {
            int var7 = this.rowTop(var5, var6);
            if (var3 >= var7 && var3 < var7 + 40) {
                return var6;
            }
        }

        return -1;
    }

    @Override
    public boolean keyPressed(KeyEvent var1) {
        if (this.awaiting == OptionEntry.KeybindTarget.NONE) {
            if (var1.isEscape() && this.searching()) {
                this.searchBox.setValue("");
                return true;
            } else {
                return super.keyPressed(var1);
            }
        } else {
            if (!var1.isEscape()) {
                Key var2 = var1.key() != 42 && var1.key() != 76 ? InputConstants.getKey(var1) : InputConstants.UNKNOWN;
                if (this.awaiting == OptionEntry.KeybindTarget.OPEN_CONFIG) {
                    Keybindings.setOpenConfigKey(var2);
                } else {
                    HudKeybindings.setOpenEditorKey(var2);
                }
            }

            this.awaiting = OptionEntry.KeybindTarget.NONE;
            this.rebuildWidgets();
            return true;
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
        var1.fill(0, 0, this.width, this.height, 1711276032);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
        this.animateScroll();
        ScreenLayout var5 = this.layout();
        Clip var6 = this.rowsClip(var5);
        Ui.joinedPanel(var1, var5);
        var1.text(this.font, "Nexora", var5.contentX() + 12, 38, -1, false);
        var1.text(this.font, "Settings", var5.contentX() + 12, 50, -5592406, false);
        String var7 = Ui.fitText(this.font, this.options.statusText(), var5.sidebarWidth() - 24);
        int var8 = this.options.isCustomPreset() ? -11141240 : (this.options.lowMode() ? -8532225 : -11930);
        var1.text(this.font, var7, var5.contentX() + (var5.sidebarWidth() - this.font.width(var7)) / 2, var5.panelBottom() - 36, var8, false);
        String var9 = this.searching()
            ? (this.rows.isEmpty() ? "No results" : this.rows.size() + (this.rows.size() == 1 ? " result" : " results"))
            : this.category.title();
        var1.text(this.font, Ui.fitText(this.font, var9, var5.rightWidth() - 42 - this.searchWidth(var5) - 8), var5.rightX() + 12, 41, -1, false);
        var6.render(var1, () -> this.drawRows(var1, var5, var6));
        if (this.searching() && this.rows.isEmpty()) {
            String var10 = Ui.fitText(this.font, "No settings match \"" + this.query.strip() + "\"", var5.rowWidth());
            var1.text(this.font, var10, var5.rowX() + (var5.rowWidth() - this.font.width(var10)) / 2, var5.rowsStartY() + 20, -5592406, false);
        }

        super.extractRenderState(var1, var2, var3, var4);
        int var14 = this.rowAt(var2, var3);
        if (var14 >= 0) {
            String var11 = this.rows.get(var14).entry().summary().get();
            if (this.searching()) {
                String var12 = this.rows.get(var14).from().title();
                var11 = var11 != null && !var11.isEmpty() ? var12 + ": " + var11 : var12;
            }

            if (var11 != null && !var11.isEmpty()) {
                var1.setTooltipForNextFrame(this.font, this.font.split(Component.literal(var11), 220), var2, var3);
            }
        }
    }

    private void drawRows(GuiGraphicsExtractor var1, ScreenLayout var2, Clip var3) {
        int var4 = var2.optionButtonWidth();

        for (int var5 = 0; var5 < this.rows.size(); var5++) {
            int var6 = this.rowTop(var2, var5);
            if (var3.intersects(var2.rowX(), var6, var2.rowWidth(), 40)) {
                OptionEntry var7 = this.rows.get(var5).entry();
                Ui.card(var1, var2.rowX(), var6, var2.rowWidth(), 40, var7.highlighted().getAsBoolean());
                int var8 = var2.rowWidth() - var4 - 30;
                if (var7.controlType() == OptionEntry.ControlType.TOGGLE) {
                    var8 += var4 - 30;
                }

                String var9 = Ui.fitText(this.font, var7.title(), var8);
                int var10 = var2.rowX() + 10;
                var1.text(this.font, var9, var10, var6 + 15, -1, false);
                if (this.searching()) {
                    String var11 = "  " + this.rows.get(var5).from().title();
                    if (this.font.width(var9) + this.font.width(var11) <= var8) {
                        var1.text(this.font, var11, var10 + this.font.width(var9), var6 + 15, -5592406, false);
                    }
                }
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        this.config.lastConfigCategory = this.category.name();
        this.config.lastConfigScrollOffset = this.scrollTarget;
        this.config.save();
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    private record Listed(OptionEntry entry, Category from) {
    }

    private record Row(OptionEntry entry, Category from, AbstractWidget control, int controlOffsetY) {
    }
}
