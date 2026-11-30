package com.vcraft.reborn.client.flatproj;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import com.vcraft.reborn.client.flatproj.access.FlatStateAccess;
import com.vcraft.reborn.client.flatproj.access.ProjectileSpinAccess;
import com.vcraft.reborn.client.render.pipeline.VCraftRenderTypes;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.List;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.FireworkRocketRenderState;
import net.minecraft.client.renderer.entity.state.ThrownTridentRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class FlatSprites {
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/fx/pixel_square.png");
    private static final float GROUND_LIFT = 0.125F;
    private static ItemStack plainArrow;
    private static ItemStack spectralArrow;
    private static ItemStack trident;
    private static ItemStack foilTrident;
    private static final Int2ObjectOpenHashMap<ItemStack> TIPPED = new Int2ObjectOpenHashMap<>();
    private static final ItemStackRenderState STUCK_ARROW = new ItemStackRenderState();
    private static long stuckResolvedAt = Long.MIN_VALUE;
    private static ClientLevel stuckResolvedIn;
    private static final Vector3f TMP = new Vector3f();
    private static final Matrix3f TMP_ROT = new Matrix3f();

    public static void forgetLevel() {
        stuckResolvedIn = null;
        stuckResolvedAt = Long.MIN_VALUE;
    }

    private FlatSprites() {
    }

    public static void extractArrow(AbstractArrow var0, ArrowRenderState var1, float var2) {
        FlatStateAccess var3 = (FlatStateAccess)var1;
        boolean var4 = FlatProjectileSettings.arrows.getAsBoolean();
        var3.vcraft$setFlat(var4);
        if (var4) {
            Minecraft.getInstance().getItemModelResolver().updateForNonLiving(var3.vcraft$item(), arrowStack(var0), ItemDisplayContext.GROUND, var0);
            float var5 = ArrowInfo.speed(var0);
            var3.vcraft$setSpeed(var5);
            var3.vcraft$setRoll(roll(var0, spinDirection(var0) * FlatProjectileSettings.rollPerSpeed * var5, var2));
            var3.vcraft$setStreakColor(streakColor(var0, var1));
        }
    }

    public static void extractTrident(ThrownTrident var0, ThrownTridentRenderState var1, float var2) {
        FlatStateAccess var3 = (FlatStateAccess)var1;
        boolean var4 = FlatProjectileSettings.tridents.getAsBoolean();
        var3.vcraft$setFlat(var4);
        if (var4) {
            Minecraft.getInstance().getItemModelResolver().updateForNonLiving(var3.vcraft$item(), tridentStack(var1.isFoil), ItemDisplayContext.GROUND, var0);
            float var5 = ArrowInfo.speed(var0);
            var3.vcraft$setSpeed(var5);
            var3.vcraft$setRoll(roll(var0, spinDirection(var0) * FlatProjectileSettings.rollPerSpeed * var5, var2));
            var3.vcraft$setStreakColor(11071743);
        }
    }

    public static void extractFirework(FireworkRocketEntity var0, FireworkRocketRenderState var1, float var2) {
        FlatStateAccess var3 = (FlatStateAccess)var1;
        boolean var4 = FlatProjectileSettings.fireworks.getAsBoolean();
        var3.vcraft$setFlat(var4);
        if (var4) {
            Vec3 var5 = var0.getDeltaMovement();
            double var6 = var5.horizontalDistance();
            float var8 = var6 > 1.0E-4 ? (float)(Mth.atan2(var5.x, var5.z) * 180.0F / (float)Math.PI) : var0.getYRot(var2);
            float var9 = (float)(Mth.atan2(var5.y, var6) * 180.0F / (float)Math.PI);
            var3.vcraft$setAngles(var8, var9);
            var3.vcraft$setSpeed((float)var5.length());
            var3.vcraft$setRoll(roll(var0, spinDirection(var0) * FlatProjectileSettings.fireworkRoll, var2));
        }
    }

    private static float roll(Projectile var0, float var1, float var2) {
        ProjectileSpinAccess var3 = (ProjectileSpinAccess)var0;
        int var4 = var0.tickCount;
        int var5 = var3.vcraft$spinTick();
        float var6 = var3.vcraft$spinRoll();
        if (var5 == Integer.MIN_VALUE || var4 < var5 || var4 - var5 > 40) {
            var6 = Math.floorMod(var0.getId() * 137, 360);
        } else if (var4 > var5) {
            var6 = (var6 + var1 * (var4 - var5)) % 360.0F;
        }

        var3.vcraft$setSpin(var6, var4);
        return var6 + var1 * var2;
    }

    private static float spinDirection(Projectile var0) {
        return (var0.getId() & 1) == 0 ? 1.0F : -1.0F;
    }

    private static ItemStack arrowStack(AbstractArrow var0) {
        if (var0 instanceof SpectralArrow) {
            if (spectralArrow == null) {
                spectralArrow = new ItemStack(Items.SPECTRAL_ARROW);
            }

            return spectralArrow;
        } else {
            int var2;
            if (var0 instanceof Arrow var3 && FlatProjectileSettings.tippedColour.getAsBoolean() && (var2 = var3.getColor()) != -1) {
                return tippedStack(var2);
            } else {
                ItemStack var1;
                if ((var1 = var0.getPickupItemStackOrigin()) != null && !var1.isEmpty()) {
                    return var1;
                }

                if (plainArrow == null) {
                    plainArrow = new ItemStack(Items.ARROW);
                }

                return plainArrow;
            }
        }
    }

    private static ItemStack tippedStack(int var0) {
        ItemStack var1 = TIPPED.get(var0);
        if (var1 == null) {
            if (TIPPED.size() > 64) {
                TIPPED.clear();
            }

            var1 = new ItemStack(Items.TIPPED_ARROW);
            var1.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.of(var0), List.of(), Optional.empty()));
            TIPPED.put(var0, var1);
        }

        return var1;
    }

    private static ItemStack tridentStack(boolean var0) {
        if (trident == null) {
            trident = new ItemStack(Items.TRIDENT);
            foilTrident = new ItemStack(Items.TRIDENT);
            foilTrident.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        }

        return var0 ? foilTrident : trident;
    }

    private static int streakColor(AbstractArrow var0, ArrowRenderState var1) {
        if (var1.displayFireAnimation) {
            return 16756832;
        } else if (var0 instanceof SpectralArrow) {
            return 16773280;
        } else {
            Arrow var2;
            int var3;
            if (var0 instanceof Arrow && (var3 = (var2 = (Arrow)var0).getColor()) != -1) {
                int var4 = ((var3 >> 16 & 0xFF) + 255) / 2;
                int var5 = ((var3 >> 8 & 0xFF) + 255) / 2;
                int var6 = ((var3 & 0xFF) + 255) / 2;
                return var4 << 16 | var5 << 8 | var6;
            } else {
                return 14543103;
            }
        }
    }

    public static void submitArrow(ArrowRenderState var0, PoseStack var1, SubmitNodeCollector var2, int var3, int var4) {
        submitAlongX(
            var0,
            (FlatStateAccess)var0,
            ((FlatStateAccess)var0).vcraft$item(),
            var1,
            var2,
            FlatProjectileSettings.arrowSpriteAngle,
            FlatProjectileSettings.arrowScale,
            FlatProjectileSettings.arrowForwardOffset,
            var0.shake,
            var3,
            var4,
            true
        );
    }

    public static void submitTrident(ThrownTridentRenderState var0, PoseStack var1, SubmitNodeCollector var2, int var3, int var4) {
        var1.pushPose();
        var1.rotate(Axis.ZP.rotationDegrees(-90.0F));
        submitAlongX(
            var0,
            (FlatStateAccess)var0,
            ((FlatStateAccess)var0).vcraft$item(),
            var1,
            var2,
            FlatProjectileSettings.tridentSpriteAngle,
            FlatProjectileSettings.tridentScale,
            FlatProjectileSettings.tridentForwardOffset,
            0.0F,
            var3,
            var4,
            true
        );
        var1.popPose();
    }

    public static void applyFireworkTransform(FireworkRocketRenderState var0, PoseStack var1) {
        FlatStateAccess var2 = (FlatStateAccess)var0;
        if (var0.isShotAtAngle) {
            var1.rotate(Axis.YP.rotationDegrees(var2.vcraft$yaw() - 90.0F));
            var1.rotate(Axis.ZP.rotationDegrees(var2.vcraft$pitch()));
        } else {
            var1.rotate(Axis.ZP.rotationDegrees(90.0F));
        }

        float var3 = FlatProjectileSettings.spinEnabled() ? var2.vcraft$roll() : faceCameraRoll(var1);
        spriteTransform(
            var1, var3, FlatProjectileSettings.fireworkForwardOffset, FlatProjectileSettings.fireworkSpriteAngle, FlatProjectileSettings.fireworkScale
        );
    }

    public static void submitStuckArrow(PoseStack var0, SubmitNodeCollector var1, int var2, int var3) {
        Minecraft var4 = Minecraft.getInstance();
        ClientLevel var5 = var4.level;
        if (var5 != null) {
            long var6 = var5.getGameTime();
            if (var6 != stuckResolvedAt || var5 != stuckResolvedIn || STUCK_ARROW.isEmpty()) {
                if (plainArrow == null) {
                    plainArrow = new ItemStack(Items.ARROW);
                }

                var4.getItemModelResolver().updateForTopItem(STUCK_ARROW, plainArrow, ItemDisplayContext.GROUND, var5, null, 0);
                stuckResolvedAt = var6;
                stuckResolvedIn = var5;
            }

            var0.pushPose();
            spriteTransform(var0, 0.0F, FlatProjectileSettings.arrowForwardOffset, FlatProjectileSettings.arrowSpriteAngle, FlatProjectileSettings.arrowScale);
            STUCK_ARROW.submit(var0, var1, var2, OverlayTexture.NO_OVERLAY, var3);
            var0.popPose();
        }
    }

    private static void submitAlongX(
        EntityRenderState var0,
        FlatStateAccess var1,
        ItemStackRenderState var2,
        PoseStack var3,
        SubmitNodeCollector var4,
        float var5,
        float var6,
        float var7,
        float var8,
        int var9,
        int var10,
        boolean var11
    ) {
        float var12 = faceCameraRoll(var3);
        float var13 = var1.vcraft$speed();
        if (var11 && var13 > 0.4F && FlatProjectileSettings.streak.getAsBoolean()) {
            submitStreak(var3, var4, var12, var7, var6, var13, var1.vcraft$streakColor(), var0.distanceToCameraSq);
        }

        float var14 = FlatProjectileSettings.spinEnabled() ? var1.vcraft$roll() : var12;
        float var15 = var8 > 0.0F ? -Mth.sin(var8 * 2.0F) * var8 * FlatProjectileSettings.wobbleDegrees : 0.0F;
        var3.pushPose();
        spriteTransform(var3, var14, var7, var5 + var15, var6);
        var2.submit(var3, var4, var9, OverlayTexture.NO_OVERLAY, var10);
        if (var0.displayFireAnimation) {
            FlatFlame.submit(var3, var4, var0.ageInTicks);
        }

        var3.popPose();
    }

    private static void spriteTransform(PoseStack var0, float var1, float var2, float var3, float var4) {
        var0.rotate(Axis.XP.rotationDegrees(var1));
        var0.translate(var2, 0.0F, 0.0F);
        var0.rotate(Axis.ZP.rotationDegrees(var3));
        var0.scale(var4, var4, var4);
        var0.translate(0.0F, -0.125F, 0.0F);
    }

    private static float faceCameraRoll(PoseStack var0) {
        Pose var1 = var0.last();
        var1.pose().getTranslation(TMP).negate();
        TMP_ROT.set(var1.normal()).transpose().transform(TMP);
        return TMP.y * TMP.y + TMP.z * TMP.z < 1.0E-8F ? 0.0F : (float)(Mth.atan2(-TMP.y, TMP.z) * 180.0F / (float)Math.PI);
    }

    private static void submitStreak(PoseStack var0, SubmitNodeCollector var1, float var2, float var3, float var4, float var5, int var6, double var7) {
        float var9 = Mth.clamp(((float)Math.sqrt(var7) - 1.5F) / 3.0F, 0.0F, 1.0F);
        float var10 = Mth.clamp((var5 - 0.4F) / 2.4F, 0.0F, 1.0F) * 0.42F * var9;
        if (!(var10 < 0.02F)) {
            float var11 = var4 / 1.5F;
            float var12 = var3 + 0.1F * var11;
            float var13 = var12 - Math.min(1.5F, var5 * 0.42F) * var11;
            float var14 = 0.03F * var11;
            float var15 = 0.006F * var11;
            float var16 = (var6 >> 16 & 0xFF) / 255.0F;
            float var17 = (var6 >> 8 & 0xFF) / 255.0F;
            float var18 = (var6 & 0xFF) / 255.0F;
            var0.pushPose();
            var0.rotate(Axis.XP.rotationDegrees(var2));
            var1.submitCustomGeometry(var0, VCraftRenderTypes.additiveParticle(WHITE), (var8, var9x) -> {
                FlatFlame.vertex(var9x, var8, var13, -var15, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 1.0F, var16, var17, var18, 0.0F);
                FlatFlame.vertex(var9x, var8, var12, -var14, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 1.0F, var16, var17, var18, var10);
                FlatFlame.vertex(var9x, var8, var12, var14, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F, var16, var17, var18, var10);
                FlatFlame.vertex(var9x, var8, var13, var15, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, var16, var17, var18, 0.0F);
            });
            var0.popPose();
        }
    }
}
