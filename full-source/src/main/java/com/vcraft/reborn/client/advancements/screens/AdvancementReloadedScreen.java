package com.vcraft.reborn.client.advancements.screens;

import com.google.common.collect.Maps;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.vcraft.reborn.client.advancements.ClickableRegion;
import com.vcraft.reborn.client.advancements.ReloadedCriterionProgress;
import com.vcraft.reborn.client.advancements.TabPlacement;
import com.vcraft.reborn.client.advancements.config.Configuration;
import com.vcraft.reborn.client.advancements.utils.Memory;
import com.vcraft.reborn.client.gui.scroll.Glide;
import com.vcraft.reborn.client.gui.scroll.PixelGrid;
import com.vcraft.reborn.client.gui.scroll.ScrollSettings;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientAdvancements.Listener;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ServerboundSeenAdvancementsPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2fStack;

public class AdvancementReloadedScreen extends Screen implements Listener {
    private static final long HEADER_FOOTER_ANIMATION_NANOS = 500000000L;
    private static final long SIDEBAR_ANIMATION_NANOS = 500000000L;
    private static final long SIDEBAR_TEXT_ANIMATION_NANOS = 350000000L;
    private static final float SIDEBAR_TEXT_SLIDE_PX = 12.0F;
    private static final int TAB_OVERHANG = 5;
    private static final int SEARCH_ICON_LEFT = 8;
    private static final int SEARCH_BOX_TOP = 5;
    private static final int SEARCH_ICON_SIZE = 12;
    private static final int SEARCH_ICON_GAP = 4;
    private static final int SEARCH_BOX_LEFT = 24;
    private static final int SEARCH_BOX_WIDTH = 160;
    private static final int SEARCH_BOX_HEIGHT = 16;
    private static final int CATEGORY_LEFT = 4;
    private static final int CATEGORY_GAP = 2;
    private static final int CATEGORY_SCROLL_STEP = 18;
    private static final Identifier criteriasSeparator = Identifier.parse("advancements_reloaded:textures/gui/inworld_right_separator.png");
    private static final Identifier SEARCH_ICON_TEXTURE = Identifier.parse("advancements_reloaded:textures/gui/search.png");
    private static final Identifier SCROLLER_TEXTURE = Identifier.withDefaultNamespace("widget/scroller");
    private static final Identifier SCROLLER_BACKGROUND_TEXTURE = Identifier.withDefaultNamespace("widget/scroller_background");
    private static final Component SAD_LABEL_TEXT = Component.translatable("advancements.sad_label");
    private static final Component EMPTY_TEXT = Component.translatable("advancements.empty");
    private static final Component SEARCH_HINT_TEXT = Component.translatable("text.advancements_reloaded.search_hint").withStyle(ChatFormatting.DARK_GRAY);
    @Nullable
    private final Screen parent;
    private final ClientAdvancements advancementHandler;
    private Map<AdvancementHolder, AdvancementReloadedTab> tabs = Maps.newLinkedHashMap();
    private Optional<AdvancementReloadedTab> selectedTab;
    private AdvancementReloadedWidget selectedWidget;
    private List<ClickableRegion> clickableRegions;
    private int scrollOffset = 0;
    private double criteriaDragRemainder = 0.0;
    private double smoothScrollOffset = 0.0;
    private int contentHeight = 0;
    private final RenderPipeline renderTypeGui = RenderPipelines.GUI_TEXTURED;
    private EditBox searchBox;
    private String searchText = "";
    private boolean isSearching = false;
    private final long openedAtNanos = System.nanoTime();
    private long sidebarAnimationStartNanos = 0L;
    private boolean sidebarClosing = false;
    private boolean sidebarAnimating = false;
    private long sidebarTextAnimationStartNanos = 0L;
    private boolean sidebarTextAnimating = false;
    private int categoryScrollOffset = 0;
    private double smoothCategoryScrollOffset = 0.0;

    public AdvancementReloadedScreen(ClientAdvancements var1) {
        this(var1, null);
    }

    public AdvancementReloadedScreen(ClientAdvancements var1, @Nullable Screen var2) {
        super(Component.empty());
        this.advancementHandler = var1;
        this.parent = var2;
    }

    @Override
    protected void init() {
        this.tabs.clear();
        this.selectedTab = Optional.empty();
        this.selectedWidget = null;
        this.advancementHandler.setListener(this);
        if (this.selectedTab.isEmpty() && !this.tabs.isEmpty()) {
            AdvancementReloadedTab var1 = this.tabs.values().iterator().next();
            this.advancementHandler.setSelectedTab(var1.getRoot().holder(), true);
        } else {
            this.selectedTab.ifPresent(var1x -> this.advancementHandler.setSelectedTab(var1x.getRoot().holder(), true));
        }

        this.initClickableRegions();
        this.initComponents();
    }

    private void initComponents() {
        this.initSearchBox();
    }

    private void initSearchBox() {
        this.searchBox = new EditBox(this.font, 24, 5, this.getSearchBoxWidth(), 16, SEARCH_HINT_TEXT);
        this.searchBox.setHint(SEARCH_HINT_TEXT);
        this.searchBox.setCanLoseFocus(true);
        this.searchBox.setTextColor(ARGB.opaque(TextColor.fromLegacyFormat(ChatFormatting.WHITE).getValue()));
        this.searchBox.setBordered(true);
        this.searchBox.setMaxLength(32);
        this.searchBox.setValue(this.searchText);
        this.searchBox.setResponder(this::onSearchTextChanged);
        this.updateSearchBoxVisibility();
        this.addRenderableWidget(this.searchBox);
        if (this.hasSearchableAdvancements()) {
            this.setInitialFocus(this.searchBox);
            this.searchBox.setFocused(true);
        }
    }

