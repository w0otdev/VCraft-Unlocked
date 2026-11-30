package com.vcraft.reborn.client.util;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;

/** Client-thread cache with constant-time ID lookup and reusable read-only list views. */
public final class EntityRenderCache {
    private static final Int2ObjectOpenHashMap<Entity> BY_ID = new Int2ObjectOpenHashMap<>();
    private static final List<Entity> ENTITIES = new ArrayList<>();
    private static final List<LivingEntity> LIVING = new ArrayList<>();
    private static final List<AbstractClientPlayer> PLAYERS = new ArrayList<>();
    private static final List<ItemEntity> ITEMS = new ArrayList<>();
    private static final List<Creeper> CREEPERS = new ArrayList<>();
    private static final List<ThrownEnderpearl> ENDER_PEARLS = new ArrayList<>();
    private static final List<ThrownTrident> TRIDENTS = new ArrayList<>();
    private static final List<Entity> ENTITIES_VIEW = Collections.unmodifiableList(ENTITIES);
    private static final List<LivingEntity> LIVING_VIEW = Collections.unmodifiableList(LIVING);
    private static final List<AbstractClientPlayer> PLAYERS_VIEW = Collections.unmodifiableList(PLAYERS);
    private static final List<ItemEntity> ITEMS_VIEW = Collections.unmodifiableList(ITEMS);
    private static final List<Creeper> CREEPERS_VIEW = Collections.unmodifiableList(CREEPERS);
    private static final List<ThrownEnderpearl> PEARLS_VIEW = Collections.unmodifiableList(ENDER_PEARLS);
    private static final List<ThrownTrident> TRIDENTS_VIEW = Collections.unmodifiableList(TRIDENTS);
    private static ClientLevel level;

    private EntityRenderCache() {}

    public static void onEntityAdded(ClientLevel currentLevel, Entity entity) {
        if (currentLevel != level) {
            clear();
            level = currentLevel;
        }
        if (BY_ID.putIfAbsent(entity.getId(), entity) != null) return;
        ENTITIES.add(entity);
        if (entity instanceof LivingEntity living) LIVING.add(living);
        if (entity instanceof AbstractClientPlayer player) PLAYERS.add(player);
        if (entity instanceof ItemEntity item) ITEMS.add(item);
        if (entity instanceof Creeper creeper) CREEPERS.add(creeper);
        if (entity instanceof ThrownEnderpearl pearl) ENDER_PEARLS.add(pearl);
        if (entity instanceof ThrownTrident trident) TRIDENTS.add(trident);
    }

    public static void onEntityRemoved(ClientLevel currentLevel, int id) {
        if (currentLevel != level) return;
        Entity entity = BY_ID.remove(id);
        if (entity == null) return;
        // ArrayList removal preserves the original iteration/render order.
        ENTITIES.remove(entity);
        if (entity instanceof LivingEntity) LIVING.remove(entity);
        if (entity instanceof AbstractClientPlayer) PLAYERS.remove(entity);
        if (entity instanceof ItemEntity) ITEMS.remove(entity);
        if (entity instanceof Creeper) CREEPERS.remove(entity);
        if (entity instanceof ThrownEnderpearl) ENDER_PEARLS.remove(entity);
        if (entity instanceof ThrownTrident) TRIDENTS.remove(entity);
    }

    public static void clear() {
        level = null;
        BY_ID.clear();
        ENTITIES.clear();
        LIVING.clear();
        PLAYERS.clear();
        ITEMS.clear();
        CREEPERS.clear();
        ENDER_PEARLS.clear();
        TRIDENTS.clear();
    }

    public static List<Entity> entities() { return ENTITIES_VIEW; }
    public static List<LivingEntity> livingEntities() { return LIVING_VIEW; }
    public static List<AbstractClientPlayer> players() { return PLAYERS_VIEW; }
    public static List<ItemEntity> itemEntities() { return ITEMS_VIEW; }
    public static List<Creeper> creepers() { return CREEPERS_VIEW; }
    public static List<ThrownEnderpearl> enderPearls() { return PEARLS_VIEW; }
    public static List<ThrownTrident> tridents() { return TRIDENTS_VIEW; }
}
