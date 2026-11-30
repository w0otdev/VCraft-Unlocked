package com.vcraft.reborn.client;

import com.vcraft.reborn.client.advancements.AdvancementsReloadedClient;
import com.vcraft.reborn.client.animation.TooltipAnimationState;
import com.vcraft.reborn.client.bubble.BubblePops;
import com.vcraft.reborn.client.combat.KillTracker;
import com.vcraft.reborn.client.compat.IrisCompat;
import com.vcraft.reborn.client.cosmetic.Cosmetics;
import com.vcraft.reborn.client.debug.FxTest;
import com.vcraft.reborn.client.drp.DiscordRP;
import com.vcraft.reborn.client.flatproj.FlatSprites;
import com.vcraft.reborn.client.gui.scroll.SmoothScrolling;
import com.vcraft.reborn.client.hud.feed.PickupEvents;
import com.vcraft.reborn.client.hud.feed.PickupFeed;
import com.vcraft.reborn.client.hud.feed.PickupFeedWidget;
import com.vcraft.reborn.client.hud.insight.InsightCard;
import com.vcraft.reborn.client.hud.manager.HudKeybindings;
import com.vcraft.reborn.client.hud.manager.HudManager;
import com.vcraft.reborn.client.hud.overlay.AbsorptionHeartsEffectRenderer;
import com.vcraft.reborn.client.hud.overlay.ArmorHudRenderer;
import com.vcraft.reborn.client.hud.overlay.DamageVignetteRenderer;
import com.vcraft.reborn.client.hud.overlay.FireOverlayHudRenderer;
import com.vcraft.reborn.client.hud.overlay.HeartDamageBurstRenderer;
import com.vcraft.reborn.client.hud.overlay.HeartDamagePopRenderer;
import com.vcraft.reborn.client.hud.overlay.PickupEffectRenderer;
import com.vcraft.reborn.client.hud.overlay.WorldFadeOverlayRenderer;
import com.vcraft.reborn.client.hud.rings.EffectStartTracker;
import com.vcraft.reborn.client.hud.util.BedWarsHudUtil;
import com.vcraft.reborn.client.hud.widget.ActionBarPreviewWidget;
import com.vcraft.reborn.client.hud.widget.ArmorStatusWidget;
import com.vcraft.reborn.client.hud.widget.AutoSprintWidget;
import com.vcraft.reborn.client.hud.widget.BedCounterHud;
import com.vcraft.reborn.client.hud.widget.BedToastOverlay;
import com.vcraft.reborn.client.hud.widget.BiomeWidget;
import com.vcraft.reborn.client.hud.widget.BlockBreakProgressWidget;
import com.vcraft.reborn.client.hud.widget.ComboCounterWidget;
import com.vcraft.reborn.client.hud.widget.CoordinatesWidget;
import com.vcraft.reborn.client.hud.widget.DayCounterWidget;
import com.vcraft.reborn.client.hud.widget.EffectIconWidget;
import com.vcraft.reborn.client.hud.widget.EventTimerHud;
import com.vcraft.reborn.client.hud.widget.FpsWidget;
import com.vcraft.reborn.client.hud.widget.GameTimeWidget;
import com.vcraft.reborn.client.hud.widget.HeldItemInfoWidget;
import com.vcraft.reborn.client.hud.widget.HotbarCpsWidget;
import com.vcraft.reborn.client.hud.widget.KeystrokesWidget;
import com.vcraft.reborn.client.hud.widget.KillCounterHud;
import com.vcraft.reborn.client.hud.widget.PingWidget;
import com.vcraft.reborn.client.hud.widget.ResourceCounterWidget;
import com.vcraft.reborn.client.hud.widget.ServerAddressHud;
import com.vcraft.reborn.client.hud.widget.TargetHudWidget;
import com.vcraft.reborn.client.hud.widget.TeamBedStatusHud;
import com.vcraft.reborn.client.hud.widget.UptimeWidget;
import com.vcraft.reborn.client.interact.InteractFx;
import com.vcraft.reborn.client.interact.place.PlaceAnimator;
import com.vcraft.reborn.client.motion.TooltipGlide;
import com.vcraft.reborn.client.motion.projectile.ProjectileTumble;
import com.vcraft.reborn.client.particles.Particles;
import com.vcraft.reborn.client.particles.armor.ArmorProtectionSparkle;
import com.vcraft.reborn.client.particles.combat.HitSparks;
import com.vcraft.reborn.client.particles.combat.LungeTrail;
import com.vcraft.reborn.client.particles.combat.SweepSlash;
import com.vcraft.reborn.client.particles.entity.GoldenAppleAura;
import com.vcraft.reborn.client.particles.entity.JumpBoost;
import com.vcraft.reborn.client.particles.item.ItemDropGlow;
import com.vcraft.reborn.client.particles.projectile.ChannelingTrident;
import com.vcraft.reborn.client.particles.projectile.EnderPearlBlink;
import com.vcraft.reborn.client.particles.projectile.MotionTrails;
import com.vcraft.reborn.client.particles.world.PotionDrinkRing;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.performance.FeatureSettingsSync;
import com.vcraft.reborn.client.performance.Keybindings;
import com.vcraft.reborn.client.render.BloodKillRenderer;
import com.vcraft.reborn.client.render.ExplosionVisuals;
import com.vcraft.reborn.client.render.TntExplosionBlastRenderer;
import com.vcraft.reborn.client.render.pipeline.FxPipelines;
import com.vcraft.reborn.client.tweak.StuckLoadingScreenFix;
import com.vcraft.reborn.client.util.EntityRenderCache;
import com.vcraft.reborn.client.util.LevelLifecycle;
import com.vcraft.reborn.client.visuality.VisualityClient;
import java.util.function.Consumer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.world.InteractionHand;