    private void updateSearchBoxVisibility() {
        if (this.searchBox != null) {
            boolean var1 = this.hasSearchableAdvancements();
            this.searchBox.setVisible(var1);
            if (!var1) {
                this.searchBox.setFocused(false);
            }

            this.updateSearchState();
        }
    }

    private boolean hasSearchableAdvancements() {
        return !this.tabs.isEmpty();
    }

    private void updateSearchState() {
        this.isSearching = this.hasSearchableAdvancements() && this.searchText != null && !this.searchText.trim().isEmpty();
    }

    private void initClickableRegions() {
        int var1 = this.getSidebarWidth();
        this.clickableRegions = new ArrayList<>();
        this.clickableRegions
            .add(
                ClickableRegion.create(
                    "advancement_tree",
                    0,
                    Configuration.headerHeight + 1,
                    this.width - (this.hasVisibleSidebar() ? var1 : 0),
                    this.height - Configuration.headerHeight - Configuration.footerHeight
                )
            );
        if (this.hasVisibleSidebar() && var1 > 0) {
            this.clickableRegions
                .add(
                    ClickableRegion.create(
                        "advancement_criterias",
                        this.width - var1,
                        Configuration.headerHeight + 1,
                        var1 - 6,
                        this.height - Configuration.headerHeight - Configuration.footerHeight
                    )
                );
            this.clickableRegions
                .add(
                    ClickableRegion.create(
                        "advancement_criterias_scrollbar", this.width - 6, Configuration.headerHeight + 1, 6, this.height - Configuration.footerHeight
                    )
                );
        }
    }

    @Override
    public void onClose() {
        this.rememberSelectedTabView();
        this.minecraft.gui.setScreen(this.parent);
    }

    @Override
    public void removed() {
        this.advancementHandler.setListener(null);
        ClientPacketListener var1 = this.minecraft.getConnection();
        if (var1 != null) {
            var1.send(ServerboundSeenAdvancementsPacket.closedScreen());
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
        if (var1.button() == 0) {
            List var3 = ClickableRegion.foundRegions(this.clickableRegions, var1.x(), var1.y());
            var3.forEach(var0 -> var0.setClicked(true));
            boolean var4 = false;
            int var5 = Configuration.headerHeight;
            boolean var6 = var3.stream().anyMatch(var0 -> var0.getName().equals("advancement_tree"));

            for (AdvancementReloadedTab var8 : this.tabs.values()) {
                AdvancementReloadedWidget var9;
                if (var6 && var8 == this.selectedTab.orElse(null) && (var9 = var8.clickOnWidget(0, var5, var1.x(), var1.y())) != null) {
                    if (this.isSelectedWidget(var9)) {
                        this.setSelectedWidget(null);
                    } else {
                        this.setSelectedWidget(var9);
                    }

                    this.setClickedRegion("advancement_tree", true);
                }

                if (this.isMouseOverCategoryFooter(var1.x(), var1.y()) && var8.isClickOnTab(0, var5, var1.x(), var1.y())) {
                    this.advancementHandler.setSelectedTab(var8.getRoot().holder(), true);
                    break;
                }
            }

            if (this.needScrollbarOnCriterias()) {
                ClickableRegion.findRegion(this.clickableRegions, var0 -> var0.getName().equals("advancement_criterias_scrollbar") && var0.isClicked())
                    .ifPresent(var2x -> this.moveScrollbarTo(var1.y()));
            }
        }

        return super.mouseClicked(var1, false);
    }

    private void setClickedRegion(String var1, boolean var2) {
        ClickableRegion.findRegion(this.clickableRegions, var1x -> var1x.getName().equals(var1)).ifPresent(var1x -> var1x.setClicked(var2));
    }

    private void moveScrollbarTo(double var1) {
        int var3 = this.height - Configuration.headerHeight - Configuration.footerHeight;
        int var4 = Configuration.headerHeight + 1;
        int var5 = this.height - Configuration.footerHeight - 1;
        int var6 = this.contentHeight - var3;
        double var7 = var1 - var4;
        int var9 = (int)(var7 / (var5 - var4) * var6);
        var9 = Math.max(0, Math.min(var9, var6));
        this.setScrollOffset(var9);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent var1) {
        if (var1.button() == 0) {
            ClickableRegion.foundClickedRegions(this.clickableRegions).forEach(var0 -> var0.setClicked(false));
        }

        return super.mouseReleased(var1);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent var1, double var2, double var4) {
        ClickableRegion.foundClickedRegions(this.clickableRegions).forEach(var6 -> {
            switch (var6.getName()) {
                case "advancement_tree":
                    if (this.selectedTab.isPresent()) {
                        this.selectedTab.get().move(var2, var4);
                        this.rememberSelectedTabView();
                    }
                    break;
                case "advancement_criterias":
                    this.criteriaDragRemainder += var4;
                    int var9 = (int)this.criteriaDragRemainder;
                    this.criteriaDragRemainder -= var9;
                    this.setScrollOffset(this.scrollOffset - var9);
                    break;
                case "advancement_criterias_scrollbar":
                    this.moveScrollbarTo(var1.y());
            }
        });
        return true;
    }

    @Override
    public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
        if (this.isMouseOverCategoryFooter(var1, var3) && this.getMaxCategoryScrollOffset() > 0) {
            this.setCategoryScrollOffset(this.categoryScrollOffset - (int)(var7 * 18.0));
            return true;
        } else {
            ClickableRegion.foundRegions(this.clickableRegions, var1, var3).forEach(var7x -> {
                switch (var7x.getName()) {
                    case "advancement_tree":
                        if (this.selectedTab.isPresent()) {
                            this.selectedTab.get().zoom(var7, var1, var3, 0, Configuration.headerHeight);
                            this.rememberSelectedTabView();
                        }
                        break;
                    case "advancement_criterias":
                    case "advancement_criterias_scrollbar":
                        this.setScrollOffset(this.scrollOffset - (int)Math.round(var7 * 16.0));
                }
            });
            return true;
        }
    }

