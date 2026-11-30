package com.vcraft.reborn.client.advancements.screens;

import com.google.common.collect.Maps;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.vcraft.reborn.client.advancements.ReloadedWidgetType;
import com.vcraft.reborn.client.advancements.TabPlacement;
import com.vcraft.reborn.client.advancements.config.Configuration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class AdvancementReloadedTab {
    private static final double MIN_ZOOM = 0.5;
    private static final double MAX_ZOOM = 3.0;
    private static final double ZOOM_STEP = 1.5;
    private final Minecraft client;
    private final AdvancementReloadedScreen screen;
    private final AdvancementNode root;
    private final DisplayInfo display;
    private final ItemStack icon;
    private final Component title;
    private final AdvancementReloadedWidget rootWidget;
    private final Map<AdvancementHolder, AdvancementReloadedWidget> widgets = Maps.newLinkedHashMap();
    private boolean doesAnyWidgetMatchSearch = true;
    private TabPlacement tabPlacement;
    private int index;
    private double originX;
    private double originY;
    private int minPanX = Integer.MAX_VALUE;
    private int minPanY = Integer.MAX_VALUE;
    private int maxPanX = Integer.MIN_VALUE;
    private int maxPanY = Integer.MIN_VALUE;
    private double zoom = 1.0;
    private boolean initialized;
    private int tab_x;
    private int tab_y;
    private final RenderPipeline renderTypeGui = RenderPipelines.GUI_TEXTURED;

    public AdvancementReloadedTab(Minecraft var1, AdvancementReloadedScreen var2, TabPlacement var3, int var4, AdvancementNode var5, DisplayInfo var6) {
        this.client = var1;
        this.screen = var2;
        this.tabPlacement = var3;
        this.index = var4;
        this.root = var5;
        this.display = var6;
        this.icon = var6.icon().create();
        this.title = var6.title();
        this.rootWidget = new AdvancementReloadedWidget(this, var1, var5, var6);
        this.addWidget(this.rootWidget, var5.holder());
    }

    public TabPlacement getTabPlacement() {
        return this.tabPlacement;
    }

    public int getIndex() {
        return this.index;
    }

    public AdvancementNode getRoot() {
        return this.root;
    }

    public Component getTitle() {
        return this.title;
    }

    public List<FormattedCharSequence> getProgressTooltip() {
        int var1 = this.getAdvancementCount();
        int var2 = this.getCompletedAdvancementCount();
        int var3 = var1 - var2;
        int var4 = var1 == 0 ? 0 : Mth.floor(var2 * 100.0F / var1);
        return List.of(
            this.title.getVisualOrderText(),
            Component.literal("Completed: " + var2 + "/" + var1 + " (" + var4 + "%)").withStyle(ChatFormatting.GREEN).getVisualOrderText(),
            Component.literal("Remaining: " + var3).withStyle(ChatFormatting.GRAY).getVisualOrderText(),
            Component.literal("Total advancements: " + var1).withStyle(ChatFormatting.GRAY).getVisualOrderText()
        );
    }

    private int getAdvancementCount() {
        return this.widgets.size();
    }

    private int getCompletedAdvancementCount() {
        int var1 = 0;

        for (AdvancementReloadedWidget var3 : this.widgets.values()) {
            if (var3.getProgress() != null && var3.getProgress().isDone()) {
                var1++;
            }
        }

        return var1;
    }

    public String getDisplayName() {
        return this.getRoot().advancement().name().orElse(Component.literal(this.getRoot().toString())).getString();
    }

    public DisplayInfo getDisplay() {
        return this.display;
    }

    public void setPos(int var1, int var2) {
        this.tab_x = var1 + this.tabPlacement.getTabX(this.index);
        this.tab_y = var2 + this.tabPlacement.getTabY(this.index);
    }

    public void setAbsolutePos(int var1, int var2) {
        this.tab_x = var1;
        this.tab_y = var2;
    }

    public void setIndex(int var1) {
        this.index = var1;
    }

    public void setTabPlacement(TabPlacement var1) {
        this.tabPlacement = var1;
    }

    public void drawBackground(GuiGraphicsExtractor var1, boolean var2) {
        this.drawBackground(var1, var2, 1.0F);
    }

    public void drawBackground(GuiGraphicsExtractor var1, boolean var2, float var3) {
        ReloadedWidgetType var4 = var2 ? ReloadedWidgetType.OBTAINED : ReloadedWidgetType.UNOBTAINED;
        var1.blitSprite(
            this.renderTypeGui,
            var4.frameSprite(AdvancementType.TASK, !this.isAnyWidgetMatchSearch()),
            this.tab_x,
            this.tab_y,
            this.tabPlacement.getWidth(),
            this.tabPlacement.getHeight(),
            var3
        );
    }

    public void drawIcon(GuiGraphicsExtractor var1) {
        var1.fakeItem(this.icon, this.tab_x + this.tabPlacement.getTopMargin(), this.tab_y + this.tabPlacement.getLeftMargin());
    }

    public int getWidth() {
        return this.screen.width;
    }

    public int getHeight() {
        return this.screen.height - Configuration.headerHeight - Configuration.footerHeight - 2;
    }

    public boolean isAnyWidgetMatchSearch() {
        return this.doesAnyWidgetMatchSearch;
    }

    public void updateDoesWidgetMatchSearch() {
        for (AdvancementReloadedWidget var2 : this.widgets.values()) {
            if (var2.isSearchQueryMatched()) {
                this.doesAnyWidgetMatchSearch = true;
                return;
            }
        }

        this.doesAnyWidgetMatchSearch = false;
    }

    public void render(GuiGraphicsExtractor var1, int var2, int var3) {
        this.initializeOrigin();
        var1.pose().pushMatrix();
        var1.pose().translate(var2, var3);
        var1.pose().scale((float)this.zoom, (float)this.zoom);
        int var4 = Mth.floor(this.originX);
        int var5 = Mth.floor(this.originY);
        this.rootWidget.renderLines(var1, var4, var5, true);
        this.rootWidget.renderLines(var1, var4, var5, false);
        this.rootWidget.renderWidgets(var1, var4, var5);
        var1.pose().popMatrix();
    }

    public void drawWidgetTooltip(GuiGraphicsExtractor var1, int var2, int var3, int var4, int var5) {
        this.initializeOrigin();
        int var6 = Mth.floor(this.originX);
        int var7 = Mth.floor(this.originY);
        if (var2 > 0 && var2 < this.getWidth() && var3 > 0 && var3 < this.getHeight()) {
            int var8 = Mth.floor(var2 / this.zoom);
            int var9 = Mth.floor(var3 / this.zoom);

            for (AdvancementReloadedWidget var11 : this.widgets.values()) {
                if (var11.shouldRender(var6, var7, var8, var9)) {
                    int var12 = Mth.floor((var6 + var11.getX()) * this.zoom);
                    int var13 = Mth.floor((var7 + var11.getY()) * this.zoom);
                    var11.drawTooltipAt(var1, var12, var13, var4, var5);
                    break;
                }
            }
        }
    }

    public boolean isClickOnTab(int var1, int var2, double var3, double var5) {
        return var3 > this.tab_x && var3 < this.tab_x + this.tabPlacement.getWidth() && var5 > this.tab_y && var5 < this.tab_y + this.tabPlacement.getHeight();
    }

    @Nullable
    public AdvancementReloadedWidget clickOnWidget(int var1, int var2, double var3, double var5) {
        this.initializeOrigin();
        int var7 = Mth.floor(this.originX);
        int var8 = Mth.floor(this.originY);
        if (!(var3 < var1) && !(var3 > var1 + this.getWidth()) && !(var5 < var2) && !(var5 > var2 + this.getHeight())) {
            double var9 = (var3 - var1) / this.zoom;
            double var11 = (var5 - var2) / this.zoom;

            for (AdvancementReloadedWidget var14 : this.widgets.values()) {
                if (var14.isMouseOn(var7, var8, var9, var11) && var14.shouldRender(var7, var8, (int)var9, (int)var11)) {
                    return var14;
                }
            }

            return null;
        } else {
            return null;
        }
    }

    @Nullable
    public static AdvancementReloadedTab create(Minecraft var0, AdvancementReloadedScreen var1, int var2, AdvancementNode var3) {
        Optional var4 = var3.advancement().display();
        return var4.isEmpty() ? null : new AdvancementReloadedTab(var0, var1, TabPlacement.ABOVE, var2, var3, (DisplayInfo)var4.get());
    }

    public void move(double var1, double var3) {
        this.initializeOrigin();
        this.originX = this.originX + var1 / this.zoom;
        this.originY = this.originY + var3 / this.zoom;
    }

    public void zoom(double var1, double var3, double var5, int var7, int var8) {
        this.initializeOrigin();
        if (var1 != 0.0) {
            double var9 = this.zoom;
            double var11 = Mth.clamp(var9 * Math.pow(1.5, var1), 0.5, 3.0);
            if (!(Math.abs(var11 - var9) < 1.0E-4)) {
                double var13 = var3 - var7;
                double var15 = var5 - var8;
                double var17 = var13 / var9 - this.originX;
                double var19 = var15 / var9 - this.originY;
                this.zoom = var11;
                this.originX = var13 / var11 - var17;
                this.originY = var15 / var11 - var19;
            }
        }
    }

    public double getOriginX() {
        this.initializeOrigin();
        return this.originX;
    }

    public double getOriginY() {
        this.initializeOrigin();
        return this.originY;
    }

    public double getZoom() {
        return this.zoom;
    }

    public void setView(double var1, double var3, double var5) {
        this.originX = var1;
        this.originY = var3;
        this.zoom = Mth.clamp(var5, 0.5, 3.0);
        this.initialized = true;
    }

    private void initializeOrigin() {
        if (!this.initialized) {
            this.originX = this.getWidth() / 2 - (this.maxPanX + this.minPanX) / 2;
            this.originY = this.screen.height / 2 - Configuration.headerHeight - 1 - (this.maxPanY + this.minPanY) / 2;
            this.initialized = true;
        }
    }

    public void addAdvancement(AdvancementNode var1) {
        Optional var2 = var1.advancement().display();
        if (var2.isPresent()) {
            AdvancementReloadedWidget var3 = new AdvancementReloadedWidget(this, this.client, var1, (DisplayInfo)var2.get());
            this.addWidget(var3, var1.holder());
        }
    }

    private void addWidget(AdvancementReloadedWidget var1, AdvancementHolder var2) {
        this.widgets.put(var2, var1);
        int var3 = var1.getX();
        int var4 = var3 + 28;
        int var5 = var1.getY();
        int var6 = var5 + 27;
        this.minPanX = Math.min(this.minPanX, var3);
        this.maxPanX = Math.max(this.maxPanX, var4);
        this.minPanY = Math.min(this.minPanY, var5);
        this.maxPanY = Math.max(this.maxPanY, var6);

        for (AdvancementReloadedWidget var8 : this.widgets.values()) {
            var8.addToTree();
        }
    }

    @Nullable
    public AdvancementReloadedWidget getWidget(AdvancementHolder var1) {
        return this.widgets.get(var1);
    }

    public AdvancementReloadedScreen getScreen() {
        return this.screen;
    }
}
