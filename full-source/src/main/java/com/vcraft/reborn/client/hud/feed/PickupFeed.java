package com.vcraft.reborn.client.hud.feed;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

public final class PickupFeed {
    public static final int ROW_HEIGHT = 18;
    private static final int XP_COLOR = 16777045;
    private static final Pattern PLACEHOLDER_NAME = Pattern.compile("(?i)custom\\d*");
    private static final PickupFeed INSTANCE = new PickupFeed();
    private final List<FeedRow> rows = new ArrayList<>();
    private final List<FeedRow> view = Collections.unmodifiableList(this.rows);
    private int capacity = 6;
    private boolean registered;

    private PickupFeed() {
    }

    public static PickupFeed get() {
        return INSTANCE;
    }

    public static void init() {
        INSTANCE.register();
    }

    private void register() {
        if (!this.registered) {
            this.registered = true;
            ClientTickEvents.END_CLIENT_TICK.register(this::tick);
            ClientPlayConnectionEvents.DISCONNECT.register((var1, var2) -> this.clear());
            PickupEvents.LOCAL_PLAYER_PICKUP.register(this::onPickup);
        }
    }

    public List<FeedRow> rows() {
        return this.view;
    }

    public void clear() {
        this.rows.clear();
    }

    void setCapacity(int var1) {
        this.capacity = Math.max(1, var1);

        while (this.rows.size() > this.capacity) {
            this.rows.remove(this.rows.size() - 1);
        }
    }

    private void onPickup(ClientLevel var1, Entity var2, int var3) {
        if (PickupFeedWidget.isActive()) {
            if (var2 instanceof ExperienceOrb var4) {
                if (FeedSettings.includeExperience && var4.getValue() > 0) {
                    this.addExperience(var4.getName(), var4.getValue());
                }
            } else if (var2 instanceof ItemEntity var5) {
                if (FeedSettings.includeItems) {
                    this.addItem(var5.getItem(), var3);
                }
            } else if (var2 instanceof AbstractArrow var6 && FeedSettings.includeArrows) {
                this.addItem(var6.getPickupItemStackOrigin(), var3);
            }
        }
    }

    public void addItem(ItemStack var1, int var2) {
        if (var1 != null && !var1.isEmpty()) {
            int var3 = var2 > 0 ? var2 : var1.getCount();
            FeedSettings.Combine var4 = FeedSettings.combine;
            Component var5 = var4 == FeedSettings.Combine.ALWAYS ? var1.getItemName() : displayName(var1);
            Rarity var6 = var1.getRarity();
            boolean var7 = var1.isEnchanted();
            FeedRow.ItemKey var8 = var4 == FeedSettings.Combine.NEVER
                ? null
                : new FeedRow.ItemKey(var1.getItem(), var6, var7, var4 == FeedSettings.Combine.ALWAYS ? "" : var5.getString());
            FeedRow var9 = this.find(var8);
            if (var9 != null) {
                var9.amount += var3;
                refresh(var9, FeedSettings.itemMergeTicks);
                var9.bumpAge = 0;
            } else {
                int var10 = !FeedSettings.ignoreRarity && var6 != Rarity.COMMON ? rarityColor(var6) : 16777215;
                this.insert(new FeedRow(var8, false, var1.copyWithCount(1), var5, var10, var3, lifetime()));
            }
        }
    }

    public void addExperience(Component var1, int var2) {
        if (var2 > 0) {
            FeedRow.ExperienceKey var3 = FeedSettings.combine == FeedSettings.Combine.NEVER ? null : FeedRow.ExperienceKey.INSTANCE;
            FeedRow var4 = this.find(var3);
            if (var4 != null) {
                var4.amount += var2;
                refresh(var4, FeedSettings.experienceMergeTicks);
            } else {
                this.insert(new FeedRow(var3, true, ItemStack.EMPTY, var1, 16777045, var2, lifetime()));
            }
        }
    }

    private FeedRow find(Object var1) {
        if (var1 == null) {
            return null;
        }

        for (FeedRow var3 : this.rows) {
            if (var1.equals(var3.key)) {
                return var3;
            }
        }

        return null;
    }

    private void insert(FeedRow var1) {
        while (this.rows.size() >= this.capacity) {
            this.rows.remove(this.rows.size() - 1);
        }

        this.rows.add(0, var1);
    }

    private static void refresh(FeedRow var0, int var1) {
        int var2 = Math.max(1, FeedSettings.slideTicks);
        if (FeedSettings.displayTicks > 0 && var0.remaining < var2) {
            float var3 = FeedMotion.easeInCubic(1.0F - (float)Math.max(0, var0.remaining) / var2);
            var0.age = Math.round(var2 * (1.0F - (float)Math.cbrt(var3)));
        }

        if (FeedSettings.displayTicks > 0) {
            var0.remaining = var1;
        }
    }

    private static int lifetime() {
        return FeedSettings.displayTicks > 0 ? FeedSettings.displayTicks + FeedSettings.slideTicks : Integer.MAX_VALUE;
    }

    private void tick(Minecraft var1) {
        if (!this.rows.isEmpty() && !var1.isPaused()) {
            LocalPlayer var2 = var1.player;
            if (var2 == null) {
                this.rows.clear();
            } else {
                boolean var3 = PickupFeedWidget.inventoryCountWanted();
                Iterator var4 = this.rows.iterator();

                while (var4.hasNext()) {
                    FeedRow var5 = (FeedRow)var4.next();
                    var5.age++;
                    var5.lifeTicks++;
                    var5.yAge++;
                    if (var5.bumpAge >= 0) {
                        var5.bumpAge++;
                        if (var5.bumpAge > 18) {
                            var5.bumpAge = -1;
                        }
                    }

                    if (FeedSettings.displayTicks > 0 && --var5.remaining <= 0) {
                        var4.remove();
                    } else if (var3 && !var5.experience) {
                        var5.inventoryCount = countInInventory(var2.getInventory(), var5.icon);
                    }
                }
            }
        }
    }

    private static int countInInventory(Inventory var0, ItemStack var1) {
        int var2 = 0;

        for (int var3 = 0; var3 < var0.getContainerSize(); var3++) {
            ItemStack var4 = var0.getItem(var3);
            if (!var4.isEmpty() && ItemStack.isSameItem(var4, var1)) {
                var2 += var4.getCount();
            }
        }

        return var2;
    }

    static Component displayName(ItemStack var0) {
        Component var1 = var0.get(DataComponents.CUSTOM_NAME);
        return var1 != null && isPlaceholderName(var1.getString()) ? var0.getItemName() : var0.getHoverName();
    }

    static boolean isPlaceholderName(String var0) {
        return var0 != null && PLACEHOLDER_NAME.matcher(var0.trim()).matches();
    }

    static int rarityColor(Rarity var0) {
        ChatFormatting var1 = var0.color();
        TextColor var2 = var1 == null ? null : TextColor.fromLegacyFormat(var1);
        return var2 == null ? 16777215 : var2.getValue() & 16777215;
    }
}
