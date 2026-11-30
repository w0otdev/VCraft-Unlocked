package com.vcraft.reborn.client.hud.feed;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

public final class FeedRow {
    final Object key;
    final boolean experience;
    final ItemStack icon;
    final Component name;
    final int nameColor;
    long amount;
    int age;
    int remaining;
    int bumpAge = -1;
    int lifeTicks;
    float yFrom;
    float yTo;
    int yAge;
    float yPartialOffset;
    boolean placed;
    long cachedAmount = Long.MIN_VALUE;
    int cachedInventory = Integer.MIN_VALUE;
    int cachedFlags = -1;
    String cachedText = "";
    int cachedTextWidth;
    int inventoryCount;

    FeedRow(Object var1, boolean var2, ItemStack var3, Component var4, int var5, long var6, int var8) {
        this.key = var1;
        this.experience = var2;
        this.icon = var3;
        this.name = var4;
        this.nameColor = var5;
        this.amount = var6;
        this.remaining = var8;
    }

    public boolean isExperience() {
        return this.experience;
    }

    public ItemStack icon() {
        return this.icon;
    }

    public long amount() {
        return this.amount;
    }

    enum ExperienceKey {
        INSTANCE;
    }

    record ItemKey(Item item, Rarity rarity, boolean enchanted, String name) {
    }
}
