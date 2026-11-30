package com.vcraft.reborn.mixin.client.hud;

import com.vcraft.reborn.client.hud.mask.BossBarRenderState;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket.Handler;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.BossEvent;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(BossHealthOverlay.class)
public abstract class BossHealthOverlayAnimationMixin {
    @Unique
    private static final int VCRAFT$BOSS_BAR_WIDTH = 182;
    @Unique
    private static final int VCRAFT$BOSS_BAR_HEIGHT = 5;
    @Unique
    private static final long VCRAFT$BOSS_BAR_ENTER_MS = 500L;
    @Unique
    private static final long VCRAFT$BOSS_BAR_EXIT_MS = 800L;
    @Unique
    private static final int VCRAFT$BOSS_BAR_SLIDE_PX = 32;
    @Unique
    private static final float VCRAFT$BOSS_BAR_ZERO_EPSILON = 1.0E-4F;
    @Shadow
    @Final
    private Minecraft minecraft;
    @Shadow
    @Final
    private Map<UUID, LerpingBossEvent> events;
    @Shadow
    @Final
    private static Identifier[] BAR_BACKGROUND_SPRITES;
    @Shadow
    @Final
    private static Identifier[] BAR_PROGRESS_SPRITES;
    @Shadow
    @Final
    private static Identifier[] OVERLAY_BACKGROUND_SPRITES;
    @Shadow
    @Final
    private static Identifier[] OVERLAY_PROGRESS_SPRITES;
    @Unique
    private final Map<UUID, BossBarRenderState.Snapshot> vcraft$lastSeenBossBars = new LinkedHashMap<>();
    @Unique
    private final Map<UUID, BossBarRenderState.Lingering> vcraft$lingeringBossBars = new LinkedHashMap<>();
    @Unique
    private final Map<UUID, Long> vcraft$bossBarAppearTimes = new LinkedHashMap<>();
    @Unique
    private final Map<UUID, Long> vcraft$bossBarZeroProgressTimes = new LinkedHashMap<>();

    @Inject(method = "update", at = @At("HEAD"))
    private void vcraft$captureRemovedBossBar(ClientboundBossEventPacket var1, CallbackInfo var2) {
        var1.dispatch(
            new Handler() {
                @Override
                public void add(UUID var1, Component var2x, float var3, BossBarColor var4, BossBarOverlay var5, boolean var6, boolean var7, boolean var8) {
                    BossHealthOverlayAnimationMixin.this.vcraft$updateZeroProgressState(var1, var3);
                }

                @Override
                public void remove(UUID var1) {
                    LerpingBossEvent var2x = BossHealthOverlayAnimationMixin.this.events.get(var1);
                    if (var2x != null) {
                        boolean var3 = BossHealthOverlayAnimationMixin.this.vcraft$shouldAnimateRemovedBossBarToZero(var1, var2x);
                        float var4 = BossHealthOverlayAnimationMixin.this.vcraft$getRemovedBossBarProgress(var1, var2x, var3);
                        BossHealthOverlayAnimationMixin.this.vcraft$lingeringBossBars
                            .put(
                                var1,
                                new BossBarRenderState.Lingering(
                                    var1, var2x.getName(), var2x.getColor(), var2x.getOverlay(), System.currentTimeMillis(), var4, var3
                                )
                            );
                        BossHealthOverlayAnimationMixin.this.vcraft$lastSeenBossBars.remove(var1);
                        BossHealthOverlayAnimationMixin.this.vcraft$bossBarAppearTimes.remove(var1);
                        BossHealthOverlayAnimationMixin.this.vcraft$bossBarZeroProgressTimes.remove(var1);
                    }
                }

                @Override
                public void updateProgress(UUID var1, float var2x) {
                    BossHealthOverlayAnimationMixin.this.vcraft$updateZeroProgressState(var1, var2x);
                }
            }
        );
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At("HEAD"), cancellable = true)
    private void vcraft$renderAnimatedBossBars(GuiGraphicsExtractor var1, CallbackInfo var2) {
        var2.cancel();
        this.vcraft$syncLingeringBossBars();
        if (!this.events.isEmpty() || !this.vcraft$lingeringBossBars.isEmpty()) {
            var1.nextStratum();
            Profiler.get().push("bossHealth");
            int var5 = var1.guiWidth();
            int var6 = 12;
            long var7 = System.currentTimeMillis();

            for (LerpingBossEvent var10 : this.events.values()) {
                if (var6 >= var1.guiHeight() / 3) {
                    break;
                }

                float var4 = var10.getProgress();
                float var3 = this.vcraft$getAppearProgress(var10.getId(), var7);
                var6 = this.vcraft$renderBossBar(
                    var1,
                    var5,
                    var6,
                    var10.getId(),
                    var10.getName(),
                    var10.getColor(),
                    var10.getOverlay(),
                    var4,
                    this.vcraft$getAppearYOffset(var3),
                    vcraft$easeOutCubic(var3)
                );
                this.vcraft$lastSeenBossBars
                    .put(var10.getId(), new BossBarRenderState.Snapshot(var10.getId(), var10.getName(), var10.getColor(), var10.getOverlay(), var4));
            }

            Iterator var15 = this.vcraft$lingeringBossBars.values().iterator();

            while (var15.hasNext()) {
                BossBarRenderState.Lingering var16 = (BossBarRenderState.Lingering)var15.next();
                if (this.events.containsKey(var16.id())) {
                    var15.remove();
                } else {
                    float var14 = Mth.clamp((float)(var7 - var16.removedAtMs()) / 800.0F, 0.0F, 1.0F);
                    float var13 = vcraft$easeInQuint(var14);
                    float var11 = var16.animateProgressToZero() ? Mth.clamp(var16.removedProgress() * (1.0F - var13), 0.0F, 1.0F) : var16.removedProgress();
                    float var12 = 1.0F - var13;
                    if (var14 >= 1.0F) {
                        var15.remove();
                    } else {
                        if (var6 >= var1.guiHeight() / 3) {
                            break;
                        }

                        var6 = this.vcraft$renderBossBar(
                            var1, var5, var6, var16.id(), var16.name(), var16.color(), var16.overlay(), var11, -var13 * 32.0F, var12
                        );
                    }
                }
            }

            Profiler.get().pop();
        }
    }

