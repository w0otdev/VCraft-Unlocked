package com.vcraft.reborn.client.hud.widget;

import com.vcraft.reborn.client.hud.manager.HudConfig;
import com.vcraft.reborn.client.hud.manager.HudWidget;
import com.vcraft.reborn.client.hud.util.HudDraw;
import com.vcraft.reborn.client.motion.MotionClock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix3x2fStack;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class TargetHudWidget extends HudWidget {
    private static final int HEIGHT = 29;
    private static final int MIN_WIDTH = 140;
    private static final int ICON_X = 4;
    private static final int ICON_Y = 3;
    private static final int ICON = 22;
    private static final int TEXT_X = 32;
    private static final int NAME_Y = 5;
    private static final int PERCENT_Y = 14;
    private static final int BAR_Y = 23;
    private static final int BAR_HEIGHT = 3;
    private static final int RIGHT_PAD = 4;
    private static final long TARGET_TIMEOUT_MS = 7000L;
    private static final float START_HEALTH = 0.01F;
    private static final int ICON_BACKDROP = -1875890128;
    private static final int PERCENT_COLOR = -5592406;
    private static final int TRACK_COLOR = 2018529360;
    private static final int AFTER_IMAGE_COLOR = -2130771968;
    private static final int HEALTH_COLOR = -65536;
    private static final int WIN_COLOR = -10027162;
    private static final int LOSE_COLOR = -43691;
    private static final String PREVIEW_NAME = "TargetPlayer";
    private static LivingEntity target;
    private static long lastAttackMs;
    private static float displayedHealth = 0.01F;
    private static float afterImageHealth = 0.01F;
    private float cardWidth = 140.0F;
    private float winBlend = 1.0F;

    public TargetHudWidget() {
        super("target_hud", "Target HUD");
        this.fallbackLayout(0.5F, 0.4F, true, false);
        AttackEntityCallback.EVENT.register((var0, var1, var2, var3, var4) -> {
            if (var1.isClientSide() && var0 == Minecraft.getInstance().player) {
                Entity var6;
                if (var3 instanceof EnderDragonPart var7) {
                    var6 = var7.parentMob;
                } else {
                    var6 = var3;
                }

                LivingEntity var5;
                if (var6 instanceof LivingEntity && (var5 = (LivingEntity)var6) != var0) {
                    setTarget(var5);
                }
            }

            return InteractionResult.PASS;
        });
    }

    public static void recordProjectileHitTarget(LivingEntity var0) {
        if (var0 != null && var0 != Minecraft.getInstance().player) {
            setTarget(var0);
        }
    }

    private static void setTarget(LivingEntity var0) {
        if (target != var0) {
            displayedHealth = 0.01F;
            afterImageHealth = 0.01F;
        }

        target = var0;
        lastAttackMs = MotionClock.now();
    }

    @Override
    public void tick() {
        if (target != null) {
            if (mc().level == null || target.isRemoved() || target.deathTime >= 20 || target.isAlive() && MotionClock.now() - lastAttackMs > 7000L) {
                target = null;
            }
        }
    }

    @Override
    public void onLevelChanged() {
        target = null;
        displayedHealth = 0.01F;
        afterImageHealth = 0.01F;
    }

    @Override
    public int getWidth() {
        return Math.round(this.cardWidth);
    }

    @Override
    public int getHeight() {
        return 29;
    }

    private static float healthRatio(LivingEntity var0, float var1) {
        float var2 = var0.getMaxHealth();
        return var2 <= 0.0F ? 0.0F : Mth.clamp(var1 / var2, 0.0F, 1.0F);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        LivingEntity var4 = target;
        if (var4 != null && !var4.isRemoved()) {
            float var5 = healthRatio(var4, var4.getHealth());
            displayedHealth = displayedHealth + (var5 - displayedHealth) * 0.15F;
            afterImageHealth = afterImageHealth < displayedHealth
                ? displayedHealth
                : (afterImageHealth = afterImageHealth + (displayedHealth - afterImageHealth) * 0.04F);
            String var6 = var4.getName().getString();
            float var7 = Math.max(140, mc().font.width(var6) + 54);
            this.cardWidth = this.cardWidth + (var7 - this.cardWidth) * 0.15F;
            Boolean var8 = null;
            LocalPlayer var9 = mc().player;
            if (var4 instanceof Player && var9 != null) {
                var8 = var9.getHealth() >= var4.getHealth();
                this.winBlend = this.winBlend + ((var8 ? 1.0F : 0.0F) - this.winBlend) * 0.1F;
            }

            this.draw(var1, var2, var4, var6, Math.round(var5 * 100.0F), displayedHealth, afterImageHealth, var8, this.winBlend);
        }
    }

    @Override
    public void extractEditorRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        if (target != null && !target.isRemoved()) {
            this.extractRenderState(var1, var2);
        } else {
            this.drawPreview(var1, var2);
        }
    }

    @Override
    protected void renderPreviewContent(GuiGraphicsExtractor var1) {
        this.drawPreview(var1, null);
    }

    private void drawPreview(GuiGraphicsExtractor var1, DeltaTracker var2) {
        LocalPlayer var3 = mc().player;
        if (var3 != null) {
            this.draw(var1, var2, var3, "TargetPlayer", 75, 0.75F, 0.75F, true, 1.0F);
        }
    }

    private void draw(GuiGraphicsExtractor var1, DeltaTracker var2, LivingEntity var3, String var4, int var5, float var6, float var7, Boolean var8, float var9) {
        HudConfig.WidgetConfig var12 = this.config();
        Font var13 = mc().font;
        int var14 = Math.round(this.cardWidth);
        if (var12.showBackground) {
            HudDraw.pill(var1, 0, 0, var14, 29, var12.backgroundColor);
        }

        if (var3 instanceof AbstractClientPlayer var15) {
            PlayerFaceExtractor.extractRenderState(var1, var15.getSkin(), 4, 3, 22);
        } else {
            var1.fill(4, 3, 26, 25, -1875890128);
            drawEntity(var1, var2, var3);
        }

        var1.text(var13, var4, 32, 5, var12.textColor, true);
        if (var8 != null) {
            String var18 = var8 ? "W" : "L";
            int var11 = ARGB.srgbLerp(Mth.clamp(var9, 0.0F, 1.0F), -43691, -10027162);
            var1.text(var13, var18, var14 - 4 - var13.width(var18), 5, var11, true);
        }

        var1.text(var13, var5 + "%", 32, 14, -5592406, true);
        int var19 = var14 - 4;
        int var17 = Math.max(0, var19 - 32);
        var1.fill(32, 23, var19, 26, 2018529360);
        int var16 = Math.round(var17 * Mth.clamp(var7, 0.0F, 1.0F));
        if (var16 > 0) {
            var1.fill(32, 23, 32 + var16, 26, -2130771968);
        }

        int var10;
        if ((var10 = Math.round(var17 * Mth.clamp(var6, 0.0F, 1.0F))) > 0) {
            var1.fill(32, 23, 32 + var10, 26, -65536);
        }
    }

    private static void drawEntity(GuiGraphicsExtractor var0, DeltaTracker var1, LivingEntity var2) {
        Matrix3x2fStack var4 = var0.pose();
        Vector2f var5 = var4.transformPosition(new Vector2f(4.0F, 3.0F));
        Vector2f var6 = var4.transformPosition(new Vector2f(26.0F, 25.0F));
        int var7 = Math.round(Math.min(var5.x, var6.x));
        int var8 = Math.round(Math.min(var5.y, var6.y));
        int var9 = Math.round(Math.max(var5.x, var6.x));
        int var3;
        int var10 = Math.min(var9 - var7, (var3 = Math.round(Math.max(var5.y, var6.y))) - var8);
        if (var10 > 0) {
            float var11 = Math.max(var2.getBbWidth() * 1.25F, var2.getBbHeight());
            int var12 = Mth.clamp(Math.round(var10 * 0.82F / Math.max(var11, 0.001F)), 4, 40);
            float var13 = var1 == null ? 1.0F : var1.getGameTimeDeltaPartialTick(false);
            EntityRenderState var14 = Minecraft.getInstance().getEntityRenderDispatcher().extractEntity(var2, var13);
            var14.shadowPieces.clear();
            var14.outlineColor = 0;
            var14.nameTag = null;
            if (var14 instanceof LivingEntityRenderState var15) {
                var15.bodyRot = 170.0F;
                var15.yRot = -10.0F;
                if (var15.pose != Pose.FALL_FLYING) {
                    var15.xRot = 0.0F;
                }

                var15.boundingBoxWidth = var15.boundingBoxWidth / var15.scale;
                var15.boundingBoxHeight = var15.boundingBoxHeight / var15.scale;
                var15.scale = 1.0F;
            }

            Quaternionf var18 = new Quaternionf().rotateZ((float) Math.PI);
            Quaternionf var16 = new Quaternionf();
            Vector3f var17 = new Vector3f(0.0F, var14.boundingBoxHeight / 2.0F, 0.0F);
            var0.entity(var14, var12, var17, var18, var16, var7, var8, var9, var3);
        }
    }
}