public class VCraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        try {
            ;
        } catch (Throwable var2) {
        }

        Config.get();
        FxPipelines.bootstrap();
        Keybindings.register();
        FeatureSettingsSync.initialize();
        SmoothScrolling.initialize();
        registerLegacyHud();
        ClientLifecycleEvents.CLIENT_STARTED.register(var0 -> IrisCompat.init());
        VisualityClient.initialize();
        InteractFx.initialize();
        new AdvancementsReloadedClient().onInitializeClient();
        Cosmetics.initialize();
        FxTest.initialize();
        BloodKillRenderer.getInstance().registerEvents();
        MotionTrails.initialize();
        Particles.initialize();
        HitSparks.initialize();
        SweepSlash.initialize();
        TntExplosionBlastRenderer.getInstance().registerEvents();
        ExplosionVisuals.initialize();
        AbsorptionHeartsEffectRenderer.getInstance().registerEvents();
        DamageVignetteRenderer.getInstance().registerEvents();
        WorldFadeOverlayRenderer.getInstance().registerEvents();
        HeartDamageBurstRenderer.getInstance().registerEvents();
        HeartDamagePopRenderer.getInstance().registerEvents();
        FireOverlayHudRenderer.getInstance().registerEvents();
        ArmorHudRenderer.getInstance().registerEvents();
        PickupEffectRenderer.getInstance().registerEvents();
        PickupFeed.init();
        PickupEvents.forwardToPickupEffectRenderer();
        EffectStartTracker.init();
        StuckLoadingScreenFix.initialize();
        ClientPlayConnectionEvents.JOIN.register((var0, var1, var2x) -> {
            TooltipAnimationState.reset();
            TooltipGlide.reset();
        });
        LevelLifecycle.initialize();
        registerLevelResets();
        DiscordRP.registerEvents();
    }

    private static void registerLevelResets() {
        Consumer var0 = LevelLifecycle::onLevelChanged;
        var0.accept(EntityRenderCache::clear);
        var0.accept(ArrowHitPlayerTracker::onLevelChanged);
        var0.accept(ShieldDisableSparkTracker::onLevelChanged);
        var0.accept(BubblePops::reset);
        var0.accept(() -> JumpBoost.getInstance().onLevelChanged());
        var0.accept(() -> GoldenAppleAura.getInstance().onLevelChanged());
        var0.accept(() -> PotionDrinkRing.getInstance().onLevelChanged());
        var0.accept(() -> ArmorProtectionSparkle.getInstance().onLevelChanged());
        var0.accept(() -> ItemDropGlow.getInstance().onLevelChanged());
        var0.accept(() -> ChannelingTrident.getInstance().onLevelChanged());
        var0.accept(() -> EnderPearlBlink.getInstance().onLevelChanged());
        var0.accept(() -> LungeTrail.getInstance().onLevelChanged());
        var0.accept(() -> ProjectileTumble.getInstance().onLevelChanged());
        var0.accept(HitSparks::forgetArrows);
        var0.accept(KillTracker::clear);
        var0.accept(FlatSprites::forgetLevel);
        var0.accept(PlaceAnimator::reset);
        var0.accept(BedWarsHudUtil::reset);
        var0.accept(InsightCard::reset);
    }

    private static void registerLegacyHud() {
        HudManager var0 = HudManager.getInstance();
        var0.register(new KeystrokesWidget());
        var0.register(new FpsWidget());
        var0.register(new PingWidget());
        var0.register(new CoordinatesWidget());
        var0.register(new HotbarCpsWidget());
        var0.register(new TargetHudWidget());
        var0.register(new ComboCounterWidget());
        var0.register(new ArmorStatusWidget());
        var0.register(new AutoSprintWidget());
        var0.register(new BiomeWidget());
        var0.register(new BlockBreakProgressWidget());
        var0.register(new BedCounterHud());
        var0.register(BedToastOverlay.getInstance());
        var0.register(new DayCounterWidget());
        var0.register(new EffectIconWidget());
        var0.register(new EventTimerHud());
        var0.register(new GameTimeWidget());
        var0.register(new HeldItemInfoWidget(InteractionHand.MAIN_HAND));
        var0.register(new HeldItemInfoWidget(InteractionHand.OFF_HAND));
        var0.register(new PickupFeedWidget());
        var0.register(new KillCounterHud());
        var0.register(new ResourceCounterWidget());
        var0.register(new ServerAddressHud());
        var0.register(new TeamBedStatusHud());
        var0.register(new UptimeWidget());
        var0.register(new ActionBarPreviewWidget());
        var0.registerEvents();
        BedToastOverlay.registerEvents();
        HudKeybindings.register();
    }
}
