package com.vcraft.reborn.client.particles.entity;

import com.vcraft.reborn.client.particles.FxClock;
import com.vcraft.reborn.client.particles.WorldEffect;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

@Environment(EnvType.CLIENT)
public final class SoulFire extends WorldEffect {
    private static final SoulFire INSTANCE = new SoulFire();
    private static final SpriteId SOUL_FIRE_0 = new SpriteId(ModelBakery.FIRE_0.atlasLocation(), Identifier.withDefaultNamespace("block/soul_fire_0"));
    private static final SpriteId SOUL_FIRE_1 = new SpriteId(ModelBakery.FIRE_1.atlasLocation(), Identifier.withDefaultNamespace("block/soul_fire_1"));
    private static final int STYLE_UNKNOWN = 0;
    private static final int STYLE_NORMAL = 1;
    private static final int STYLE_SOUL = 2;
    private static final int FORGET_TICKS = 40;
    private final Int2LongOpenHashMap styles = new Int2LongOpenHashMap();

    private SoulFire() {
    }

    public static SoulFire getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "";
    }

    @Override
    public boolean enabled() {
        return true;
    }

    @Override
    protected void clear() {
        this.styles.clear();
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        if (FxClock.ticks() % 40 == 0 && !this.styles.isEmpty()) {
            long var3 = FxClock.ticks();
            this.styles.values().removeIf(var2x -> var3 - (var2x >> 2) > 40L);
        }
    }

    public static boolean isSoulFire(Entity var0, boolean var1) {
        return INSTANCE.resolve(var0, var1);
    }

    private boolean resolve(Entity var1, boolean var2) {
        int var3 = var1.getId();
        if (!var2) {
            this.styles.remove(var3);
            return false;
        }

        long var4 = FxClock.ticks();
        long var6 = this.styles.getOrDefault(var3, -1L);
        if (var6 >= 0L && var6 >> 2 == var4) {
            return (var6 & 3L) == 2L;
        }

        int var8 = probe(var1);
        if (var8 == 0) {
            var8 = var6 >= 0L ? (int)(var6 & 3L) : 1;
        }

        this.styles.put(var3, var4 << 2 | var8);
        return var8 == 2;
    }

    private static int probe(Entity var0) {
        AABB var1 = var0.getBoundingBox().inflate(0.1, 0.05, 0.1).expandTowards(0.0, -0.2, 0.0);
        MutableBlockPos var2 = new MutableBlockPos();
        boolean var3 = false;

        for (int var4 = Mth.floor(var1.minX); var4 <= Mth.floor(var1.maxX); var4++) {
            for (int var5 = Mth.floor(var1.minY); var5 <= Mth.floor(var1.maxY); var5++) {
                for (int var6 = Mth.floor(var1.minZ); var6 <= Mth.floor(var1.maxZ); var6++) {
                    BlockState var7 = var0.level().getBlockState(var2.set(var4, var5, var6));
                    if (var7.is(Blocks.SOUL_FIRE) || var7.is(Blocks.SOUL_CAMPFIRE) && CampfireBlock.isLitCampfire(var7)) {
                        return 2;
                    }

                    if (var7.is(Blocks.FIRE) || var7.is(Blocks.CAMPFIRE) && CampfireBlock.isLitCampfire(var7)) {
                        var3 = true;
                    }
                }
            }
        }

        return var3 ? 1 : 0;
    }

    public static TextureAtlasSprite soulSprite0(AtlasManager var0) {
        return var0.get(SOUL_FIRE_0);
    }

    public static TextureAtlasSprite soulSprite1(AtlasManager var0) {
        return var0.get(SOUL_FIRE_1);
    }
}
