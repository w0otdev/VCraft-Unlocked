package com.vcraft.reborn.client.advancements.screens;

import com.google.common.collect.Lists;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.vcraft.reborn.client.advancements.ReloadedCriterionProgress;
import com.vcraft.reborn.client.advancements.ReloadedWidgetType;
import com.vcraft.reborn.client.advancements.config.Configuration;
import com.vcraft.reborn.client.advancements.utils.TextUtils;
import com.vcraft.reborn.client.advancements.utils.Utils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class AdvancementReloadedWidget {
    private static final Identifier TITLE_BOX_TEXTURE = Identifier.withDefaultNamespace("advancements/title_box");
    private static final int[] SPLIT_OFFSET_CANDIDATES = new int[]{0, 10, -10, 25, -25};
    private final AdvancementReloadedTab tab;
    private final AdvancementNode advancement;
    private final DisplayInfo display;
    private final FormattedCharSequence title;
    private final int width;
    private final List<FormattedCharSequence> description;
    private final Minecraft client;
    @Nullable
    private AdvancementReloadedWidget parent;
    private final List<AdvancementReloadedWidget> children = Lists.newArrayList();
    @Nullable
    private AdvancementProgress progress;
    private List<ReloadedCriterionProgress> steps;
    private final int x;
    private final int y;
    private final RenderPipeline renderTypeGui = RenderPipelines.GUI_TEXTURED;

    public AdvancementReloadedWidget(AdvancementReloadedTab var1, Minecraft var2, AdvancementNode var3, DisplayInfo var4) {
        this.tab = var1;
        this.advancement = var3;
        this.display = var4;
        this.client = var2;
        this.title = Language.getInstance().getVisualOrder(var2.font.substrByWidth(var4.title(), 163));
        this.x = Mth.floor(var3.x() * 28.0F);
        this.y = Mth.floor(var3.y() * 27.0F);
        int var5 = this.getProgressWidth();
        int var6 = 29 + var2.font.width(this.title) + var5;
        this.description = Language.getInstance()
            .getVisualOrder(
                this.wrapDescription(ComponentUtils.mergeStyles(var4.description().copy(), Style.EMPTY.withColor(var4.type().getChatColor())), var6)
            );

        for (FormattedCharSequence var8 : this.description) {
            var6 = Math.max(var6, var2.font.width(var8));
        }

        if (this.progress != null) {
            this.setSteps(this.progress);
        }

        this.width = var6 + 3 + 5;
    }

    private int getProgressWidth() {
        int var1 = this.advancement.advancement().requirements().size();
        if (var1 <= 1) {
            return 0;
        }

        byte var2 = 8;
        MutableComponent var3 = Component.translatable("advancements.progress", var1, var1);
        return this.client.font.width(var3) + 8;
    }

    private static float getMaxWidth(StringSplitter var0, List<FormattedText> var1) {
        return (float)var1.stream().mapToDouble(var1x -> var0.stringWidth(var1x)).max().orElse(0.0);
    }

    private List<FormattedText> wrapDescription(Component var1, int var2) {
        StringSplitter var3 = this.client.font.getSplitter();
        List var4 = null;
        float var5 = Float.MAX_VALUE;

        for (int var9 : SPLIT_OFFSET_CANDIDATES) {
            List var10 = var3.splitLines(var1, var2 - var9, Style.EMPTY);
            float var11 = Math.abs(getMaxWidth(var3, var10) - var2);
            if (var11 <= 10.0F) {
                return var10;
            }

            if (var11 < var5) {
                var5 = var11;
                var4 = var10;
            }
        }

        return var4;
    }

    @Nullable
    private AdvancementReloadedWidget getParent(AdvancementNode var1) {
        while ((var1 = var1.parent()) != null && var1.advancement().display().isEmpty()) {
        }

        if (var1 != null && var1.advancement().display().isPresent()) {
            return this.tab.getWidget(var1.holder());
        }

        Utils.LOGGER.warn("advancement parent cannot be retrieved from the advancement: " + var1);
        return null;
    }

    public Advancement getAdvancement() {
        return this.advancement.advancement();
    }

    public Identifier getAdvancementId() {
        return this.advancement.holder().id();
    }

    public AdvancementProgress getProgress() {
        return this.progress;
    }

    public List<ReloadedCriterionProgress> getSteps() {
        return this.steps == null ? Collections.emptyList() : this.steps;
    }

    public boolean isSearchQueryMatched() {
        String var1 = this.tab.getScreen().getSearchText();
        if (var1 != null && !var1.isEmpty() && !var1.trim().isEmpty()) {
            String var2 = var1.toLowerCase();
            if (TextUtils.toString(this.display.title()).toLowerCase().contains(var2)) {
                return true;
            }

            for (FormattedCharSequence var4 : this.description) {
                if (TextUtils.toString(var4).toLowerCase().contains(var2)) {
                    return true;
                }
            }

            for (ReloadedCriterionProgress var6 : this.getSteps()) {
                if (TextUtils.toString(var6.getHumanCriterionName()).toLowerCase().contains(var2)) {
                    return true;
                }
            }

            return false;
        } else {
            return true;
        }
    }

    public void renderLines(GuiGraphicsExtractor var1, int var2, int var3, boolean var4) {
        if (this.parent != null) {
            int var5 = var2 + this.parent.x + 13;
            int var6 = var2 + this.parent.x + 26 + 4;
            int var7 = var3 + this.parent.y + 13;
            int var8 = var2 + this.x + 13;
            int var9 = var3 + this.y + 13;
            int var10 = var4 ? -16777216 : -1;
            if (var4) {
                var1.horizontalLine(var6, var5, var7 - 1, var10);
                var1.horizontalLine(var6 + 1, var5, var7, var10);
                var1.horizontalLine(var6, var5, var7 + 1, var10);
                var1.horizontalLine(var8, var6 - 1, var9 - 1, var10);
                var1.horizontalLine(var8, var6 - 1, var9, var10);
                var1.horizontalLine(var8, var6 - 1, var9 + 1, var10);
                var1.verticalLine(var6 - 1, var9, var7, var10);
                var1.verticalLine(var6 + 1, var9, var7, var10);
            } else {
                var1.horizontalLine(var6, var5, var7, var10);
                var1.horizontalLine(var8, var6, var9, var10);
                var1.verticalLine(var6, var9, var7, var10);
            }
        }

        for (AdvancementReloadedWidget var13 : this.children) {
            var13.renderLines(var1, var2, var3, var4);
        }
    }

    public void renderWidgets(GuiGraphicsExtractor var1, int var2, int var3) {
        if (!this.display.hidden() || this.progress != null && this.progress.isDone()) {
            float var4 = this.progress == null ? 0.0F : this.progress.getPercent();
            ReloadedWidgetType var5 = var4 >= 1.0F ? ReloadedWidgetType.OBTAINED : ReloadedWidgetType.UNOBTAINED;
            boolean var6 = !this.isSearchQueryMatched();
            Identifier var7 = var5.frameSprite(this.display.type(), var6);
            var1.blitSprite(this.renderTypeGui, var7, var2 + this.x + 3, var3 + this.y, 26, 26);
            var1.fakeItem(this.display.icon().create(), var2 + this.x + 8, var3 + this.y + 5);
            if (var6) {
                Identifier var8 = var5.frameSprite(this.display.type(), true);
                var1.blitSprite(this.renderTypeGui, var8, var2 + this.x + 3, var3 + this.y, 26, 26, 0.6F);
            }
        }

        for (AdvancementReloadedWidget var10 : this.children) {
            var10.renderWidgets(var1, var2, var3);
        }
    }

    public int getWidth() {
        return this.width;
    }

    public void setProgress(AdvancementProgress var1) {
        this.progress = var1;
        this.setSteps(var1);
    }

    public void setSteps(AdvancementProgress var1) {
        ArrayList var2 = new ArrayList();
        Iterable var3 = var1.getRemainingCriteria();
        Iterable var4 = var1.getCompletedCriteria();
        if (Configuration.criteriasAlphabeticOrder) {
            ArrayList var5 = new ArrayList();
            ArrayList var6 = new ArrayList();
            var3.forEach(var5::add);
            var4.forEach(var6::add);
            var5.sort((var0, var1x) -> ((String)var0).compareToIgnoreCase((String)var1x));
            var6.sort((var0, var1x) -> ((String)var0).compareToIgnoreCase((String)var1x));
            var3 = var5;
            var4 = var6;
        }

        var3.forEach(var3x -> var2.add(new ReloadedCriterionProgress(this.advancement, var1, var3x)));
        var4.forEach(var3x -> var2.add(new ReloadedCriterionProgress(this.advancement, var1, var3x)));
        this.steps = var2;
    }

    public void addChild(AdvancementReloadedWidget var1) {
        this.children.add(var1);
    }

    public void drawTooltip(GuiGraphicsExtractor var1, int var2, int var3, float var4, int var5, int var6) {
        this.drawTooltipAt(var1, var2 + this.x, var3 + this.y, var5, var6);
    }

    public void drawTooltipAt(GuiGraphicsExtractor var1, int var2, int var3, int var4, int var5) {
        boolean var9 = var4 + var2 + this.width + 26 >= this.tab.getScreen().width;
        Component var10 = this.progress == null ? null : this.progress.getProgressText();
        int var11 = var10 == null ? 0 : this.client.font.width(var10);
        boolean var12 = 113 - var3 - 26 <= 6 + this.description.size() * 9;
        float var13 = this.progress == null ? 0.0F : this.progress.getPercent();
        int var14 = Mth.floor(var13 * this.width);
        ReloadedWidgetType var6;
        ReloadedWidgetType var7;
        ReloadedWidgetType var8;
        if (var13 >= 1.0F) {
            var14 = this.width / 2;
            var8 = ReloadedWidgetType.OBTAINED;
            var7 = ReloadedWidgetType.OBTAINED;
            var6 = ReloadedWidgetType.OBTAINED;
        } else if (var14 < 2) {
            var14 = this.width / 2;
            var8 = ReloadedWidgetType.UNOBTAINED;
            var7 = ReloadedWidgetType.UNOBTAINED;
            var6 = ReloadedWidgetType.UNOBTAINED;
        } else if (var14 > this.width - 2) {
            var14 = this.width / 2;
            var8 = ReloadedWidgetType.OBTAINED;
            var7 = ReloadedWidgetType.OBTAINED;
            var6 = ReloadedWidgetType.UNOBTAINED;
        } else {
            var8 = ReloadedWidgetType.OBTAINED;
            var7 = ReloadedWidgetType.UNOBTAINED;
            var6 = ReloadedWidgetType.UNOBTAINED;
        }

        int var15 = this.width - var14;
        int var16 = var3;
        int var17 = var9 ? var2 - this.width + 26 + 6 : var2;
        int var18 = 32 + this.description.size() * 9;
        if (!this.description.isEmpty()) {
            if (var12) {
                var1.blitSprite(this.renderTypeGui, TITLE_BOX_TEXTURE, var17, var16 + 26 - var18, this.width, var18);
            } else {
                var1.blitSprite(this.renderTypeGui, TITLE_BOX_TEXTURE, var17, var16, this.width, var18);
            }
        }

        boolean var19 = !this.isSearchQueryMatched();
        var1.blitSprite(this.renderTypeGui, var8.boxSprite(var19), 200, 26, 0, 0, var17, var16, var14, 26);
        var1.blitSprite(this.renderTypeGui, var7.boxSprite(var19), 200, 26, 200 - var15, 0, var17 + var14, var16, var15, 26);
        var1.blitSprite(this.renderTypeGui, var6.frameSprite(this.display.type(), var19), var2 + 3, var3, 26, 26);
        if (var9) {
            var1.text(this.client.font, this.title, var17 + 5, var3 + 9, -1);
            if (var10 != null) {
                var1.text(this.client.font, var10, var2 - var11, var3 + 9, -1);
            }
        } else {
            var1.text(this.client.font, this.title, var2 + 32, var3 + 9, -1);
            if (var10 != null) {
                var1.text(this.client.font, var10, var2 + this.width - var11 - 5, var3 + 9, -1);
            }
        }

        if (var12) {
            for (int var20 = 0; var20 < this.description.size(); var20++) {
                Objects.requireNonNull(this.client.font);
                var1.text(this.client.font, this.description.get(var20), var17 + 5, var16 + 26 - var18 + 7 + var20 * 9, -5592406, false);
            }
        } else {
            for (int var21 = 0; var21 < this.description.size(); var21++) {
                Objects.requireNonNull(this.client.font);
                var1.text(this.client.font, this.description.get(var21), var17 + 5, var3 + 9 + 17 + var21 * 9, -5592406, false);
            }
        }

        var1.fakeItem(this.display.icon().create(), var2 + 8, var3 + 5);
    }

    public boolean shouldRender(int var1, int var2, int var3, int var4) {
        return !this.display.hidden() || this.progress != null && this.progress.isDone() ? this.isMouseOn(var1, var2, var3, var4) : false;
    }

    public boolean isMouseOn(int var1, int var2, double var3, double var5) {
        return var1 + this.x < var3 && var3 < var1 + this.x + 26 && var2 + this.y < var5 && var5 < var2 + this.y + 26;
    }

    public void addToTree() {
        if (this.parent == null && this.advancement.parent() != null) {
            this.parent = this.getParent(this.advancement);
            if (this.parent != null) {
                this.parent.addChild(this);
            }
        }
    }

    public int getY() {
        return this.y;
    }

    public int getX() {
        return this.x;
    }
}