    @Inject(method = "reset", at = @At("HEAD"))
    private void vcraft$resetAnimatedBossBars(CallbackInfo var1) {
        this.vcraft$lastSeenBossBars.clear();
        this.vcraft$lingeringBossBars.clear();
        this.vcraft$bossBarAppearTimes.clear();
        this.vcraft$bossBarZeroProgressTimes.clear();
    }

    @Unique
    private int vcraft$renderBossBar(
        GuiGraphicsExtractor var1, int var2, int var3, UUID var4, Component var5, BossBarColor var6, BossBarOverlay var7, float var8, float var9, float var10
    ) {
        int var11 = var2 / 2 - 91;
        float var12 = vcraft$snapToPhysicalPixel(var3 + var9);
        int var13 = ARGB.white(Mth.clamp(var10, 0.0F, 1.0F));
        vcraft$drawSegment(var1, var11, var12, var6, var7, 182.0F, BAR_BACKGROUND_SPRITES, OVERLAY_BACKGROUND_SPRITES, var13);
        float var14 = Mth.clamp(var8 * 182.0F, 0.0F, 182.0F);
        if (var14 > 0.0F) {
            vcraft$drawSegment(var1, var11, var12, var6, var7, var14, BAR_PROGRESS_SPRITES, OVERLAY_PROGRESS_SPRITES, var13);
        }

        Font var15 = this.minecraft.font;
        int var16 = var15.width(var5);
        int var17 = var2 / 2 - var16 / 2;
        float var18 = vcraft$snapToPhysicalPixel(var12 - 9.0F);
        int var19 = (int)Math.floor(var18);
        var1.pose().pushMatrix();
        var1.pose().translate(0.0F, var18 - var19);
        var1.text(var15, var5, var17, var19, var13);
        var1.pose().popMatrix();
        return var3 + 10 + 9;
    }

    @Unique
    private static void vcraft$drawSegment(
        GuiGraphicsExtractor var0, int var1, float var2, BossBarColor var3, BossBarOverlay var4, float var5, Identifier[] var6, Identifier[] var7, int var8
    ) {
        float var9 = vcraft$getPhysicalScale();
        int var10 = Math.round(var1 * var9);
        int var11 = Math.round(var2 * var9);
        int var12 = Math.max(1, Math.round(182.0F * var9));
        int var13 = Math.max(1, Math.round(5.0F * var9));
        int var14 = vcraft$toPhysicalWidth(var5, var9, var12);
        if (var14 > 0) {
            var0.pose().pushMatrix();
            var0.pose().scale(1.0F / var9, 1.0F / var9);
            var0.blitSprite(RenderPipelines.GUI_TEXTURED, var6[var3.ordinal()], var12, var13, 0, 0, var10, var11, var14, var13, var8);
            if (var4 != BossBarOverlay.PROGRESS) {
                var0.blitSprite(RenderPipelines.GUI_TEXTURED, var7[var4.ordinal() - 1], var12, var13, 0, 0, var10, var11, var14, var13, var8);
            }

            var0.pose().popMatrix();
        }
    }

