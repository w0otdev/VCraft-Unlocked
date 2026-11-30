package com.vcraft.reborn.client.performance;

import com.vcraft.reborn.client.compat.IrisCompat;
import com.vcraft.reborn.client.flatproj.FlatProjectileSettings;
import com.vcraft.reborn.client.gui.living.LivingGuiSettings;
import com.vcraft.reborn.client.gui.scroll.ScrollSettings;
import com.vcraft.reborn.client.gui.typing.TypingSettings;
import com.vcraft.reborn.client.hud.insight.InsightSettings;
import com.vcraft.reborn.client.hud.rings.RingSettings;
import com.vcraft.reborn.client.hud.rings.RingStyle;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

@Environment(EnvType.CLIENT)
public final class FeatureSettingsSync {
    private FeatureSettingsSync() {
    }

    public static void initialize() {
        FlatProjectileSettings.arrows = () -> Config.particleEffectEnabled("flat_arrows") && !IrisCompat.shaderPackInUse();
        FlatProjectileSettings.tridents = () -> Config.particleEffectEnabled("flat_tridents") && !IrisCompat.shaderPackInUse();
        FlatProjectileSettings.fireworks = () -> Config.particleEffectEnabled("flat_fireworks") && !IrisCompat.shaderPackInUse();
        FlatProjectileSettings.streak = () -> Config.particleEffectEnabled("projectile_streak");
        apply();
        ClientTickEvents.END_CLIENT_TICK.register(var0 -> apply());
    }

    private static void apply() {
        LivingGuiSettings.inventory = true;
        LivingGuiSettings.hoverZoom = Config.particleEffectEnabled("living_hover_zoom");
        LivingGuiSettings.carriedMotion = Config.particleEffectEnabled("living_carried_motion");
        LivingGuiSettings.matchWiggle = Config.particleEffectEnabled("living_wiggle");
        LivingGuiSettings.resultShake = Config.particleEffectEnabled("living_result_shake");
        LivingGuiSettings.cursedNames = Config.particleEffectEnabled("cursed_names");
        LivingGuiSettings.toastSway = Config.particleEffectEnabled("toast_sway");
        RingSettings.enabled = Config.particleEffectEnabled("effect_rings");
        RingStyle var0 = Config.particleEffectEnabled("effect_ring_round") ? RingStyle.RING : RingStyle.BAR;
        if (RingSettings.style() != var0) {
            RingSettings.setStyle(var0);
        }

        ScrollSettings.enabled = Config.particleEffectEnabled("smooth_scroll");
        ScrollSettings.hotbarWrap = Config.particleEffectEnabled("hotbar_wrap");
        TypingSettings.enabled = Config.particleEffectEnabled("typing_fx");
        TypingSettings.signs = Config.particleEffectEnabled("typing_signs");
        TypingSettings.caretGlide = Config.particleEffectEnabled("caret_glide");
        InsightSettings.background = Config.particleEffectEnabled("insight_card") ? InsightSettings.Background.CARD : InsightSettings.Background.VANILLA;
    }
}
