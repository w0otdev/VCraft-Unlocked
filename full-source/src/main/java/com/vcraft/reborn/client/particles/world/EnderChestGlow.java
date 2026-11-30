package com.vcraft.reborn.client.particles.world;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.util.LightmapUtil;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

@Environment(EnvType.CLIENT)
public final class EnderChestGlow extends WorldEffect {
    private static final EnderChestGlow INSTANCE = new EnderChestGlow();
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/chest.png");
    private static final int COLOR = 10040319;
    private static final float HALF = 0.313F;
    private static final float HEIGHT = 1.252F;
    private static final int FORGET_TICKS = 60;
    private final Map<BlockPos, EnderChestGlow.Chest> chests = new HashMap<>();

    private EnderChestGlow() {
    }

    public static EnderChestGlow getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "ender_chest_glow";
    }

    @Override
    public boolean enabled() {
        if (!super.enabled()) {
            return false;
        }

        Config.get();
        return Config.worldScansEnabled();
    }

    @Override
    protected boolean tracksChunks() {
        return true;
    }

    @Override
    protected void clear() {
        this.chests.clear();
    }

    @Override
    protected void onChunkLoad(ClientLevel var1, LevelChunk var2) {
        for (BlockEntity var4 : var2.getBlockEntities().values()) {
            if (var4 instanceof EnderChestBlockEntity) {
                this.chests.computeIfAbsent(var4.getBlockPos().immutable(), var0 -> new EnderChestGlow.Chest());
            }
        }
    }

    @Override
    protected void onChunkUnload(ClientLevel var1, LevelChunk var2) {
        int var3 = var2.getPos().x();
        int var4 = var2.getPos().z();
        this.chests.keySet().removeIf(var2x -> SectionPos.blockToSectionCoord(var2x.getX()) == var3 && SectionPos.blockToSectionCoord(var2x.getZ()) == var4);
    }

    public void onBlockUpdated(ClientLevel var1, BlockPos var2, BlockState var3, BlockState var4) {
        if (this.enabled() && var4.is(Blocks.ENDER_CHEST)) {
            this.chests.computeIfAbsent(var2.immutable(), var0 -> new EnderChestGlow.Chest());
        }
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        Iterator var3 = this.chests.entrySet().iterator();

        while (var3.hasNext()) {
            Entry var5 = (Entry)var3.next();
            EnderChestGlow.Chest var6 = (EnderChestGlow.Chest)var5.getValue();
            var6.prevAlpha = var6.alpha;
            BlockPos var7 = (BlockPos)var5.getKey();
            BlockEntity var4;
            if (LightmapUtil.hasLoadedChunk(var2, var7) && (var4 = var2.getBlockEntity(var7)) instanceof EnderChestBlockEntity) {
                EnderChestBlockEntity var8 = (EnderChestBlockEntity)var4;
                var6.goneTicks = 0;
                float var9 = var8.getOpenNess(1.0F);
                var6.alpha = var9 > 0.0F ? Math.min(var9, var6.alpha + 0.08F) : 0.0F;
            } else {
                var6.alpha = Math.max(0.0F, var6.alpha - 0.1F);
                if (var6.alpha == 0.0F && ++var6.goneTicks > 60) {
                    var3.remove();
                }
            }
        }
    }

    @Override
    protected void render(Frame var1) {
        VertexConsumer var2 = null;

        for (Entry var4 : this.chests.entrySet()) {
            EnderChestGlow.Chest var6 = (EnderChestGlow.Chest)var4.getValue();
            float var7 = Mth.lerp(var1.partialTick, var6.prevAlpha, var6.alpha);
            BlockPos var5;
            if (!(var7 <= 0.0F) && var1.within((var5 = (BlockPos)var4.getKey()).getX() + 0.5, var5.getY() + 0.75, var5.getZ() + 0.5, 48.0)) {
                if (var2 == null) {
                    var2 = var1.additive(TEXTURE);
                }

                Quads.openBox(var1, var2, var5.getX() + 0.5, var5.getY() + 0.124, var5.getZ() + 0.5, 0.313F, 1.252F, 10040319, var7);
            }
        }
    }

    private static final class Chest {
        float alpha;
        float prevAlpha;
        int goneTicks;
    }
}
