package com.vcraft.reborn.client.particles.item;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.FxClock;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.util.EntityRenderCache;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;

@Environment(EnvType.CLIENT)
public final class ItemDropGlow extends WorldEffect {
    private static final ItemDropGlow INSTANCE = new ItemDropGlow();
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/glowing.png");
    private static final int EMIT_INTERVAL_TICKS = 3;
    private static final double EMIT_RANGE = 48.0;
    private static final float DT = 0.05F;
    private static final int MAGIC_LIGHT = 14636016;
    private static final int MAGIC_DEEP = 3610533;
    private final Int2IntOpenHashMap lastEmit = new Int2IntOpenHashMap();
    private final List<ItemDropGlow.Spark> sparks = new ArrayList<>();

    private ItemDropGlow() {
    }

    public static ItemDropGlow getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "item_drop_glow";
    }

    @Override
    protected void clear() {
        this.lastEmit.clear();
        this.sparks.clear();
    }

    public void onEntityRemoved(int var1) {
        this.lastEmit.remove(var1);
    }

    public void onLevelChanged() {
        this.clear();
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        this.sparks.removeIf(var0 -> {
            var0.ox = var0.x;
            var0.oy = var0.y;
            var0.oz = var0.z;
            var0.vy += 0.004F;
            var0.x = var0.x + var0.vx * 0.05F;
            var0.y = var0.y + var0.vy * 0.05F;
            var0.z = var0.z + var0.vz * 0.05F;
            var0.vx *= 0.96F;
            var0.vz *= 0.96F;
            var0.rotation = var0.rotation + var0.spin;
            return ++var0.age >= var0.life;
        });
        Entity var3 = var1.getCameraEntity();
        if (var3 != null) {
            int var4 = FxClock.ticks();
            Config.get();
            int var5 = Config.particleLimit(640, 160);

            for (ItemEntity var7 : EntityRenderCache.itemEntities()) {
                if (var7 != null && !var7.isRemoved() && !(var7.distanceToSqr(var3) > 1024.0) && !var7.isInWater()) {
                    double var10 = var7.getDeltaMovement().y;
                    int var8;
                    ItemStack var9;
                    if ((var7.onGround() || !(Math.abs(var10) >= 0.02) && !(var10 > 0.0))
                        && !(var9 = var7.getItem()).isEmpty()
                        && ((var8 = this.lastEmit.getOrDefault(var7.getId(), Integer.MIN_VALUE)) == Integer.MIN_VALUE || var4 - var8 >= 3)) {
                        this.lastEmit.put(var7.getId(), var4);
                        boolean var12 = isMagic(var9);
                        int var13 = var12 ? 0 : nameColor(var9);
                        int var14 = Math.min(1 + Fx.RANDOM.nextInt(3), var5 - this.sparks.size());

                        for (int var15 = 0; var15 < var14; var15++) {
                            this.sparks.add(spark(var7, var12, var13));
                        }
                    }
                }
            }
        }
    }

    private static ItemDropGlow.Spark spark(ItemEntity var0, boolean var1, int var2) {
        ItemDropGlow.Spark var3 = new ItemDropGlow.Spark();
        var3.x = var3.ox = var0.getX() + Fx.signed(0.175F);
        var3.y = var3.oy = var0.getY() + Fx.range(0.05F, 0.23F);
        var3.z = var3.oz = var0.getZ() + Fx.signed(0.175F);
        var3.life = Math.round((var1 ? Fx.range(0.7F, 1.6F) : Fx.range(0.6F, 1.3F)) * 20.0F);
        var3.half = var1 ? Fx.range(0.07F, 0.17F) : Fx.range(0.05F, 0.12F);
        var3.alpha = var1 ? Fx.range(0.55F, 1.0F) : Fx.range(0.35F, 0.8F);
        var3.vy = var1 ? Fx.range(0.75F, 1.55F) : Fx.range(0.7F, 1.4F);
        float var4 = var1 ? Fx.range(0.01F, 0.12F) : Fx.range(0.02F, 0.16F);
        float var5 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
        var3.vx = Mth.cos(var5) * var4;
        var3.vz = Mth.sin(var5) * var4;
        var3.spin = Fx.range(-90.0F, 90.0F) * (var1 ? 0.7F : 1.0F) * (float) (Math.PI / 180.0) * 0.05F;
        var3.rotation = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
        var3.color = var1 ? ARGB.srgbLerp(Fx.RANDOM.nextFloat(), 14636016, 3610533) & 16777215 : var2;
        return var3;
    }

    private static boolean isMagic(ItemStack var0) {
        if (var0.hasFoil() || var0.isEnchanted()) {
            return true;
        }

        if (var0.is(Items.ENCHANTED_BOOK) || var0.is(Items.EXPERIENCE_BOTTLE) || var0.is(Items.NETHER_STAR) || var0.is(Items.ENCHANTED_GOLDEN_APPLE)) {
            return true;
        }

        if (!var0.is(Items.POTION) && !var0.is(Items.SPLASH_POTION) && !var0.is(Items.LINGERING_POTION)) {
            return false;
        }

        PotionContents var1 = var0.get(DataComponents.POTION_CONTENTS);
        return var1 != null && var1.hasEffects();
    }

    private static int nameColor(ItemStack var0) {
        Optional var1 = var0.getStyledHoverName().visit((var0x, var1x) -> Optional.ofNullable(var0x.getColor()), Style.EMPTY);
        return var1.isPresent() ? ((TextColor)var1.get()).getValue() : 16777215;
    }

    @Override
    protected void render(Frame var1) {
        if (!this.sparks.isEmpty()) {
            VertexConsumer var2 = var1.additive(TEXTURE);
            float var3 = var1.partialTick;

            for (ItemDropGlow.Spark var5 : this.sparks) {
                double var10 = Mth.lerp(var3, var5.ox, var5.x);
                double var6;
                double var8;
                if (var1.within(var10, var8 = Mth.lerp(var3, var5.oy, var5.y), var6 = Mth.lerp(var3, var5.oz, var5.z), 72.0)) {
                    float var12 = Math.min(1.0F, (var5.age + var3) / var5.life);
                    float var13 = var12 < 0.6F ? var5.alpha : var5.alpha * (1.0F - (var12 - 0.6F) / 0.4F);
                    float var14 = var5.half * (0.7F + 0.3F * (1.0F - var12 * var12));
                    Quads.billboard(var1, var2, var10, var8, var6, var14, var5.rotation + var5.spin * var3, var5.color, var13, 15728880);
                }
            }
        }
    }

    private static final class Spark {
        double x;
        double y;
        double z;
        double ox;
        double oy;
        double oz;
        float vx;
        float vy;
        float vz;
        float half;
        float spin;
        float rotation;
        float alpha;
        int color;
        int age;
        int life;
    }
}