    @Unique
    private static int vcraft$toPhysicalWidth(float var0, float var1, int var2) {
        return var0 >= 182.0F ? var2 : Mth.clamp((int)Math.floor(var0 * var1), 0, var2);
    }

    @Unique
    private static float vcraft$getPhysicalScale() {
        Minecraft var0 = Minecraft.getInstance();
        return var0.getWindow() == null ? 1.0F : Math.max(1.0F, var0.getWindow().getGuiScale());
    }

    @Unique
    private static float vcraft$getBossBarTargetProgress(BossEvent var0) {
        return var0 instanceof LerpingBossEvent var1 ? ((LerpingBossEventAccessor)var1).vcraft$getTargetPercent() : var0.getProgress();
    }

    @Unique
    private float vcraft$getRemovedBossBarProgress(UUID var1, LerpingBossEvent var2, boolean var3) {
        if (var3) {
            return var2.getProgress();
        }

        BossBarRenderState.Snapshot var4 = this.vcraft$lastSeenBossBars.get(var1);
        return var4 != null ? var4.progress() : var2.getProgress();
    }

    @Unique
    private boolean vcraft$shouldAnimateRemovedBossBarToZero(UUID var1, LerpingBossEvent var2) {
        return this.vcraft$bossBarZeroProgressTimes.containsKey(var1) || vcraft$getBossBarTargetProgress(var2) <= 1.0E-4F;
    }

    @Unique
    private void vcraft$updateZeroProgressState(UUID var1, float var2) {
        if (var2 <= 1.0E-4F) {
            this.vcraft$bossBarZeroProgressTimes.put(var1, System.currentTimeMillis());
        } else {
            this.vcraft$bossBarZeroProgressTimes.remove(var1);
        }
    }

    @Unique
    private void vcraft$syncLingeringBossBars() {
        Iterator var1 = this.vcraft$lastSeenBossBars.entrySet().iterator();

        while (var1.hasNext()) {
            Entry var2 = (Entry)var1.next();
            if (!this.events.containsKey(var2.getKey())) {
                BossBarRenderState.Snapshot var3 = (BossBarRenderState.Snapshot)var2.getValue();
                this.vcraft$lingeringBossBars
                    .put(
                        (UUID)var2.getKey(),
                        new BossBarRenderState.Lingering(
                            var3.id(), var3.name(), var3.color(), var3.overlay(), System.currentTimeMillis(), var3.progress(), false
                        )
                    );
                this.vcraft$bossBarAppearTimes.remove(var2.getKey());
                this.vcraft$bossBarZeroProgressTimes.remove(var2.getKey());
                var1.remove();
            }
        }

        for (LerpingBossEvent var7 : this.events.values()) {
            this.vcraft$bossBarAppearTimes.putIfAbsent(var7.getId(), System.currentTimeMillis());
            BossBarRenderState.Snapshot var4 = this.vcraft$lastSeenBossBars.get(var7.getId());
            float var5 = var4 != null ? var4.progress() : var7.getProgress();
            this.vcraft$lastSeenBossBars
                .put(var7.getId(), new BossBarRenderState.Snapshot(var7.getId(), var7.getName(), var7.getColor(), var7.getOverlay(), var5));
            this.vcraft$lingeringBossBars.remove(var7.getId());
        }
    }

    @Unique
    private float vcraft$getAppearProgress(UUID var1, long var2) {
        long var4 = this.vcraft$bossBarAppearTimes.getOrDefault(var1, var2);
        return Mth.clamp((float)(var2 - var4) / 500.0F, 0.0F, 1.0F);
    }

    @Unique
    private float vcraft$getAppearYOffset(float var1) {
        return -(1.0F - vcraft$easeOutCubic(var1)) * 32.0F;
    }

    @Unique
    private static float vcraft$snapToPhysicalPixel(float var0) {
        float var1 = vcraft$getPhysicalScale();
        return Math.round(var0 * var1) / var1;
    }

    @Unique
    private static float vcraft$easeInCubic(float var0) {
        float var1 = Mth.clamp(var0, 0.0F, 1.0F);
        return var1 * var1 * var1;
    }

    @Unique
    private static float vcraft$easeInQuint(float var0) {
        float var1 = Mth.clamp(var0, 0.0F, 1.0F);
        return var1 * var1 * var1 * var1 * var1;
    }

    @Unique
    private static float vcraft$easeOutCubic(float var0) {
        float var1 = Mth.clamp(var0, 0.0F, 1.0F);
        float var2 = 1.0F - var1;
        return 1.0F - var2 * var2 * var2;
    }
}
