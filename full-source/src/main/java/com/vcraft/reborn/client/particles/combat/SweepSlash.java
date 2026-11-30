package com.vcraft.reborn.client.particles.combat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.render.compat.DeferredBuffers;
import com.vcraft.reborn.client.render.pipeline.VCraftRenderTypes;
import com.vcraft.reborn.client.util.LightmapUtil;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public final class SweepSlash {
    private static final Identifier SOFT = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/explosion_glow.png");
    private static final int MAX = 32;
    private static final int LIFE = 7;
    private static final int SEGMENTS = 14;
    private static final float ARC = 2.1F;
    private static final List<SweepSlash.Slash> slashes = new ArrayList<>();

    private SweepSlash() {
    }

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(var0 -> {
            if (var0.level != null && enabled()) {
                if (!var0.isPaused()) {
                    Iterator var1 = slashes.iterator();

                    while (var1.hasNext()) {
                        if (++((SweepSlash.Slash)var1.next()).age >= 7) {
                            var1.remove();
                        }
                    }
                }
            } else {
                slashes.clear();
            }
        });
        LevelRenderEvents.COLLECT_SUBMITS.register(SweepSlash::render);
    }

    public static boolean enabled() {
        return Config.particleEffectEnabled("parry_sweep");
    }

    public static void sweep(double var0, double var2, double var4, double var6, double var8) {
        Minecraft var10 = Minecraft.getInstance();
        ClientLevel var11 = var10.level;
        if (var11 != null && enabled()) {
            Vec3 var12 = new Vec3(var0, var2, var4);
            Player var13 = attackerNear(var11, var0, var2, var4);
            LivingEntity var14 = targetNear(var11, var12, var13);
            if (var14 != null) {
                Vec3 var15 = var10.gameRenderer.mainCamera().position();
                AABB var16 = var14.getBoundingBox();
                Vec3 var17 = var16.getCenter();
                double var18 = var15.x - var17.x;
                double var20 = var15.z - var17.z;
                double var22 = Math.sqrt(var18 * var18 + var20 * var20);
                double var24 = Math.max(var16.getXsize(), var16.getZsize()) * 0.5 + 0.1;
                var12 = var22 > 1.0E-4
                    ? new Vec3(var17.x + var18 / var22 * var24, var16.minY + var16.getYsize() * 0.55, var17.z + var20 / var22 * var24)
                    : new Vec3(var17.x, var16.minY + var16.getYsize() * 0.55, var17.z);
            }

            float var26 = (float)Mth.atan2(var8, var6);
            if (Math.abs(var6) + Math.abs(var8) < 1.0E-4 && var13 != null) {
                var26 = (var13.getYRot() + 90.0F) * (float) (Math.PI / 180.0);
            }

            if (slashes.size() >= 32) {
                slashes.remove(0);
            }

            slashes.add(new SweepSlash.Slash(var12.x, var12.y, var12.z, var26, (float)((Math.random() - 0.5) * 0.45), 1.25F, tint(var13)));
        }
    }

    private static Player attackerNear(ClientLevel var0, double var1, double var3, double var5) {
        LocalPlayer var7 = Minecraft.getInstance().player;
        if (var7 != null && var7.distanceToSqr(var1, var3, var5) < 36.0 && var7.getMainHandItem().is(ItemTags.SWORDS)) {
            return var7;
        }

        Player var8 = null;
        double var9 = 36.0;

        for (Player var12 : var0.players()) {
            double var13 = var12.distanceToSqr(var1, var3, var5);
            if (var13 < var9 && var12.getMainHandItem().is(ItemTags.SWORDS)) {
                var8 = var12;
                var9 = var13;
            }
        }

        return var8;
    }

    private static LivingEntity targetNear(ClientLevel var0, Vec3 var1, Entity var2) {
        LivingEntity var3 = null;
        double var4 = 16.0;

        for (Entity var7 : var0.getEntities(var2, new AABB(var1, var1).inflate(4.0))) {
            double var8;
            LivingEntity var10;
            if (var7 instanceof LivingEntity
                && (var10 = (LivingEntity)var7).isAlive()
                && (var8 = var10.getBoundingBox().getCenter().distanceToSqr(var1)) < var4) {
                var3 = var10;
                var4 = var8;
            }
        }

        return var3;
    }

    private static int tint(Player var0) {
        if (var0 == null) {
            return -4198401;
        } else {
            ItemStack var1 = var0.getMainHandItem();
            Item var2 = var1.getItem();
            if (var2 == Items.WOODEN_SWORD) {
                return -726056;
            } else if (var2 == Items.STONE_SWORD) {
                return -2566964;
            } else if (var2 == Items.IRON_SWORD) {
                return -1643278;
            } else if (var2 == Items.GOLDEN_SWORD) {
                return -3942;
            } else if (var2 == Items.DIAMOND_SWORD) {
                return -9441025;
            } else {
                return var2 == Items.NETHERITE_SWORD ? -5223842 : -4198401;
            }
        }
    }

    private static void render(LevelRenderContext var0) {
        if (!slashes.isEmpty()) {
            PoseStack var1 = var0.poseStack();
            DeferredBuffers var2 = DeferredBuffers.afterTerrain(var0.submitNodeCollector());
            if (var1 != null && var2 != null) {
                Minecraft var3 = Minecraft.getInstance();
                Vec3 var4 = var3.gameRenderer.mainCamera().position();
                float var5 = var3.getDeltaTracker().getGameTimeDeltaPartialTick(false);
                Matrix4f var6 = var1.last().pose();
                VertexConsumer var7 = VCraftRenderTypes.smoothAdditiveParticleConsumer(var2, SOFT);

                for (SweepSlash.Slash var9 : slashes) {
                    float var10 = Mth.clamp((var9.age + var5) / 7.0F, 0.0F, 1.0F);
                    drawArc(var7, var6, var4, var9, var10);
                }
            }
        }
    }

    private static void drawArc(VertexConsumer var0, Matrix4f var1, Vec3 var2, SweepSlash.Slash var3, float var4) {
        float var5 = Math.min(1.0F, var4 * 2.2F);
        float var6 = var4 < 0.45F ? 1.0F : 1.0F - (var4 - 0.45F) / 0.55F;
        float var7 = 0.16F * (1.0F - var4 * 0.7F);
        float var8 = (var3.color >> 16 & 0xFF) / 255.0F;
        float var9 = (var3.color >> 8 & 0xFF) / 255.0F;
        float var10 = (var3.color & 0xFF) / 255.0F;
        float var11 = Mth.cos(var3.roll);
        float var12 = Mth.sin(var3.roll);
        float var13 = Mth.cos(var3.yaw);
        float var14 = Mth.sin(var3.yaw);
        double var15 = 0.0;
        double var17 = 0.0;
        double var19 = 0.0;
        double var21 = 0.0;
        double var23 = 0.0;
        double var25 = 0.0;
        float var27 = 0.0F;
        int var28 = LightmapUtil.FULL_BRIGHT;
        int var29 = Math.max(2, (int)(14.0F * var5) + 1);

        for (int var30 = 0; var30 < var29; var30++) {
            float var31 = var30 / 14.0F;
            float var32 = (var31 - 0.5F) * 2.1F;
            float var33 = Mth.cos(var32) * var3.radius - var3.radius * 0.6F;
            float var34 = Mth.sin(var32) * var3.radius;
            float var35 = var34 * var12;
            float var36 = var34 * var11;
            double var37 = var3.x + var33 * var13 - var36 * var14;
            double var39 = var3.y + var35;
            double var41 = var3.z + var33 * var14 + var36 * var13;
            float var43 = Mth.sin(var31 * (float) Math.PI) * var7;
            double var44 = Mth.cos(var32) * var13 * var43;
            double var46 = Mth.cos(var32) * var14 * var43;
            float var48 = var6 * (0.35F + 0.65F * Mth.sin(var31 * (float) Math.PI));
            if (var30 > 0) {
                var0.addVertex(var1, (float)(var15 - var2.x), (float)(var17 - var2.y), (float)(var19 - var2.z))
                    .setColor(var8, var9, var10, var27)
                    .setUv(0.5F, 0.0F)
                    .setOverlay(0)
                    .setLight(var28)
                    .setNormal(0.0F, 1.0F, 0.0F);
                var0.addVertex(var1, (float)(var21 - var2.x), (float)(var23 - var2.y), (float)(var25 - var2.z))
                    .setColor(var8, var9, var10, var27)
                    .setUv(0.5F, 1.0F)
                    .setOverlay(0)
                    .setLight(var28)
                    .setNormal(0.0F, 1.0F, 0.0F);
                var0.addVertex(var1, (float)(var37 + var44 - var2.x), (float)(var39 - var2.y), (float)(var41 + var46 - var2.z))
                    .setColor(var8, var9, var10, var48)
                    .setUv(0.5F, 1.0F)
                    .setOverlay(0)
                    .setLight(var28)
                    .setNormal(0.0F, 1.0F, 0.0F);
                var0.addVertex(var1, (float)(var37 - var44 - var2.x), (float)(var39 - var2.y), (float)(var41 - var46 - var2.z))
                    .setColor(var8, var9, var10, var48)
                    .setUv(0.5F, 0.0F)
                    .setOverlay(0)
                    .setLight(var28)
                    .setNormal(0.0F, 1.0F, 0.0F);
            }

            var15 = var37 - var44;
            var17 = var39;
            var19 = var41 - var46;
            var21 = var37 + var44;
            var23 = var39;
            var25 = var41 + var46;
            var27 = var48;
        }
    }

    private static final class Slash {
        final double x;
        final double y;
        final double z;
        final float yaw;
        final float roll;
        final float radius;
        final int color;
        int age;

        Slash(double var1, double var3, double var5, float var7, float var8, float var9, int var10) {
            this.x = var1;
            this.y = var3;
            this.z = var5;
            this.yaw = var7;
            this.roll = var8;
            this.radius = var9;
            this.color = var10;
        }
    }
}