    @Override
    public boolean keyPressed(KeyEvent var1) {
        if (this.searchBox.isFocused() && this.minecraft.options.keyAdvancements.matches(var1)) {
            return true;
        }

        if (this.minecraft.options.keyAdvancements.matches(var1)) {
            this.rememberSelectedTabView();
            this.minecraft.gui.setScreen(this.parent);
            if (this.parent == null) {
                this.minecraft.mouseHandler.grabMouse();
            }

            return true;
        } else if (41 == var1.key()) {
            this.rememberSelectedTabView();
            this.minecraft.gui.setScreen(this.parent);
            if (this.parent == null) {
                this.minecraft.mouseHandler.grabMouse();
            }

            return true;
        } else {
            return super.keyPressed(var1);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
        this.updateSidebarAnimation();
        int var5 = Configuration.headerHeight + 1;
        var1.nextStratum();
        this.renderMaskedAdvancementTree(var1, var2, var3, 0, var5);
        var1.nextStratum();
        this.renderAdvancementCriterias(var1, 0, var5);
        var1.nextStratum();
        this.renderWidgetTooltip(var1, var2, var3, 0, var5);
        var1.nextStratum();
        this.renderWindow(var1, 0, var5);
        var1.nextStratum();
        this.renderRenderable(var1, var2, var3, var4);
    }

    public void renderRenderable(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
        this.updateSearchBoxPosition();
        float var5 = this.getHeaderAnimationOffset();
        var1.pose().pushMatrix();
        var1.pose().translate(0.0F, var5);
        this.renderSearchIcon(var1);

        for (Renderable var7 : this.renderables) {
            var7.extractRenderState(var1, var2, (int)(var3 - var5), var4);
        }

        var1.pose().popMatrix();
    }

    private void renderSearchIcon(GuiGraphicsExtractor var1) {
        if (this.hasSearchableAdvancements()) {
            byte var2 = 7;
            var1.blit(this.renderTypeGui, SEARCH_ICON_TEXTURE, 8, 7, 0.0F, 0.0F, 12, 12, 12, 12);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
        super.extractBackground(var1, var2, var3, var4);
    }

    private void renderAdvancementTree(GuiGraphicsExtractor var1, int var2, int var3, int var4, int var5) {
        if (this.selectedTab.isEmpty()) {
            if (!this.isSearching()) {
                int var6 = this.width / 2;
                int var7 = this.height / 2;
                Objects.requireNonNull(this.font);
                var1.centeredText(this.font, EMPTY_TEXT, var6, var7 - 18, -1);
                int var8 = this.width / 2;
                int var9 = this.height / 2;
                Objects.requireNonNull(this.font);
                var1.centeredText(this.font, SAD_LABEL_TEXT, var8, var9 + 18, -1);
            }
        } else {
            this.selectedTab.get().render(var1, var4, var5);
        }
    }

    private void renderMaskedAdvancementTree(GuiGraphicsExtractor var1, int var2, int var3, int var4, int var5) {
        float var6 = this.getHeaderAnimationOffset();
        float var7 = this.getFooterAnimationOffset();
        float var8 = this.getSidebarAnimationOffset();
        int var9 = Mth.ceil(Configuration.headerHeight + var6);
        int var10 = Mth.floor(this.height - Configuration.footerHeight + var7);
        int var11 = this.width;
        int var12 = this.getSidebarWidth();
        if (this.hasVisibleSidebar() && var12 > 0) {
            var11 = Mth.floor(this.width - var12 + var8);
        }

        var9 = Mth.clamp(var9, 0, this.height);
        var10 = Mth.clamp(var10, 0, this.height);
        var11 = Mth.clamp(var11, 0, this.width);
        if (var9 < var10 && var11 > 0) {
            var1.enableScissor(0, var9, var11, var10);

            try {
                this.renderAdvancementTree(var1, var2, var3, var4, var5);
            } finally {
                var1.disableScissor();
            }
        }
    }

    public void renderAdvancementCriterias(GuiGraphicsExtractor var1, int var2, int var3) {
        int var5 = this.getSidebarWidth();
        if (this.hasVisibleSidebar() && var5 != 0) {
            this.updateSmoothScrollOffset();
            AdvancementReloadedWidget var6 = this.getSelectedWidget();
            if (var6 != null) {
                float var7 = this.getSidebarAnimationOffset();
                int var8 = this.width - var5;
                int var9 = this.width - var5;
                int var10 = var9 + 8;
                int var11 = Mth.clamp(Mth.ceil(Configuration.headerHeight + this.getHeaderAnimationOffset()), 0, this.height);
                int var12 = Mth.clamp(Mth.floor(this.height - Configuration.footerHeight + this.getFooterAnimationOffset()), 0, this.height);
                int var13 = Configuration.headerHeight + 6;
                int var14 = var5 - (this.needScrollbarOnCriterias() ? 6 : 0) - 12;
                Component var15 = var6.getAdvancement().name().get();
                Component var16 = var6.getAdvancement().display().get().description();
                int var17 = Math.max(0, var8);
                int var4 = this.width;
                if (var17 < this.width) {
                    if (var11 < var12) {
                        Matrix3x2fStack var18 = var1.pose();
                        var18.pushMatrix();
                        var1.enableScissor(var17, var11, var4, var12);

                        try {
                            var18.translate(var7, 0.0F);
                            var1.fill(var9, 0, this.width * 2, this.height, Mth.floor(127.5F) << 24);
                            var1.blit(this.renderTypeGui, criteriasSeparator, var9, 0, 0.0F, 0.0F, 2, this.height, 2, 32);
                        } finally {
                            var18.popMatrix();
                            var1.disableScissor();
                        }

                        var18.pushMatrix();
                        var1.enableScissor(var17, var11, var4, var12);

                        try {
                            var18.translate(var7, 0.0F);
                            float var19 = this.getSidebarTextAnimationOffset();
                            var18.translate(0.0F, var19);
                            var18.translate(0.0F, (float)(-this.smoothScrollOffset));
                            this.contentHeight = 6;
                            var1.textWithWordWrap(this.font, var15, var10, var13, var14, -1);
                            Objects.requireNonNull(this.font);
                            var13 += 9 * this.font.split(var15, var14).size() + 4;
                            Objects.requireNonNull(this.font);
                            this.contentHeight = this.contentHeight + 9 * this.font.split(var15, var14).size() + 4;
                            List var20 = this.getRewardPreviewLines(var6);
                            if (!var20.isEmpty()) {
                                var13 += 2;
                                this.contentHeight += 2;

                                for (Component var22 : var20) {
                                    int var23 = this.font.split(var22, var14).size();
                                    var1.textWithWordWrap(this.font, var22, var10, var13, var14, -1);
                                    Objects.requireNonNull(this.font);
                                    var13 += 9 * var23 + 2;
                                    Objects.requireNonNull(this.font);
                                    this.contentHeight += 9 * var23 + 2;
                                }

                                var13 += 2;
                                this.contentHeight += 2;
                            }

                            if (Configuration.displayDescription && var16 != null) {
                                var1.textWithWordWrap(
                                    this.font,
                                    var16,
                                    var10,
                                    var13,
                                    var14,
                                    ARGB.opaque(TextColor.fromLegacyFormat(var6.getAdvancement().display().get().type().getChatColor()).getValue())
                                );
                                Objects.requireNonNull(this.font);
                                var13 += 9 * this.font.split(var16, var14).size() + 4;
                                Objects.requireNonNull(this.font);
                                this.contentHeight = this.contentHeight + 9 * this.font.split(var16, var14).size() + 4;
                            }

                            var1.horizontalLine(var10, this.width - 12, var13, -6250336);
                            var13 += 5;
                            this.contentHeight += 5;

                            for (ReloadedCriterionProgress var36 : var6.getSteps()) {
                                Component var37 = var36.getHumanCriterionName();
                                int var24 = this.font.split(var37, var14).size();
                                var1.textWithWordWrap(this.font, var37, var10, var13, var14, var36.getColor());
                                Objects.requireNonNull(this.font);
                                var13 += 9 * var24 + 4;
                                Objects.requireNonNull(this.font);
                                this.contentHeight += 9 * var24 + 4;
                            }
                        } finally {
                            var18.popMatrix();
                            var1.disableScissor();
                        }

                        this.clampScrollOffsets();
                        this.drawAdvancementCriteriaScrollbar(var1, var2, var3, var7);
                    }
                }
            }
        }
    }

    private List<Component> getRewardPreviewLines(AdvancementReloadedWidget var1) {
        AdvancementRewards var2 = var1.getAdvancement().rewards();
        ArrayList var3 = new ArrayList();
        var3.add(Component.literal("Rewards").withStyle(ChatFormatting.GOLD));
        if (var2.experience() <= 0 && var2.loot().size() == 0 && var2.recipes().isEmpty() && var2.function().isEmpty()) {
            return List.of();
        }

        if (var2.experience() > 0) {
            var3.add(Component.literal("XP: " + var2.experience()).withStyle(ChatFormatting.GREEN));
        }

        for (Holder var5 : var2.loot()) {
            var5.unwrapKey()
                .ifPresent(var2x -> var3.add(Component.literal("Loot: " + this.formatResourceKey((ResourceKey<?>)var2x)).withStyle(ChatFormatting.GRAY)));
        }

        for (ResourceKey var7 : var2.recipes()) {
            var3.add(Component.literal("Recipe: " + this.formatResourceKey(var7)).withStyle(ChatFormatting.AQUA));
        }

        var2.function().ifPresent(var1x -> var3.add(Component.literal("Function: " + var1x).withStyle(ChatFormatting.DARK_AQUA)));
        return var3;
    }

    private String formatResourceKey(ResourceKey<?> var1) {
        return var1.identifier().toString();
    }

    private void drawAdvancementCriteriaScrollbar(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
        if (this.needScrollbarOnCriterias()) {
            int var5 = this.height - Configuration.headerHeight - Configuration.footerHeight;
            var1.pose().pushMatrix();
            var1.pose().translate(var4, 0.0F);
            var1.blitSprite(this.renderTypeGui, SCROLLER_BACKGROUND_TEXTURE, this.width - 6, Configuration.headerHeight, 6, var5);
            int var6 = (int)((double)(var5 * var5) / this.contentHeight);
            int var7 = Configuration.headerHeight + (int)((var5 - var6) * (this.smoothScrollOffset / (this.contentHeight - var5)));
            var1.blitSprite(this.renderTypeGui, SCROLLER_TEXTURE, this.width - 6, var7, 6, var6);
            var1.pose().popMatrix();
        }
    }

    private boolean needScrollbarOnCriterias() {
        return this.contentHeight > this.height - Configuration.headerHeight - Configuration.footerHeight;
    }

    public boolean hasVisibleSidebar() {
        return this.getSelectedWidget() != null && Configuration.displaySidebar;
    }

    private int getSidebarWidth() {
        return Math.max(0, Mth.floor(this.width * 0.35F));
    }

    public void renderWindow(GuiGraphicsExtractor var1, int var2, int var3) {
        float var4 = this.getHeaderAnimationOffset();
        float var5 = this.getFooterAnimationOffset();
        AdvancementReloadedTab var6 = this.selectedTab.orElse(null);
        if (var6 != null) {
            this.renderMaskedSection(var1, 0, Configuration.headerHeight, () -> {
                var1.pose().pushMatrix();
                var1.pose().translate(0.0F, var4);
                var1.fill(0, 0, this.width, Configuration.headerHeight, Mth.floor(76.5F) << 24);
                var1.pose().popMatrix();
            });
            this.renderMaskedSection(var1, this.height - Configuration.footerHeight, this.height, () -> {
                var1.pose().pushMatrix();
                var1.pose().translate(0.0F, var5);
                var1.fill(0, this.height - Configuration.footerHeight, this.width, this.height, Mth.floor(76.5F) << 24);
                var1.pose().popMatrix();
            });
            this.drawSeparators(var1, 0.7F, var4, var5);
        }

        if (!this.tabs.isEmpty()) {
            this.renderFooterCategories(var1, var6, var5);
        }
    }

    private void renderFooterCategories(GuiGraphicsExtractor var1, @Nullable AdvancementReloadedTab var2, float var3) {
        this.updateSmoothCategoryScrollOffset();
        int var4 = this.getCategoryViewportTop();
        int var5 = this.getCategoryViewportBottom();
        if (var4 < var5) {
            int var6 = this.getCategoryColumnCount();
            int var7 = this.getCategoryStrideX();
            int var8 = this.getCategoryStrideY();
            int var9 = Mth.floor(this.smoothCategoryScrollOffset);
            this.renderMaskedSection(var1, var4, var5, () -> {
                var1.pose().pushMatrix();

                try {
                    var1.pose().translate(0.0F, var3);
                    int var9x = 0;

                    for (AdvancementReloadedTab var11 : this.tabs.values()) {
                        int var12 = var9x % var6;
                        int var13 = var9x / var6;
                        int var14 = 4 + var12 * var7;
                        int var15 = var4 + var13 * var8 - var9;
                        var11.setAbsolutePos(var14, var15);
                        var11.drawBackground(var1, var11 == var2);
                        var11.drawIcon(var1);
                        if (!var11.isAnyWidgetMatchSearch()) {
                            var11.drawBackground(var1, var11 == var2, 0.6F);
                        }

                        var9x++;
                    }
                } finally {
                    var1.pose().popMatrix();
                }
            });
        }
    }

    private int getSearchBoxWidth() {
        return Mth.clamp(160, 80, Math.max(80, this.width - 48));
    }

    private int getCategoryViewportTop() {
        return Mth.clamp(this.height - Configuration.footerHeight, 0, this.height);
    }

    private int getCategoryViewportBottom() {
        return this.height;
    }

    private int getCategoryStrideX() {
        return TabPlacement.BELOW.getWidth() + 2;
    }

    private int getCategoryStrideY() {
        return TabPlacement.BELOW.getHeight() + 2;
    }

    private int getCategoryColumnCount() {
        int var1 = Math.max(1, this.width - 8);
        return Math.max(1, var1 / this.getCategoryStrideX());
    }

    private int getCategoryRowCount() {
        if (this.tabs.isEmpty()) {
            return 0;
        }

        int var1 = this.getCategoryColumnCount();
        return (this.tabs.size() + var1 - 1) / var1;
    }

    private int getMaxCategoryScrollOffset() {
        int var1 = Math.max(0, this.getCategoryViewportBottom() - this.getCategoryViewportTop());
        int var2 = this.getCategoryRowCount() * this.getCategoryStrideY();
        return Math.max(0, var2 - var1);
    }

    private void setCategoryScrollOffset(int var1) {
        this.categoryScrollOffset = Mth.clamp(var1, 0, this.getMaxCategoryScrollOffset());
    }

    private void updateSmoothCategoryScrollOffset() {
        this.setCategoryScrollOffset(this.categoryScrollOffset);
        this.smoothCategoryScrollOffset = Glide.follow(
            this.smoothCategoryScrollOffset, this.categoryScrollOffset, ScrollSettings.smoothness(), PixelGrid.epsilon()
        );
        if (Math.abs(this.smoothCategoryScrollOffset - this.categoryScrollOffset) < 0.25) {
            this.smoothCategoryScrollOffset = this.categoryScrollOffset;
        }
    }

    private boolean isMouseOverCategoryFooter(double var1, double var3) {
        float var5 = this.getFooterAnimationOffset();
        double var6 = this.getCategoryViewportTop() + var5;
        double var8 = this.getCategoryViewportBottom() + var5;
        return var1 >= 0.0 && var1 < this.width && var3 >= var6 && var3 < var8;
    }

    private void renderMaskedSection(GuiGraphicsExtractor var1, int var2, int var3, Runnable var4) {
        if (var2 < var3) {
            var1.enableScissor(0, var2, this.width, var3);

            try {
                var4.run();
            } finally {
                var1.disableScissor();
            }
        }
    }

    private void drawSeparators(GuiGraphicsExtractor var1, float var2) {
        this.drawSeparators(var1, var2, 0.0F, 0.0F);
    }

    private void drawSeparators(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
        var1.pose().pushMatrix();
        var1.pose().translate(0.0F, var3);
        var1.blit(this.renderTypeGui, Screen.INWORLD_HEADER_SEPARATOR, 0, Configuration.headerHeight - 1, 0.0F, 0.0F, this.width, 2, 32, 2);
        var1.pose().popMatrix();
        var1.pose().pushMatrix();
        var1.pose().translate(0.0F, var4);
        var1.blit(this.renderTypeGui, Screen.INWORLD_FOOTER_SEPARATOR, 0, this.height - Configuration.footerHeight - 1, 0.0F, 0.0F, this.width, 2, 32, 2);
        var1.pose().popMatrix();
    }

    private float getHeaderAnimationOffset() {
        return this.snapToPhysicalPixel(Mth.lerp(this.getHeaderFooterAnimationProgress(), -Configuration.headerHeight, 0.0F));
    }

    private float getFooterAnimationOffset() {
        return this.snapToPhysicalPixel(Mth.lerp(this.getHeaderFooterAnimationProgress(), Configuration.footerHeight, 0.0F));
    }

    private float getHeaderFooterAnimationProgress() {
        float var1 = (float)(System.nanoTime() - this.openedAtNanos) / 5.0E8F;
        float var2 = Mth.clamp(var1, 0.0F, 1.0F);
        return 1.0F - (float)Math.pow(1.0F - var2, 3.0);
    }

    private void updateSearchBoxPosition() {
        if (this.searchBox != null) {
            this.searchBox.setPosition(24, 5);
        }
    }

    private void renderWidgetTooltip(GuiGraphicsExtractor var1, int var2, int var3, int var4, int var5) {
        if (this.selectedTab.isPresent()) {
            float var6 = this.getHeaderAnimationOffset();
            float var7 = this.getFooterAnimationOffset();
            float var8 = this.getSidebarAnimationOffset();
            int var9 = this.getSidebarWidth();
            int var10 = Mth.ceil(Configuration.headerHeight + var6);
            int var11 = Mth.floor(this.height - Configuration.footerHeight + var7);
            int var12 = this.width;
            if (this.hasVisibleSidebar() && var9 > 0) {
                var12 = Mth.floor(this.width - var9 + var8);
            }

            var10 = Mth.clamp(var10, 0, this.height);
            var11 = Mth.clamp(var11, 0, this.height);
            var12 = Mth.clamp(var12, 0, this.width);
            if (var10 < var11 && var12 > 0 && var2 < var12) {
                var1.enableScissor(0, var10, var12, var11);

                try {
                    var1.pose().pushMatrix();

                    try {
                        var1.pose().translate(var4, var5);
                        this.selectedTab.get().drawWidgetTooltip(var1, var2 - var4, var3 - var5, var4, var5);
                    } finally {
                        var1.pose().popMatrix();
                    }
                } finally {
                    var1.disableScissor();
                }
            }
        }

        if (this.tabs.size() > 1 && this.isMouseOverCategoryFooter(var2, var3)) {
            for (AdvancementReloadedTab var22 : this.tabs.values()) {
                if (var22.isClickOnTab(var4, var5, var2, var3)) {
                    var1.setTooltipForNextFrame(this.font, var22.getProgressTooltip(), var2, var3);
                }
            }
        }
    }

    private void sortTabs() {
        ArrayList var1 = new ArrayList<>(this.tabs.values());
        switch (Configuration.tabsOrder) {
            case NONE:
            default:
                break;
            case ALPHABETIC:
                var1.sort(Comparator.comparing(AdvancementReloadedTab::getDisplayName));
                break;
            case CONFIGURED_ORDER:
                var1.sort(this::compareTabsByConfiguredOrder);
        }

        this.applyTabOrder(var1);
    }

    private int compareTabsByConfiguredOrder(AdvancementReloadedTab var1, AdvancementReloadedTab var2) {
        String var3 = var1.getRoot().holder().id().toString();
        String var4 = var2.getRoot().holder().id().toString();
        int var5 = Configuration.customTabsOrder.indexOf(var3);
        int var6 = Configuration.customTabsOrder.indexOf(var4);
        if (var5 != -1 && var6 != -1) {
            return Integer.compare(var5, var6);
        } else if (var5 != -1) {
            return -1;
        } else {
            return var6 != -1 ? 1 : var1.getDisplayName().compareTo(var2.getDisplayName());
        }
    }

    private void applyTabOrder(List<AdvancementReloadedTab> var1) {
        this.tabs.clear();

        for (int var2 = 0; var2 < var1.size(); var2++) {
            AdvancementReloadedTab var3 = (AdvancementReloadedTab)var1.get(var2);
            var3.setIndex(var2);
            var3.setTabPlacement(TabPlacement.BELOW);
            this.tabs.put(var3.getRoot().holder(), var3);
        }

        this.setCategoryScrollOffset(this.categoryScrollOffset);
        this.updateSearchBoxVisibility();
    }

    public void onRootAdded(AdvancementNode var1) {
        AdvancementReloadedTab var2 = AdvancementReloadedTab.create(this.minecraft, this, this.tabs.size(), var1);
        if (var2 != null) {
            this.tabs.put(var1.holder(), var2);
            this.sortTabs();
            this.updateSearchBoxVisibility();
        }
    }

    public void onRootRemoved(AdvancementNode var1) {
    }

    public void onDependentAdded(AdvancementNode var1) {
        AdvancementReloadedTab var2 = this.getTab(var1);
        if (var2 != null) {
            var2.addAdvancement(var1);
        }
    }

    public void onDependentRemoved(AdvancementNode var1) {
    }

    public void onUpdateAdvancementProgress(AdvancementNode var1, AdvancementProgress var2) {
        AdvancementReloadedWidget var3 = this.getAdvancementWidget(var1);
        if (var3 != null) {
            var3.setProgress(var2);
        }
    }

    @Override
    public void onSelectedTabChanged(@Nullable AdvancementHolder var1) {
        this.setSelectedTab(this.tabs.get(var1));
    }

    public void setSelectedTab(AdvancementReloadedTab var1) {
        this.setSelectedTab(Optional.ofNullable(var1));
    }

    public void setSelectedTab(Optional<AdvancementReloadedTab> var1) {
        this.selectedTab = var1;
        this.initClickableRegions();
        var1.ifPresentOrElse(var0 -> Memory.setTabId(var0.getRoot().holder().id().toString()), () -> Memory.setTabId(null));
    }

    public void setSelectedWidget(AdvancementReloadedWidget var1) {
        boolean var2 = var1 != null && this.selectedWidget != null && !this.selectedWidget.getAdvancementId().equals(var1.getAdvancementId());
        if (var1 == null) {
            if (this.selectedWidget != null) {
                this.startSidebarAnimation(true);
            }

            this.sidebarTextAnimating = false;
            this.sidebarTextAnimationStartNanos = 0L;
            Memory.setWidget(null);
            this.rememberSelectedTabView();
        } else {
            if (var2) {
                this.sidebarTextAnimating = true;
                this.sidebarTextAnimationStartNanos = System.nanoTime();
            }

            boolean var4 = this.selectedWidget == null || this.sidebarClosing;
            if (var4) {
                this.startSidebarAnimation(false);
            }

            this.selectedWidget = var1;
            this.scrollOffset = 0;
            this.smoothScrollOffset = 0.0;
            Memory.setWidget(var1);
            this.rememberSelectedTabView();
            this.initClickableRegions();
        }
    }

    private boolean isSelectedWidget(AdvancementReloadedWidget var1) {
        return this.selectedWidget != null && !this.sidebarClosing && this.selectedWidget.getAdvancementId().equals(var1.getAdvancementId());
    }

    private void setScrollOffset(int var1) {
        if (this.needScrollbarOnCriterias()) {
            this.scrollOffset = Mth.clamp(var1, 0, this.getMaxCriteriaScrollOffset());
        }
    }

    private void updateSmoothScrollOffset() {
        this.clampScrollOffsets();
        this.smoothScrollOffset = Glide.follow(this.smoothScrollOffset, this.scrollOffset, ScrollSettings.smoothness(), PixelGrid.epsilon());
        if (Math.abs(this.smoothScrollOffset - this.scrollOffset) < 0.25) {
            this.smoothScrollOffset = this.scrollOffset;
        }
    }

    private void clampScrollOffsets() {
        if (!this.needScrollbarOnCriterias()) {
            this.scrollOffset = 0;
            this.smoothScrollOffset = 0.0;
        } else {
            int var1 = this.getMaxCriteriaScrollOffset();
            this.scrollOffset = Mth.clamp(this.scrollOffset, 0, var1);
            this.smoothScrollOffset = Mth.clamp(this.smoothScrollOffset, 0.0, var1);
        }
    }

    private int getMaxCriteriaScrollOffset() {
        return Math.max(0, this.contentHeight - (this.height - Configuration.headerHeight - Configuration.footerHeight));
    }

    @Nullable
    public AdvancementReloadedWidget getSelectedWidget() {
        return this.selectedWidget;
    }

    private void updateSidebarAnimation() {
        if (this.sidebarAnimating) {
            if (!(this.getSidebarAnimationProgress() < 1.0F)) {
                this.sidebarAnimating = false;
                if (this.sidebarClosing) {
                    this.sidebarClosing = false;
                    this.selectedWidget = null;
                    this.scrollOffset = 0;
                    this.smoothScrollOffset = 0.0;
                    this.initClickableRegions();
                }
            }
        }
    }

    private void startSidebarAnimation(boolean var1) {
        float var2 = this.getSidebarAnimationOffset();
        if (!this.sidebarAnimating && !var1 && !this.hasVisibleSidebar()) {
            var2 = this.getSidebarWidth();
        } else if (!this.sidebarAnimating && var1) {
            var2 = 0.0F;
        }

        this.sidebarClosing = var1;
        this.sidebarAnimating = true;
        this.sidebarAnimationStartNanos = this.computeSidebarAnimationStartNanos(var2, var1);
    }

    private long computeSidebarAnimationStartNanos(float var1, boolean var2) {
        float var3 = this.getSidebarWidth();
        if (var3 <= 0.0F) {
            return System.nanoTime();
        }

        float var4 = var2 ? var1 / var3 : 1.0F - var1 / var3;
        var4 = Mth.clamp(var4, 0.0F, 1.0F);
        float var5 = 1.0F - (float)Math.cbrt(1.0F - var4);
        return System.nanoTime() - (long)(var5 * 5.0E8F);
    }

    private float getSidebarAnimationOffset() {
        int var1 = this.getSidebarWidth();
        if (!this.sidebarAnimating) {
            return this.sidebarClosing ? var1 : 0.0F;
        }

        float var2 = this.getSidebarAnimationProgress();
        float var3 = this.sidebarClosing ? Mth.lerp(var2, 0.0F, var1) : Mth.lerp(var2, var1, 0.0F);
        return this.snapToPhysicalPixel(var3);
    }

    private float getSidebarTextAnimationOffset() {
        if (this.sidebarTextAnimating && this.sidebarTextAnimationStartNanos != 0L) {
            float var1 = (float)(System.nanoTime() - this.sidebarTextAnimationStartNanos) / 3.5E8F;
            if (var1 >= 1.0F) {
                this.sidebarTextAnimating = false;
                return 0.0F;
            } else {
                var1 = Mth.clamp(var1, 0.0F, 1.0F);
                float var2 = this.easeOutBack(var1);
                float var3 = Mth.lerp(var2, -12.0F, 0.0F);
                return this.snapToPhysicalPixel(var3);
            }
        } else {
            return 0.0F;
        }
    }

    private float snapToPhysicalPixel(float var1) {
        float var2 = this.minecraft.getWindow() == null ? 1.0F : this.minecraft.getWindow().getGuiScale();
        var2 = Math.max(var2, 1.0F);
        return Math.round(var1 * var2) / var2;
    }

    private float easeOutBack(float var1) {
        float var2 = 1.70158F;
        float var3 = 2.70158F;
        float var4 = var1 - 1.0F;
        return 1.0F + 2.70158F * var4 * var4 * var4 + 1.70158F * var4 * var4;
    }

    private float getSidebarAnimationProgress() {
        float var1 = (float)(System.nanoTime() - this.sidebarAnimationStartNanos) / 5.0E8F;
        float var2 = Mth.clamp(var1, 0.0F, 1.0F);
        return 1.0F - (float)Math.pow(1.0F - var2, 3.0);
    }

    public void onClear() {
        this.tabs.clear();
        this.selectedTab = Optional.empty();
        this.updateSearchBoxVisibility();
    }

    @Nullable
    public AdvancementReloadedWidget getAdvancementWidget(AdvancementNode var1) {
        AdvancementReloadedTab var2 = this.getTab(var1);
        return var2 == null ? null : var2.getWidget(var1.holder());
    }

    @Nullable
    private AdvancementReloadedTab getTab(AdvancementNode var1) {
        AdvancementNode var2 = var1.root();
        return this.tabs.get(var2.holder());
    }

    public void onAddAdvancementRoot(AdvancementNode var1) {
        AdvancementReloadedTab var2 = AdvancementReloadedTab.create(this.minecraft, this, this.tabs.size(), var1);
        if (var2 != null) {
            this.tabs.put(var1.holder(), var2);
            this.sortTabs();
            this.updateSearchBoxVisibility();
            this.restoreTabView(var2);
            String var3 = Memory.getTabId();
            if (var3 != null && var1.holder().id().toString().equals(var3)) {
                this.advancementHandler.setSelectedTab(var1.holder(), true);
                Memory.clearTabId();
            }

            this.restoreSelectedWidget(var1);
        }
    }

    public void onAddAdvancementTask(AdvancementNode var1) {
        AdvancementReloadedTab var2 = this.getTab(var1);
        if (var2 != null) {
            var2.addAdvancement(var1);
            this.restoreSelectedWidget(var1);
        }
    }

    private void restoreSelectedWidget(AdvancementNode var1) {
        if (this.selectedWidget == null) {
            String var2 = Memory.getWidgetId();
            if (var2 != null && var1.holder().id().toString().equals(var2)) {
                AdvancementReloadedWidget var3 = this.getAdvancementWidget(var1);
                if (var3 != null) {
                    this.setSelectedWidget(var3);
                }
            }
        }
    }

    private void rememberSelectedTabView() {
        this.selectedTab.ifPresent(var0 -> Memory.setTabView(var0.getRoot().holder().id().toString(), var0.getOriginX(), var0.getOriginY(), var0.getZoom()));
    }

    private void restoreTabView(AdvancementReloadedTab var1) {
        String var2 = var1.getRoot().holder().id().toString();
        if (Memory.hasTabView(var2)) {
            var1.setView(Memory.getTabOriginX(), Memory.getTabOriginY(), Memory.getTabZoom());
        }
    }

    @Override
    public void onAdvancementsUpdated() {
        this.rememberSelectedTabView();
        Optional var2 = this.selectedTab.map(var0 -> var0.getRoot().holder().id());
        Identifier var3 = this.selectedWidget != null ? this.selectedWidget.getAdvancementId() : null;
        this.tabs.clear();
        this.selectedTab = Optional.empty();
        this.selectedWidget = null;
        AdvancementTree var4 = this.advancementHandler.tree();

        for (AdvancementNode var6 : var4.roots()) {
            this.onAddAdvancementRoot(var6);
        }

        for (AdvancementNode var8 : var4.tasks()) {
            this.onAddAdvancementTask(var8);
        }

        this.advancementHandler.progress().forEach((var2x, var3x) -> {
            AdvancementNode var4x = var4.get(var2x);
            if (var4x != null) {
                this.onUpdateAdvancementProgress(var4x, var3x);
            }
        });
        if (this.selectedTab.isEmpty()) {
            var2.<AdvancementNode>map(var1x -> var4.get(var1x)).map(var1x -> this.tabs.get(var1x.holder())).ifPresent(this::setSelectedTab);
        }

        AdvancementNode var1;
        if (this.selectedWidget == null && var3 != null && (var1 = var4.get(var3)) != null) {
            this.selectedWidget = this.getAdvancementWidget(var1);
        }

        this.onSearchTextChanged(this.searchText);
        this.updateSearchBoxVisibility();
    }

    @Override
    public void onAdvancementsCleared() {
        this.selectedTab.ifPresent(var0 -> Memory.setTabId(var0.getRoot().holder().id().toString()));
        this.tabs.clear();
        this.selectedTab = Optional.empty();
        this.updateSearchBoxVisibility();
    }

    private void onSearchTextChanged(String var1) {
        this.searchText = var1;
        this.updateSearchState();

        for (AdvancementReloadedTab var3 : this.tabs.values()) {
            var3.updateDoesWidgetMatchSearch();
        }

        this.initClickableRegions();
    }

    public boolean isSearching() {
        return this.isSearching;
    }

    public String getSearchText() {
        return this.searchText;
    }
}
