package com.vcraft.reborn.client.hud.widget;

import com.vcraft.reborn.client.hud.manager.HudConfig;
import com.vcraft.reborn.client.hud.manager.HudWidget;
import com.vcraft.reborn.client.hud.util.HudDraw;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@Environment(EnvType.CLIENT)
public final class ResourceCounterWidget extends HudWidget {
    public static final String ID = "resource_counter";
    private static final int ROW_HEIGHT = 18;
    private static final int TEXT_X = 20;
    private static final int LOW_COLOR = -43691;
    private static final String EMPTY_TEXT = "No items";
    private final Map<Item, Integer> counts = new LinkedHashMap<>();
    private final Map<Item, ItemStack> icons = new HashMap<>();
    private List<Item> resolved = List.of();
    private List<String> resolvedFrom;
    private ClientLevel countedLevel;
    private long countedTime = Long.MIN_VALUE;

    public ResourceCounterWidget() {
        super("resource_counter", "Resource Counter");
        this.fallbackLayout(0.02F, 0.4F, true, false);
    }

    @Override
    public void onLevelChanged() {
        this.countedLevel = null;
        this.countedTime = Long.MIN_VALUE;
        this.counts.clear();
    }

    private List<String> ids() {
        HudConfig.WidgetConfig var1 = this.config();
        if (var1.resourceCounterItems == null) {
            var1.resourceCounterItems = new ArrayList<>(HudConfig.WidgetConfig.DEFAULT_RESOURCE_ITEMS);
        }

        return var1.resourceCounterItems;
    }

    public List<String> trackedItemIds() {
        return List.copyOf(this.ids());
    }

    private List<Item> items() {
        List var1 = this.ids();
        if (!var1.equals(this.resolvedFrom)) {
            ArrayList var2 = new ArrayList();

            for (String var4 : var1) {
                resolve(var4).filter(var1x -> !var2.contains(var1x)).ifPresent(var2::add);
            }

            this.resolved = List.copyOf(var2);
            this.resolvedFrom = List.copyOf(var1);
            this.countedTime = Long.MIN_VALUE;
        }

        return this.resolved;
    }

    private static Optional<Item> resolve(String var0) {
        Identifier var1 = var0 == null ? null : Identifier.tryParse(var0);
        return var1 == null ? Optional.empty() : BuiltInRegistries.ITEM.getOptional(var1).filter(var0x -> var0x != Items.AIR);
    }

    public boolean addHeldItem() {
        ItemStack var1 = this.heldStack();
        return !var1.isEmpty() && this.addItem(var1.getItem());
    }

    public boolean addItem(Item var1) {
        if (var1 != null && var1 != Items.AIR) {
            String var2 = BuiltInRegistries.ITEM.getKey(var1).toString();
            List var3 = this.ids();

            for (String var5 : var3) {
                if (resolve(var5).orElse(null) == var1) {
                    return false;
                }
            }

            var3.add(var2);
            return true;
        } else {
            return false;
        }
    }

    public boolean removeItem(String var1) {
        return this.ids().remove(var1);
    }

    public void resetTrackedItems() {
        this.config().resourceCounterItems = new ArrayList<>(HudConfig.WidgetConfig.DEFAULT_RESOURCE_ITEMS);
    }

    public ItemStack heldStack() {
        LocalPlayer var1 = mc().player;
        if (var1 == null) {
            return ItemStack.EMPTY;
        }

        ItemStack var2 = var1.getMainHandItem();
        return var2.isEmpty() ? var1.getOffhandItem() : var2;
    }

    public Component displayName(String var1) {
        return resolve(var1).map(var0 -> new ItemStack(var0).getHoverName()).orElse(Component.literal(String.valueOf(var1)));
    }

    private void recount() {
        List var3 = this.items();
        ClientLevel var4 = mc().level;
        long var1 = var4 == null ? Long.MIN_VALUE : var4.getGameTime();
        if (var4 != this.countedLevel || var1 != this.countedTime || !this.counts.keySet().containsAll(var3)) {
            this.countedLevel = var4;
            this.countedTime = var1;
            this.counts.clear();

            for (Item var8 : var3) {
                this.counts.put(var8, 0);
            }

            LocalPlayer var11 = mc().player;
            if (var11 != null) {
                Inventory var12 = var11.getInventory();

                for (int var9 = 0; var9 < var12.getContainerSize(); var9++) {
                    ItemStack var10 = var12.getItem(var9);
                    if (!var10.isEmpty()) {
                        this.counts.computeIfPresent(var10.getItem(), (var1x, var2) -> var2 + var10.getCount());
                    }
                }
            }
        }
    }

    @Override
    public int getWidth() {
        Font var1 = mc().font;
        this.recount();
        List var2 = this.items();
        if (var2.isEmpty()) {
            return var1.width("No items");
        }

        int var3 = 0;

        for (Item var5 : var2) {
            var3 = Math.max(var3, 20 + var1.width(Integer.toString(this.counts.getOrDefault(var5, 0))));
        }

        return var3;
    }

    @Override
    public int getHeight() {
        return Math.max(1, this.items().size()) * 18;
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
        Font var3 = mc().font;
        HudConfig.WidgetConfig var4 = this.config();
        this.recount();
        List var5 = this.items();
        if (var5.isEmpty()) {
            int var12 = var3.width("No items");
            HudDraw.background(var1, var4, -3, 0, var12 + 5, 16);
            var1.text(var3, "No items", 0, 4, -43691, true);
        } else {
            byte var6 = 0;

            for (Item var8 : var5) {
                int var9 = this.counts.getOrDefault(var8, 0);
                String var10 = Integer.toString(var9);
                int var11 = 20 + var3.width(var10);
                HudDraw.background(var1, var4, -3, var6, var11 + 5, var6 + 16);
                var1.item(this.icons.computeIfAbsent(var8, ItemStack::new), 0, var6);
                var1.text(var3, var10, 20, var6 + 4, var9 > 0 ? var4.textColor : -43691, true);
                var6 += 18;
            }
        }
    }
}
