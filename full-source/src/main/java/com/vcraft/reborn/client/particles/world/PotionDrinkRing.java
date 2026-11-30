package com.vcraft.reborn.client.particles.world;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.Particles;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;

@Environment(EnvType.CLIENT)
public final class PotionDrinkRing extends WorldEffect {
    private static final PotionDrinkRing INSTANCE = new PotionDrinkRing();
    private static final Identifier RING_TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/potion_ring.png");
    private static final Identifier MOTE_TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/glowing.png");
    private static final int RINGS = 6;
    private static final int MOTES_PER_RING = 8;
    private static final int DEFAULT_COLOR = 4159204;
    private static final int OMINOUS_COLOR = 10510742;
    private static final int FAST_FADE_TICKS = 10;
    private static final int MOTE_LIFE = 20;
    private static final float RING_HALF = 0.9F;
    private static final float RISE = 4.0F;
    private static final float SPIN = 0.03F;
    private static final double MAX_DISTANCE = 64.0;
    private final Int2ObjectOpenHashMap<PotionDrinkRing.Drink> drinks = new Int2ObjectOpenHashMap<>();
    private final List<PotionDrinkRing.Ring> rings = new ArrayList<>();
    private final List<PotionDrinkRing.Mote> motes = new ArrayList<>();

    private PotionDrinkRing() {
    }

