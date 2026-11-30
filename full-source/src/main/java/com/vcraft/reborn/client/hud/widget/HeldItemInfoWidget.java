package com.vcraft.reborn.client.hud.widget;

import com.vcraft.reborn.client.hud.manager.HudConfig;
import com.vcraft.reborn.client.hud.manager.HudWidget;
import com.vcraft.reborn.client.hud.util.HudDraw;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

@Environment(EnvType.CLIENT)
public final class HeldItemInfoWidget extends HudWidget {
    private static final int PAD = 3;
    private static final int BG_PAD_Y = 1;
    private static final int OVERHANG = 1;
    private static final int ICON = 16;
    private static final int TEXT_GAP = 4;
    private static final int LINE_GAP = 1;
    private static final int ENCHANT_COLOR = -43521;
    private static final int NAME_COLOR = -1;
    private final InteractionHand hand;
    private final boolean mainHand;
    private ItemStack previewStack;
    private final List<String> previewEnchantments;

    public HeldItemInfoWidget(InteractionHand var1) {
        super(
            var1 == InteractionHand.MAIN_HAND ? "main_hand_item_info" : "off_hand_item_info",
            var1 == InteractionHand.MAIN_HAND ? "Main Hand Item" : "Off Hand Item"
        );
        this.hand = var1;
        boolean var2 = var1 == InteractionHand.MAIN_HAND;
        this.mainHand = var2;
        this.previewEnchantments = var2 ? List.of("Sharpness V", "Unbreaking III") : List.of("Unbreaking III");
        this.fallbackLayout(0.6F, var2 ? 0.68F : 0.78F, true, false);
    }

    @Override
    public int getWidth() {
        return width(mc().font, this.previewLines());
    }

    @Override
    public int getHeight() {
        return height(this.previewLines());
    }

    private List<HeldItemInfoWidget.Line> previewLines() {
        ItemStack var1 = this.heldStack();
        if (var1.isEmpty()) {
            var1 = this.previewStack();
        }

        return this.lines(var1, true);
    }

    private static int width(Font var0, List<HeldItemInfoWidget.Line> var1) {
        int var2 = 0;

        for (HeldItemInfoWidget.Line var4 : var1) {
            var2 = Math.max(var2, var0.width(var4.text()));
        }

        return 19 + (var1.isEmpty() ? 0 : 4 + var2) + 3 + 1;
    }

    private static int height(List<HeldItemInfoWidget.Line> var0) {
        return Math.max(16, textBlockHeight(var0)) + 2 + 1;
    }

    private static int textBlockHeight(List<HeldItemInfoWidget.Line> var0) {
        return var0.isEmpty() ? 0 : var0.size() * 9 + (var0.size() - 1) * 1;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        ItemStack var3 = this.heldStack();
        if (!var3.isEmpty()) {
            this.draw(var1, var3, this.lines(var3, false));
        }
    }

    @Override
    public void extractEditorRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        ItemStack var3 = this.heldStack();
        if (var3.isEmpty()) {
            this.renderPreviewContent(var1);
        } else {
            this.draw(var1, var3, this.lines(var3, false));
        }
    }

    @Override
    protected void renderPreviewContent(GuiGraphicsExtractor var1) {
        this.draw(var1, this.previewStack(), this.lines(this.previewStack(), true));
    }

    private ItemStack heldStack() {
        LocalPlayer var1 = mc().player;
        return var1 == null ? ItemStack.EMPTY : var1.getItemInHand(this.hand);
    }

    private List<HeldItemInfoWidget.Line> lines(ItemStack var1, boolean var2) {
        HudConfig.WidgetConfig var4 = this.config();
        ArrayList var5 = new ArrayList();
        if (var4.heldItemDisplayName) {
            var5.add(new HeldItemInfoWidget.Line(var1.getStyledHoverName(), -1));
        }

        String var3;
        if ((var3 = ArmorStatusWidget.durabilityText(var1, var4.armorDurabilityDisplay())) != null) {
            int var6 = ArmorStatusWidget.isLowDurability(var1) ? -43691 : var4.textColor;
            var5.add(new HeldItemInfoWidget.Line(Component.literal(var3), var6));
        }

        if (var4.heldItemDisplayEnchantments) {
            List var9 = enchantmentLines(var1);
            if (var9.isEmpty() && var2) {
                var9 = this.previewEnchantments;
            }

            for (String var8 : var9) {
                var5.add(new HeldItemInfoWidget.Line(Component.literal(var8), -43521));
            }
        }

        return var5;
    }

    private static List<String> enchantmentLines(ItemStack var0) {
        LinkedHashMap var1 = new LinkedHashMap();
        collect(var1, var0.getEnchantments());
        collect(var1, var0.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY));
        ArrayList var2 = new ArrayList(var1.size());

        for (Entry var4 : var1.entrySet()) {
            var2.add(Enchantment.getFullname((Holder<Enchantment>)var4.getKey(), (Integer)var4.getValue()).getString());
        }

        return var2;
    }

    private static void collect(Map<Holder<Enchantment>, Integer> var0, ItemEnchantments var1) {
        for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry var3 : var1.entrySet()) {
            var0.merge((Holder)var3.getKey(), var3.getIntValue(), Math::max);
        }
    }

    private void draw(GuiGraphicsExtractor var1, ItemStack var2, List<HeldItemInfoWidget.Line> var3) {
        HudConfig.WidgetConfig var4 = this.config();
        Font var5 = mc().font;
        int var6 = width(var5, var3);
        int var7 = height(var3);
        if (var4.showBackground) {
            HudDraw.pill(var1, 0, 0, var6, var7, var4.backgroundColor);
        }

        int var8 = Math.max(16, textBlockHeight(var3));
        int var9 = 1 + (var8 - 16) / 2;
        var1.item(var2, 3, var9);
        var1.itemDecorations(var5, var2, 3, var9);
        if (ArmorStatusWidget.isLowDurability(var2)) {
            ArmorStatusWidget.drawLowDurabilityBadge(var1, 0, var9 - 3);
        }

        if (!var3.isEmpty()) {
            byte var10 = 23;
            int var11 = var3.size() == 1 ? 1 + Math.round((var8 - 9) / 2.0F) : 1 + (var8 - textBlockHeight(var3)) / 2;

            for (HeldItemInfoWidget.Line var13 : var3) {
                var1.text(var5, var13.text(), var10, var11, var13.color(), true);
                var11 += 10;
            }
        }
    }

    private ItemStack previewStack() {
        if (this.previewStack == null) {
            this.previewStack = new ItemStack(this.mainHand ? Items.DIAMOND_SWORD : Items.SHIELD);
        }

        return this.previewStack;
    }

    private record Line(Component text, int color) {
    }
}
