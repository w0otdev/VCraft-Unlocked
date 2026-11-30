package com.vcraft.reborn.client.particles.world;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.motion.Ease;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.util.LightmapUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

@Environment(EnvType.CLIENT)
public final class EnchantingTableGlyphField extends WorldEffect {
    private static final EnchantingTableGlyphField INSTANCE = new EnchantingTableGlyphField();
    private static final Identifier RING_TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/enchant.png");
    private static final Identifier GLYPH_TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/galactic_alphabet.png");
    private static final double RANGE = 6.5;
    private static final int MAX_GLYPHS = 40;
    private static final int ATLAS = 5;
    private static final int WIND_UP_TICKS = 30;
    private static final float WIND_UP_DEGREES = 288.0F;
    private static final int FORGET_TICKS = 60;
    private final Set<BlockPos> tables = new HashSet<>();
    private final Map<BlockPos, EnchantingTableGlyphField.Field> fields = new HashMap<>();

    private EnchantingTableGlyphField() {
    }

    public static EnchantingTableGlyphField getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "enchanting_table_glyph";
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
        this.tables.clear();
        this.fields.clear();
    }

    @Override
    protected void onChunkLoad(ClientLevel var1, LevelChunk var2) {
        for (BlockEntity var4 : var2.getBlockEntities().values()) {
            if (var4 instanceof EnchantingTableBlockEntity) {
                this.tables.add(var4.getBlockPos().immutable());
            }
        }
    }

    @Override
    protected void onChunkUnload(ClientLevel var1, LevelChunk var2) {
        int var3 = var2.getPos().x();
        int var4 = var2.getPos().z();
        this.tables.removeIf(var2x -> SectionPos.blockToSectionCoord(var2x.getX()) == var3 && SectionPos.blockToSectionCoord(var2x.getZ()) == var4);
    }

    public void onBlockUpdated(ClientLevel var1, BlockPos var2, BlockState var3, BlockState var4) {
        if (this.enabled()) {
            if (var4.is(Blocks.ENCHANTING_TABLE)) {
                this.tables.add(var2.immutable());
            } else if (var3.is(Blocks.ENCHANTING_TABLE)) {
                this.tables.remove(var2);
            }
        }
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        LocalPlayer var3 = var1.player;
        if (var3 != null) {
            for (BlockPos var5 : this.tables) {
                if (isActive(var2, var3, var5) && !this.fields.containsKey(var5)) {
                    this.fields.put(var5, newField());
                }
            }
        }

        Iterator var10 = this.fields.entrySet().iterator();

        while (var10.hasNext()) {
            Entry var11 = (Entry)var10.next();
            BlockPos var6 = (BlockPos)var11.getKey();
            EnchantingTableGlyphField.Field var7 = (EnchantingTableGlyphField.Field)var11.getValue();
            boolean var8 = var3 != null && this.tables.contains(var6) && isActive(var2, var3, var6);
            tickField(var6, var7, var8);
            int var9 = var7.idleTicks = !var8 && !(var7.progress > 0.0F) && var7.glyphs.isEmpty() ? var7.idleTicks + 1 : 0;
            if (var7.idleTicks > 60) {
                var10.remove();
            }
        }
    }

    private static boolean isActive(ClientLevel var0, LocalPlayer var1, BlockPos var2) {
        return LightmapUtil.hasLoadedChunk(var0, var2)
            && var0.getBlockState(var2).is(Blocks.ENCHANTING_TABLE)
            && var1.distanceToSqr(var2.getX() + 0.5, var2.getY() + 0.75, var2.getZ() + 0.5) <= 42.25;
    }

    private static EnchantingTableGlyphField.Field newField() {
        EnchantingTableGlyphField.Field var0 = new EnchantingTableGlyphField.Field();
        var0.angle = var0.prevAngle = Fx.RANDOM.nextFloat() * 360.0F;
        var0.spin = Fx.range(1.2F, 2.5F) * (Fx.RANDOM.nextBoolean() ? 1.0F : -1.0F);
        return var0;
    }

    private static void tickField(BlockPos var0, EnchantingTableGlyphField.Field var1, boolean var2) {
        var1.prevProgress = var1.progress;
        var1.prevAngle = var1.angle;
        if (var2 && var1.progress == 0.0F) {
            var1.windUpAge = 0;
        }

        var1.progress = var2 ? Math.min(1.0F, var1.progress + 0.08F) : Math.max(0.0F, var1.progress - 0.05F);
        var1.angle = var1.angle + var1.spin;
        if (var1.windUpAge < 30) {
            var1.windUpAge++;
        }

        double var3 = var0.getX() + 0.5;
        double var5 = var0.getY() + 0.95;
        double var7 = var0.getZ() + 0.5;
        if (var2) {
            var1.accumulator = var1.accumulator + var1.progress * 0.2F;

            while (var1.accumulator >= 1.0F) {
                var1.accumulator--;
                if (var1.glyphs.size() < 40) {
                    var1.glyphs.add(newGlyph(var3, var5, var7));
                }
            }
        } else {
            var1.accumulator = Math.max(0.0F, var1.accumulator - 0.2F);
        }

        var1.glyphs.removeIf(var6 -> {
            var6.ox = var6.x;
            var6.oy = var6.y;
            var6.oz = var6.z;
            var6.vx = var6.vx + ((var3 - var6.x) * 0.0025 + Fx.signed(0.005F));
            var6.vz = var6.vz + ((var7 - var6.z) * 0.0025 + Fx.signed(0.005F));
            double var7x = var5 + 0.4 * Mth.sin((var6.phase + var6.age) * 0.05F);
            var6.vy = var6.vy + ((var7x - var6.y) * 0.04 + Fx.signed(0.002F));
            var6.vx *= 0.92;
            var6.vz *= 0.92;
            var6.vy *= 0.9;
            var6.x = var6.x + var6.vx;
            var6.y = var6.y + var6.vy;
            var6.z = var6.z + var6.vz;
            var6.rotation = var6.rotation + var6.spin;
            return ++var6.age >= var6.life;
        });
    }

    private static EnchantingTableGlyphField.Glyph newGlyph(double var0, double var2, double var4) {
        EnchantingTableGlyphField.Glyph var6 = new EnchantingTableGlyphField.Glyph();
        var6.x = var6.ox = var0 + (Fx.RANDOM.nextInt(3) - 1) + Fx.signed(0.5F);
        var6.y = var6.oy = var2 + Fx.signed(0.2F);
        var6.z = var6.oz = var4 + (Fx.RANDOM.nextInt(3) - 1) + Fx.signed(0.5F);
        double var7 = var6.x - var0;
        double var9 = var6.z - var4;
        double var11 = Math.max(0.001, Math.sqrt(var7 * var7 + var9 * var9));
        float var13 = Fx.range(0.01F, 0.03F);
        var6.vx = -var9 / var11 * var13 + Fx.signed(0.003F);
        var6.vz = var7 / var11 * var13 + Fx.signed(0.003F);
        var6.vy = Fx.signed(0.01F);
        var6.phase = Fx.RANDOM.nextFloat() * 360.0F;
        var6.rotation = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
        var6.spin = Fx.signed(4.0F) * (float) (Math.PI / 180.0);
        var6.life = 35 + Fx.RANDOM.nextInt(36);
        var6.alpha = Fx.range(0.65F, 0.95F);
        var6.r = Fx.range(0.55F, 0.7F);
        var6.g = Fx.range(0.8F, 0.95F);
        var6.tile = Fx.RANDOM.nextInt(25);
        return var6;
    }

    @Override
    protected void render(Frame var1) {
        if (!this.fields.isEmpty()) {
            VertexConsumer var2 = null;
            VertexConsumer var3 = null;
            float var4 = var1.partialTick;

            for (Entry var6 : this.fields.entrySet()) {
                BlockPos var9 = (BlockPos)var6.getKey();
                EnchantingTableGlyphField.Field var10 = (EnchantingTableGlyphField.Field)var6.getValue();
                float var11 = Mth.lerp(var4, var10.prevProgress, var10.progress);
                if (var11 > 0.0F) {
                    if (var2 == null) {
                        var2 = var1.additive(RING_TEXTURE);
                    }

                    float var12 = Math.signum(var10.spin) * 288.0F * Ease.outCubic(Math.min(1.0F, (var10.windUpAge + var4) / 30.0F));
                    float var13 = (Mth.lerp(var4, var10.prevAngle, var10.angle) + var12) * (float) (Math.PI / 180.0);
                    float var8 = 0.65F + 0.25F * var11;
                    int var14 = (int)(0.75F * var8 * 255.0F) << 16 | (int)(0.95F * var8 * 255.0F) << 8 | 0xFF;
                    float var7 = (0.25F + 0.65F * var11) * var11;
                    Quads.flat(var1, var2, var9.getX() + 0.5, var9.getY() + 0.02, var9.getZ() + 0.5, 1.5F, var13, var14, var7, 0.0F, 0.0F, 1.0F, 1.0F, 15728880);
                }

                for (EnchantingTableGlyphField.Glyph var21 : var10.glyphs) {
                    if (var3 == null) {
                        var3 = var1.additive(GLYPH_TEXTURE);
                    }

                    float var19 = var21.age + var4;
                    float var22 = Math.min(1.0F, var19 / var21.life);
                    float var18 = 0.1F * Ease.outCubic(var19 / 8.0F);
                    int var15 = (int)(var21.r * 255.0F) << 16 | (int)(var21.g * 255.0F) << 8 | 0xFF;
                    float var16 = var21.tile % 5 / 5.0F;
                    float var17 = var21.tile / 5 / 5.0F;
                    Quads.billboard(
                        var1,
                        var3,
                        Mth.lerp(var4, var21.ox, var21.x),
                        Mth.lerp(var4, var21.oy, var21.y),
                        Mth.lerp(var4, var21.oz, var21.z),
                        var18,
                        var21.rotation + var21.spin * var4,
                        var15,
                        var21.alpha * (1.0F - var22 * var22),
                        var16,
                        var17,
                        var16 + 0.2F,
                        var17 + 0.2F,
                        15728880
                    );
                }
            }
        }
    }

    private static final class Field {
        float progress;
        float prevProgress;
        float angle;
        float prevAngle;
        float spin;
        int windUpAge = 30;
        float accumulator;
        int idleTicks;
        final List<EnchantingTableGlyphField.Glyph> glyphs = new ArrayList<>();
    }

    private static final class Glyph {
        double x;
        double y;
        double z;
        double ox;
        double oy;
        double oz;
        double vx;
        double vy;
        double vz;
        float phase;
        float rotation;
        float spin;
        float alpha;
        float r;
        float g;
        int tile;
        int age;
        int life;
    }
}