    public static PotionDrinkRing getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "potion_drink_ring";
    }

    @Override
    protected void clear() {
        this.drinks.clear();
        this.rings.clear();
        this.motes.clear();
    }

    public void onLevelChanged() {
        this.clear();
    }

    public void onEntityRemoved(int var1) {
        this.drinks.remove(var1);
        this.rings.removeIf(var1x -> var1x.player.getId() == var1);
        this.motes.removeIf(var1x -> var1x.player.getId() == var1);
    }

    public void tickPlayer(AbstractClientPlayer var1) {
        if (this.enabled() && Particles.clientLevel(var1.level()) != null && !Minecraft.getInstance().isPaused()) {
            int var2 = var1.getId();
            PotionDrinkRing.Drink var3 = this.drinks.get(var2);
            ItemStack var4 = var1.isUsingItem() ? var1.getUseItem() : ItemStack.EMPTY;
            if (!var4.is(Items.POTION) && !var4.is(Items.OMINOUS_BOTTLE)) {
                if (var3 != null) {
                    this.fastFade(var1);
                    this.drinks.remove(var2);
                }
            } else {
                int var6 = var1.getTicksUsingItem();
                int var7 = var1.getUseItemRemainingTicks();
                if (var3 == null || !ItemStack.isSameItemSameComponents(var4, var3.item) || var6 < var3.lastUsed || var7 > var3.lastRemaining + 1) {
                    if (var3 != null) {
                        this.fastFade(var1);
                    }

                    var3 = new PotionDrinkRing.Drink();
                    var3.item = var4.copy();
                    int var8 = var4.getUseDuration(var1);
                    var3.duration = var8 > 0 ? var8 : 32;
                    var3.color = colorOf(var4);
                    this.drinks.put(var2, var3);
                }

                var3.lastUsed = var6;
                var3.lastRemaining = var7;

                while (var3.ringsSpawned < 6 && var6 >= 4 + (var3.duration - 4) * var3.ringsSpawned / 6) {
                    var3.ringsSpawned++;
                    this.spawnRing(var1, var3);
                }
            }
        }
    }

    private static int colorOf(ItemStack var0) {
        if (var0.is(Items.OMINOUS_BOTTLE)) {
            return 10510742;
        }

        PotionContents var1 = var0.get(DataComponents.POTION_CONTENTS);
        return var1 != null ? var1.getColorOr(4159204) & 16777215 : 4159204;
    }

    private void spawnRing(AbstractClientPlayer var1, PotionDrinkRing.Drink var2) {
        PotionDrinkRing.Ring var3 = new PotionDrinkRing.Ring();
        var3.player = var1;
        var3.color = var2.color;
        var3.life = var2.duration;
        var3.rotation = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
        this.rings.add(var3);

        for (int var4 = 0; var4 < 8; var4++) {
            PotionDrinkRing.Mote var5 = new PotionDrinkRing.Mote();
            var5.player = var1;
            var5.angle = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
            var5.radius = Fx.range(0.5F, 1.2F);
            var5.angularSpeed = Fx.signed(0.15F);
            var5.delay = Fx.RANDOM.nextInt(5);
            var5.half = Fx.range(0.15F, 0.25F);
            var5.color = ARGB.srgbLerp(Fx.range(0.35F, 1.0F), 16777215, var2.color) & 16777215;
            this.motes.add(var5);
        }
    }

    private void fastFade(AbstractClientPlayer var1) {
        for (PotionDrinkRing.Ring var3 : this.rings) {
            if (var3.player == var1 && var3.fadeAge < 0) {
                var3.fadeAge = 0;
            }
        }

        for (PotionDrinkRing.Mote var5 : this.motes) {
            if (var5.player == var1 && var5.fadeAge < 0) {
                var5.fadeAge = 0;
            }
        }
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        this.rings.removeIf(var1x -> {
            if (gone(var1x.player, var2)) {
                return true;
            } else {
                return var1x.fadeAge >= 0 && ++var1x.fadeAge >= 10 ? true : ++var1x.age >= var1x.life;
            }
        });
        this.motes.removeIf(var1x -> {
            if (gone(var1x.player, var2)) {
                return true;
            } else if (var1x.fadeAge >= 0 && ++var1x.fadeAge >= 10) {
                return true;
            } else if (var1x.delay > 0) {
                var1x.delay--;
                return false;
            } else {
                var1x.angle = var1x.angle + var1x.angularSpeed;
                return ++var1x.age >= 20;
            }
        });
    }

    private static boolean gone(AbstractClientPlayer var0, ClientLevel var1) {
        return var0.isRemoved() || !var0.isAlive() || var0.level() != var1;
    }

    @Override
    protected void render(Frame var1) {
        float var6 = var1.partialTick;
        if (!this.rings.isEmpty()) {
            VertexConsumer var5 = var1.translucent(RING_TEXTURE);

            for (PotionDrinkRing.Ring var8 : this.rings) {
                AbstractClientPlayer var13 = var8.player;
                double var14 = Mth.lerp(var6, var13.xo, var13.getX());
                double var9;
                double var11;
                if (var1.within(var14, var11 = Mth.lerp(var6, var13.yo, var13.getY()), var9 = Mth.lerp(var6, var13.zo, var13.getZ()), 64.0)) {
                    float var4 = var8.age + var6;
                    float var3 = Math.min(1.0F, var4 / var8.life);
                    float var2 = Math.min(1.0F, var4 / 4.0F) * (var3 < 0.5F ? 1.0F : (1.0F - var3) / 0.5F);
                    if (var8.fadeAge >= 0) {
                        var2 *= Math.max(0.0F, 1.0F - (var8.fadeAge + var6) / 10.0F);
                    }

                    if (!(var2 <= 0.01F)) {
                        int var16 = ARGB.srgbLerp(Math.min(1.0F, var4 / 10.0F), 16777215, var8.color);
                        Quads.flat(
                            var1,
                            var5,
                            var14,
                            var11 + 0.05 + 4.0F * var3,
                            var9,
                            0.9F,
                            var8.rotation + 0.03F * var4,
                            var16,
                            var2,
                            0.0F,
                            0.0F,
                            1.0F,
                            1.0F,
                            15728880
                        );
                    }
                }
            }
        }

        if (!this.motes.isEmpty()) {
            VertexConsumer var20 = var1.additive(MOTE_TEXTURE);

            for (PotionDrinkRing.Mote var22 : this.motes) {
                AbstractClientPlayer var23 = var22.player;
                double var10 = Mth.lerp(var6, var23.xo, var23.getX());
                double var12 = Mth.lerp(var6, var23.yo, var23.getY());
                double var24 = Mth.lerp(var6, var23.zo, var23.getZ());
                if (var22.delay <= 0 && var1.within(var10, var12, var24, 64.0)) {
                    float var19 = var22.age + var6;
                    float var18 = Math.min(1.0F, var19 / 20.0F);
                    float var17 = 1.0F - var18;
                    float var25 = var22.angle + var22.angularSpeed * var6;
                    Quads.billboard(
                        var1,
                        var20,
                        var10 + Mth.cos(var25) * var22.radius,
                        var12 + 0.2F * var19,
                        var24 + Mth.sin(var25) * var22.radius,
                        var22.half,
                        0.0F,
                        var22.color,
                        var17,
                        15728880
                    );
                }
            }
        }
    }

    private static final class Drink {
        ItemStack item;
        int duration;
        int color;
        int ringsSpawned;
        int lastUsed;
        int lastRemaining;
    }

    private static final class Mote {
        AbstractClientPlayer player;
        int color;
        int delay;
        int age;
        int fadeAge = -1;
        float angle;
        float radius;
        float angularSpeed;
        float half;
    }

    private static final class Ring {
        AbstractClientPlayer player;
        int color;
        int life;
        int age;
        int fadeAge = -1;
        float rotation;
    }
}
