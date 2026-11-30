package com.vcraft.reborn.client.particles.player;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.interact.ItemPalette;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.Particles;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.performance.Config;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;

@Environment(EnvType.CLIENT)
public final class FoodEffectBursts extends WorldEffect {
    private static final FoodEffectBursts INSTANCE = new FoodEffectBursts();
    private static final Identifier HEART_TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/heart.png");
    private static final Identifier BUBBLE_TEXTURE = Identifier.withDefaultNamespace("textures/particle/bubble.png");
    private static final Identifier SPARKLE_TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/teleport_dust.png");
    private static final Identifier PUFF_TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/dust.png");
    private static final Identifier STAR_TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/sparkle_2.png");
    private static final int HEART_FRAMES = 17;
    private static final int FIRST_PINK = 6;
    private static final int PINK_FRAMES = 3;
    private static final int SPARKLE_FRAMES = 8;
    private static final int PUFF_COLUMNS = 9;
    private static final int PUFF_ROWS = 4;
    private static final int SICKLY = 10472253;
    private static final int CHORUS = 11893992;
    private static final int CHORUS_PALE = 14861567;
    private static final int WINDOW = 10;
    private static final double MAX_DISTANCE = 64.0;
    private final List<FoodEffectBursts.Bit> bits = new ArrayList<>();
    private final Map<Holder<MobEffect>, int[]> baseline = new HashMap<>();
    private final Set<FoodEffectBursts.Kind> shown = EnumSet.noneOf(FoodEffectBursts.Kind.class);
    private AbstractClientPlayer eater;
    private boolean teleports;
    private boolean clears;
    private int window;
    private double startX;
    private double startY;
    private double startZ;

    private FoodEffectBursts() {
    }

