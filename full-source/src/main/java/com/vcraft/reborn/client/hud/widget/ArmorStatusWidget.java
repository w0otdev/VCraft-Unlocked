package com.vcraft.reborn.client.hud.widget;

import com.vcraft.reborn.client.hud.manager.HudConfig;
import com.vcraft.reborn.client.hud.manager.HudWidget;
import com.vcraft.reborn.client.hud.util.HudDraw;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@Environment(EnvType.CLIENT)
public final class ArmorStatusWidget extends HudWidget {
    static final Identifier BADGE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/hud/durability/exclamation_marks.png");
    static final Identifier BADGE_FLASH = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/hud/durability/exclamation_marks_flash.png");
    static final int LOW_DURABILITY_COLOR = -43691;
    private static final EquipmentSlot[] SLOTS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static ItemStack[] preview;
    private static final int ROW_HEIGHT = 18;
    private static final int ICON = 16;
    private static final int TEXT_GAP = 3;
    private static final int BADGE_SIZE = 7;
    private static final int BADGE_TEXTURE = 22;
    private static final long BADGE_FLASH_MS = 250L;

    private static ItemStack[] preview() {
        if (preview == null) {
            preview = new ItemStack[]{
                new ItemStack(Items.NETHERITE_HELMET),
                new ItemStack(Items.NETHERITE_CHESTPLATE),
                new ItemStack(Items.NETHERITE_LEGGINGS),
                new ItemStack(Items.NETHERITE_BOOTS)
            };
        }

        return preview;
    }

    public ArmorStatusWidget() {
        super("armor_status", "Armor Status");
        this.fallbackLayout(0.01F, 0.01F, null, false);
    }

    static String durabilityText(ItemStack var0, HudConfig.ArmorDurabilityDisplay var1) {
        if (var1 != HudConfig.ArmorDurabilityDisplay.NONE && hasDurability(var0)) {
            int var2 = var0.getMaxDamage();
            int var3 = var2 - var0.getDamageValue();
            return var1 == HudConfig.ArmorDurabilityDisplay.PERCENT ? Math.round(var3 * 100.0F / var2) + "%" : var3 + "/" + var2;
        } else {
            return null;
        }
    }

    static boolean hasDurability(ItemStack var0) {
        return !var0.isEmpty() && var0.isDamageableItem() && var0.getMaxDamage() > 0;
    }

    static boolean isLowDurability(ItemStack var0) {
        if (!hasDurability(var0)) {
            return false;
        }

        int var1 = var0.getMaxDamage();
        return var1 - var0.getDamageValue() < var1 * 0.1F;
    }

    static void drawLowDurabilityBadge(GuiGraphicsExtractor var0, int var1, int var2) {
        Identifier var3 = System.currentTimeMillis() / 250L % 2L == 0L ? BADGE : BADGE_FLASH;
        var0.blit(RenderPipelines.GUI_TEXTURED, var3, var1, var2, 0.0F, 0.0F, 7, 7, 22, 22, 22, 22);
    }

    @Override
    public int getWidth() {
        Font var1 = mc().font;
        HudConfig.ArmorDurabilityDisplay var2 = this.config().armorDurabilityDisplay();
        LocalPlayer var3 = mc().player;
        int var4 = 16;

        for (int var5 = 0; var5 < SLOTS.length; var5++) {
            ItemStack var6 = var3 == null ? ItemStack.EMPTY : var3.getItemBySlot(SLOTS[var5]);
            if (var6.isEmpty()) {
                var6 = preview()[var5];
            }

            var4 = Math.max(var4, rowWidth(var1, durabilityText(var6, var2)));
        }

        return var4;
    }

    @Override
    public int getHeight() {
        return SLOTS.length * 18;
    }

    @Override
    public int editorBoundsX() {
        return -3;
    }

    @Override
    public int editorBoundsWidth() {
        return this.getWidth() + 8;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        List var3 = this.wornArmor();
        if (!var3.isEmpty()) {
            this.drawRows(var1, var3);
        }
    }

    @Override
    public void extractEditorRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        List var3 = this.wornArmor();
        if (var3.isEmpty()) {
            this.renderPreviewContent(var1);
        } else {
            this.drawRows(var1, var3);
        }
    }

    @Override
    protected void renderPreviewContent(GuiGraphicsExtractor var1) {
        LocalPlayer var2 = mc().player;
        ArrayList var3 = new ArrayList(SLOTS.length);

        for (int var4 = 0; var4 < SLOTS.length; var4++) {
            ItemStack var5 = var2 == null ? ItemStack.EMPTY : var2.getItemBySlot(SLOTS[var4]);
            var3.add(var5.isEmpty() ? preview()[var4] : var5);
        }

        this.drawRows(var1, var3);
    }

    private List<ItemStack> wornArmor() {
        LocalPlayer var1 = mc().player;
        ArrayList var2 = new ArrayList(SLOTS.length);
        if (var1 == null) {
            return var2;
        }

        for (EquipmentSlot var6 : SLOTS) {
            ItemStack var7 = var1.getItemBySlot(var6);
            if (!var7.isEmpty()) {
                var2.add(var7);
            }
        }

        return var2;
    }

    private void drawRows(GuiGraphicsExtractor var1, List<ItemStack> var2) {
        HudConfig.WidgetConfig var3 = this.config();
        HudConfig.ArmorDurabilityDisplay var4 = var3.armorDurabilityDisplay();
        Font var5 = mc().font;

        for (int var6 = 0; var6 < var2.size(); var6++) {
            ItemStack var7 = (ItemStack)var2.get(var6);
            int var8 = var6 * 18;
            String var9 = durabilityText(var7, var4);
            int var10 = rowWidth(var5, var9);
            if (var3.showBackground) {
                HudDraw.pill(var1, -3, var8, var10 + (var9 != null ? 5 : 3), var8 + 16, var3.backgroundColor);
            }

            var1.item(var7, 0, var8);
            var1.itemDecorations(var5, var7, 0, var8);
            boolean var11 = isLowDurability(var7);
            if (var11) {
                drawLowDurabilityBadge(var1, -3, var8 - 3);
            }

            if (var9 != null) {
                int var12 = var11 ? -43691 : var3.textColor;
                var1.text(var5, var9, 19, var8 + 3 + 1, var12, true);
            }
        }
    }

    private static int rowWidth(Font var0, String var1) {
        return var1 == null ? 16 : 19 + var0.width(var1);
    }
}