    public static FoodEffectBursts getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "food_effect_bursts";
    }

    @Override
    protected void clear() {
        this.bits.clear();
        this.baseline.clear();
        this.shown.clear();
        this.eater = null;
        this.window = 0;
    }

    public void consumed(AbstractClientPlayer var1, ItemStack var2, Consumable var3) {
        if (this.enabled() && var1 == Minecraft.getInstance().player && Particles.clientLevel(var1.level()) != null) {
            this.eater = var1;
            this.window = 10;
            this.shown.clear();
            snapshot(var1, this.baseline);
            this.startX = var1.getX();
            this.startY = var1.getY();
            this.startZ = var1.getZ();
            this.teleports = false;
            this.clears = false;

            for (ConsumeEffect var6 : var3.onConsumeEffects()) {
                if (var6 instanceof TeleportRandomlyConsumeEffect) {
                    this.teleports = true;
                }

                if (var6 instanceof ClearAllStatusEffectsConsumeEffect || var6 instanceof RemoveStatusEffectsConsumeEffect) {
                    this.clears = true;
                }
            }

            FoodProperties var8 = var2.get(DataComponents.FOOD);
            if (var8 != null && var8.nutrition() > 0 && !surelyAppliesEffects(var3)) {
                this.icons(var1, var2, var8.nutrition());
            }

            PotionContents var4;
            if ((var4 = var2.get(DataComponents.POTION_CONTENTS)) != null) {
                for (MobEffectInstance var7 : var4.getAllEffects()) {
                    if (var7.getEffect().value().isInstantaneous()) {
                        this.swirl(var1, var7.getEffect().value().getColor() & 16777215);
                    }
                }
            }
        }
    }

    private static boolean surelyAppliesEffects(Consumable var0) {
        for (ConsumeEffect var2 : var0.onConsumeEffects()) {
            ApplyStatusEffectsConsumeEffect var3;
            if (var2 instanceof ApplyStatusEffectsConsumeEffect && (var3 = (ApplyStatusEffectsConsumeEffect)var2).probability() >= 1.0F) {
                return true;
            }
        }

        return false;
    }

    public void tickPlayer(AbstractClientPlayer var1) {
        if (this.window > 0 && var1 == Minecraft.getInstance().player && !Minecraft.getInstance().isPaused()) {
            if (var1 == this.eater && var1.isAlive() && this.enabled()) {
                this.window--;
                Map var2 = snapshot(var1, new HashMap<>());

                for (Entry var4 : var2.entrySet()) {
                    int[] var5 = this.baseline.get(var4.getKey());
                    int[] var6 = (int[])var4.getValue();
                    if (var5 == null || var6[0] > var5[0] || var6[1] > var5[1] + 20) {
                        this.gained(var1, (Holder<MobEffect>)var4.getKey());
                    }
                }

                if (this.clears) {
                    for (Entry var8 : this.baseline.entrySet()) {
                        int var9 = ((int[])var8.getValue())[1];
                        if (!var2.containsKey(var8.getKey()) && (var9 > 10 || var9 < 0) && this.shown.add(FoodEffectBursts.Kind.PUFF)) {
                            this.puff(var1);
                        }
                    }
                }

                this.baseline.clear();
                this.baseline.putAll(var2);
                if (this.teleports && var1.distanceToSqr(this.startX, this.startY, this.startZ) > 1.0 && this.shown.add(FoodEffectBursts.Kind.SPARKLE)) {
                    this.sparkles(var1, this.startX, this.startY, this.startZ);
                    this.sparkles(var1, var1.getX(), var1.getY(), var1.getZ());
                }
            } else {
                this.window = 0;
            }
        }
    }

    private static Map<Holder<MobEffect>, int[]> snapshot(AbstractClientPlayer var0, Map<Holder<MobEffect>, int[]> var1) {
        var1.clear();

        for (MobEffectInstance var3 : var0.getActiveEffects()) {
            if (!var3.isAmbient()) {
                var1.put(var3.getEffect(), new int[]{var3.getAmplifier(), var3.getDuration()});
            }
        }

        return var1;
    }

    private void gained(AbstractClientPlayer var1, Holder<MobEffect> var2) {
        if (!var2.equals(MobEffects.ABSORPTION)) {
            if (var2.equals(MobEffects.REGENERATION)) {
                if (this.shown.add(FoodEffectBursts.Kind.HEART)) {
                    this.hearts(var1);
                }
            } else if (!var2.equals(MobEffects.POISON) && !var2.equals(MobEffects.HUNGER) && !var2.equals(MobEffects.NAUSEA)) {
                this.swirl(var1, ((MobEffect)var2.value()).getColor() & 16777215);
            } else if (this.shown.add(FoodEffectBursts.Kind.BUBBLE)) {
                this.bubbles(var1);
            }
        }
    }

    private int count(AbstractClientPlayer var1, float var2) {
        float var3 = Fx.amount("food_effect_bursts", var1.getX(), var1.getY(), var1.getZ());
        return Math.max(0, Math.min(Fx.count(var2, var3), Config.particleLimit(320, 80) - this.bits.size()));
    }

    private FoodEffectBursts.Bit add(FoodEffectBursts.Kind var1, AbstractClientPlayer var2, float var3, float var4, float var5, int var6) {
        float var7 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
        FoodEffectBursts.Bit var8 = new FoodEffectBursts.Bit();
        var8.kind = var1;
        var8.angle = var7;
        var8.radius = var3;
        var8.x = var8.ox = var2.getX() + Mth.cos(var7) * var3;
        var8.y = var8.oy = var2.getY() + Fx.range(var4, var5);
        var8.z = var8.oz = var2.getZ() + Mth.sin(var7) * var3;
        var8.life = var6;
        var8.phase = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
        this.bits.add(var8);
        return var8;
    }

    private void hearts(AbstractClientPlayer var1) {
        int var2 = this.count(var1, 10.0F);

        for (int var3 = 0; var3 < var2; var3++) {
            FoodEffectBursts.Bit var4 = this.add(FoodEffectBursts.Kind.HEART, var1, Fx.range(0.35F, 0.75F), 0.3F, 1.3F, Fx.RANDOM.nextInt(10) + 26);
            var4.vx = Mth.cos(var4.angle) * 0.006F;
            var4.vy = Fx.range(0.03F, 0.045F);
            var4.vz = Mth.sin(var4.angle) * 0.006F;
            var4.half = Fx.range(0.07F, 0.11F);
            var4.frame = 6 + Fx.RANDOM.nextInt(3);
            var4.color = 16777215;
        }
    }

    private void icons(AbstractClientPlayer var1, ItemStack var2, int var3) {
        TextureAtlasSprite var4 = ItemPalette.sprite(var2, Particles.clientLevel(var1.level()));
        if (var4 != null) {
            int var5 = this.count(var1, 4.0F + Math.min(var3, 8) * 0.5F);

            for (int var6 = 0; var6 < var5; var6++) {
                FoodEffectBursts.Bit var7 = this.add(FoodEffectBursts.Kind.ICON, var1, Fx.range(0.3F, 0.6F), 0.9F, 1.5F, Fx.RANDOM.nextInt(8) + 20);
                float var8 = Fx.range(0.02F, 0.04F);
                var7.vx = Mth.cos(var7.angle) * var8;
                var7.vy = Fx.range(0.06F, 0.09F);
                var7.vz = Mth.sin(var7.angle) * var8;
                var7.half = Fx.range(0.09F, 0.12F);
                var7.rotation = Fx.signed(0.4F);
                var7.spin = Fx.signed(0.12F);
                var7.sprite = var4;
                var7.color = 16777215;
            }
        }
    }

    private void bubbles(AbstractClientPlayer var1) {
        int var2 = this.count(var1, 12.0F);

        for (int var3 = 0; var3 < var2; var3++) {
            FoodEffectBursts.Bit var4 = this.add(FoodEffectBursts.Kind.BUBBLE, var1, Fx.range(0.25F, 0.55F), 1.0F, 1.6F, Fx.RANDOM.nextInt(12) + 18);
            var4.vy = Fx.range(0.015F, 0.035F);
            var4.half = Fx.range(0.05F, 0.09F);
            var4.color = Fx.shade(-6304963, Fx.range(0.85F, 1.15F)) & 16777215;
        }
    }

    private void sparkles(AbstractClientPlayer var1, double var2, double var4, double var6) {
        int var8 = this.count(var1, 14.0F);

        for (int var9 = 0; var9 < var8; var9++) {
            FoodEffectBursts.Bit var10 = this.add(FoodEffectBursts.Kind.SPARKLE, var1, Fx.range(0.1F, 0.55F), 0.0F, 1.8F, Fx.RANDOM.nextInt(10) + 14);
            var10.x = var10.ox = var2 + Mth.cos(var10.angle) * var10.radius;
            var10.y = var10.oy = var4 + (var10.y - var1.getY());
            var10.z = var10.oz = var6 + Mth.sin(var10.angle) * var10.radius;
            var10.vy = Fx.range(0.01F, 0.03F);
            var10.half = Fx.range(0.08F, 0.14F);
            var10.spin = Fx.signed(0.2F);
            var10.frame = Fx.RANDOM.nextInt(8);
            var10.color = Fx.RANDOM.nextBoolean() ? 11893992 : 14861567;
        }
    }

    private void puff(AbstractClientPlayer var1) {
        int var2 = this.count(var1, 8.0F);

        for (int var3 = 0; var3 < var2; var3++) {
            FoodEffectBursts.Bit var4 = this.add(FoodEffectBursts.Kind.PUFF, var1, Fx.range(0.2F, 0.5F), 0.4F, 1.5F, Fx.RANDOM.nextInt(7) + 14);
            float var5 = Fx.range(0.03F, 0.05F);
            var4.vx = Mth.cos(var4.angle) * var5;
            var4.vy = 0.01F;
            var4.vz = Mth.sin(var4.angle) * var5;
            var4.half = Fx.range(0.14F, 0.22F);
            var4.row = Fx.RANDOM.nextInt(4);
            var4.color = 16777215;
        }
    }

    private void swirl(AbstractClientPlayer var1, int var2) {
        int var3 = this.count(var1, 14.0F);

        for (int var4 = 0; var4 < var3; var4++) {
            FoodEffectBursts.Bit var5 = this.add(FoodEffectBursts.Kind.SWIRL, var1, Fx.range(0.55F, 0.75F), 0.0F, 0.0F, Fx.RANDOM.nextInt(8) + 18);
            var5.angular = Fx.range(0.22F, 0.3F);
            var5.height = Fx.range(0.1F, 0.4F);
            var5.climb = Fx.range(0.05F, 0.07F);
            var5.half = Fx.range(0.07F, 0.11F);
            var5.spin = Fx.signed(0.15F);
            var5.color = ARGB.srgbLerp(Fx.range(0.0F, 0.35F), var2, 16777215) & 16777215;
        }
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        this.bits.removeIf(var0 -> {
            var0.ox = var0.x;
            var0.oy = var0.y;
            var0.oz = var0.z;
            switch (var0.kind) {
                case BUBBLE:
                    var0.x = var0.x + Mth.sin(var0.phase + var0.age * 0.4F) * 0.01F;
                    var0.z = var0.z + Mth.cos(var0.phase + var0.age * 0.4F) * 0.01F;
                case SPARKLE:
                default:
                    break;
                case PUFF:
                    var0.vx *= 0.9F;
                    var0.vz *= 0.9F;
                    break;
                case SWIRL:
                    var0.angle = var0.angle + var0.angular;
                    var0.height = var0.height + var0.climb;
                    break;
                case ICON:
                    var0.vx *= 0.94F;
                    var0.vz *= 0.94F;
                    var0.vy -= 0.006F;
            }

            var0.x = var0.x + var0.vx;
            var0.y = var0.y + var0.vy;
            var0.z = var0.z + var0.vz;
            var0.rotation = var0.rotation + var0.spin;
            return ++var0.age >= var0.life;
        });
    }

    @Override
    protected void render(Frame var1) {
        if (!this.bits.isEmpty()) {
            this.draw(var1, FoodEffectBursts.Kind.HEART, HEART_TEXTURE, false);
            this.draw(var1, FoodEffectBursts.Kind.BUBBLE, BUBBLE_TEXTURE, false);
            this.draw(var1, FoodEffectBursts.Kind.PUFF, PUFF_TEXTURE, false);
            this.draw(var1, FoodEffectBursts.Kind.SPARKLE, SPARKLE_TEXTURE, true);
            this.draw(var1, FoodEffectBursts.Kind.SWIRL, STAR_TEXTURE, true);
            ArrayList var2 = null;

            for (FoodEffectBursts.Bit var4 : this.bits) {
                if (var4.kind == FoodEffectBursts.Kind.ICON) {
                    if (var2 == null) {
                        var2 = new ArrayList(1);
                    }

                    if (!var2.contains(var4.sprite.atlasLocation())) {
                        var2.add(var4.sprite.atlasLocation());
                    }
                }
            }

            if (var2 != null) {
                for (Identifier var6 : var2) {
                    this.draw(var1, FoodEffectBursts.Kind.ICON, var6, false);
                }
            }
        }
    }

    private void draw(Frame var1, FoodEffectBursts.Kind var2, Identifier var3, boolean var4) {
        VertexConsumer var5 = null;
        LocalPlayer var6 = Minecraft.getInstance().player;
        float var7 = var1.partialTick;

        for (FoodEffectBursts.Bit var9 : this.bits) {
            if (var9.kind == var2 && (var2 != FoodEffectBursts.Kind.ICON || var9.sprite.atlasLocation().equals(var3))) {
                double var10;
                double var12;
                double var14;
                if (var2 == FoodEffectBursts.Kind.SWIRL) {
                    if (var6 == null) {
                        continue;
                    }

                    float var16 = var9.angle + var9.angular * var7;
                    var14 = Mth.lerp(var7, var6.xo, var6.getX()) + Mth.cos(var16) * var9.radius;
                    var12 = Mth.lerp(var7, var6.yo, var6.getY()) + var9.height + var9.climb * var7;
                    var10 = Mth.lerp(var7, var6.zo, var6.getZ()) + Mth.sin(var16) * var9.radius;
                } else {
                    var14 = Mth.lerp(var7, var9.ox, var9.x);
                    var12 = Mth.lerp(var7, var9.oy, var9.y);
                    var10 = Mth.lerp(var7, var9.oz, var9.z);
                }

                if (var1.within(var14, var12, var10, 64.0)) {
                    float var25 = var9.age + var7;
                    float var17 = Math.min(1.0F, var25 / var9.life);
                    float var18 = Math.min(1.0F, var25 / 3.0F) * (var17 < 0.7F ? 1.0F : (1.0F - var17) / 0.3F);
                    float var19 = var9.half;
                    float var20 = 0.0F;
                    float var21 = 0.0F;
                    float var22 = 1.0F;
                    float var23 = 1.0F;
                    switch (var2) {
                        case HEART:
                            var20 = var9.frame / 17.0F;
                            var22 = (var9.frame + 1) / 17.0F;
                            var19 *= Math.min(1.0F, var25 / 5.0F);
                            break;
                        case BUBBLE:
                            float var26 = Math.max(0.0F, (var25 - (var9.life - 4)) / 4.0F);
                            var19 *= 1.0F + var26 * 0.6F;
                            var18 = Math.min(1.0F, var25 / 3.0F) * (1.0F - var26);
                            break;
                        case SPARKLE:
                            var20 = var9.frame / 8.0F;
                            var22 = (var9.frame + 1) / 8.0F;
                            break;
                        case PUFF:
                            int var24 = Math.min(8, (int)(var17 * 9.0F));
                            var20 = var24 / 9.0F;
                            var22 = (var24 + 1) / 9.0F;
                            var21 = var9.row / 4.0F;
                            var23 = (var9.row + 1) / 4.0F;
                            var19 *= 1.0F + var17 * 0.5F;
                            var18 *= 0.7F;
                        case SWIRL:
                        default:
                            break;
                        case ICON:
                            var20 = var9.sprite.getU0();
                            var22 = var9.sprite.getU1();
                            var21 = var9.sprite.getV0();
                            var23 = var9.sprite.getV1();
                            var19 *= Math.min(1.0F, var25 / 3.0F);
                    }

                    if (var1.firstPerson) {
                        var18 *= Mth.clamp(((float)Math.sqrt(var1.camPos.distanceToSqr(var14, var12, var10)) - 0.3F) / 0.4F, 0.0F, 1.0F);
                    }

                    if (!(var18 <= 0.01F)) {
                        if (var5 == null) {
                            var5 = var4 ? var1.additive(var3) : var1.translucent(var3);
                        }

                        Quads.billboard(var1, var5, var14, var12, var10, var19, var9.rotation, var9.color, var18, var20, var21, var22, var23, 15728880);
                    }
                }
            }
        }
    }

    private static final class Bit {
        FoodEffectBursts.Kind kind;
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
        float rotation;
        float spin;
        float phase;
        float angle;
        float angular;
        float radius;
        float height;
        float climb;
        int color;
        int frame;
        int row;
        int age;
        int life;
        TextureAtlasSprite sprite;
    }

    enum Kind {
        HEART,
        BUBBLE,
        SPARKLE,
        PUFF,
        SWIRL,
        ICON;
    }
}
