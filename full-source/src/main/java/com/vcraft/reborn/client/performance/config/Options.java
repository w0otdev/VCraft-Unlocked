package com.vcraft.reborn.client.performance.config;

import com.vcraft.reborn.client.cosmetic.Cosmetics;
import com.vcraft.reborn.client.hud.manager.HudEditorScreen;
import com.vcraft.reborn.client.hud.manager.HudKeybindings;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.performance.Keybindings;
import com.vcraft.reborn.client.performance.ParticleEffect;
import com.vcraft.reborn.client.performance.ui.CreditsScreen;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class Options {
    private static final float SLIDER_MIN = 0.05F;
    private static final float SLIDER_SPAN = 0.95F;
    private static final BooleanSupplier ALWAYS = () -> true;
    private final Config config;

    public Options(Config var1) {
        this.config = var1;
    }

    public List<OptionEntry> entriesFor(Category var1) {
        return switch (var1) {
            case QUICK -> this.quickEntries();
            case HUD -> List.of(
                OptionEntry.action(
                    "Edit HUD",
                    () -> "Open the HUD Editor to toggle, move and customize widgets without pressing H.",
                    () -> "Edit",
                    () -> open(HudEditorScreen::new),
                    () -> false,
                    ALWAYS
                )
            );
            case OVERLAY -> this.overlayEntries();
            case ANIMATIONS -> this.animationEntries();
            case PARTICLES -> this.effectToggles(Category.PARTICLES);
            case SETTINGS -> this.settingsEntries(OptionEntry.KeybindTarget.NONE);
        };
    }

    public List<OptionEntry> settingsEntries(boolean var1) {
        return this.settingsEntries(var1 ? OptionEntry.KeybindTarget.OPEN_CONFIG : OptionEntry.KeybindTarget.NONE);
    }

    public List<OptionEntry> settingsEntries(OptionEntry.KeybindTarget var1) {
        ArrayList var2 = new ArrayList();
        var2.add(
            OptionEntry.keybind(
                "Settings panel key",
                () -> "Choose the key that opens Nexora settings. Esc to cancel, Backspace/Delete to unbind.",
                () -> var1 == OptionEntry.KeybindTarget.OPEN_CONFIG ? "Press a key..." : Keybindings.openConfigKeyLabel().getString(),
                OptionEntry.KeybindTarget.OPEN_CONFIG
            )
        );
        var2.add(
            OptionEntry.keybind(
                "HUD Editor key",
                () -> "Choose the key that opens the HUD Editor. Esc to cancel, Backspace/Delete to unbind.",
                () -> var1 == OptionEntry.KeybindTarget.OPEN_HUD_EDITOR ? "Press a key..." : HudKeybindings.openEditorKeyLabel().getString(),
                OptionEntry.KeybindTarget.OPEN_HUD_EDITOR
            )
        );
        var2.add(
            toggle(
                "Nexora menu background",
                "Show Nexora's custom main menu background instead of the vanilla panorama.",
                () -> !this.config.disableCustomMenuBackground,
                var1x -> this.config.setDisableCustomMenuBackground(!var1x)
            )
        );
        var2.add(
            toggle(
                "Join hint",
                "Show a chat reminder of the Nexora settings key when you join a world or server.",
                () -> this.config.showJoinHint,
                this.config::setShowJoinHint
            )
        );
        var2.add(
            toggle(
                "Sprint-hit slowdown",
                "Slow down and stop sprinting after you sprint-hit a player, like older PvP. Off is vanilla; some servers' anticheat may flag it.",
                () -> this.config.sprintHitSlowdown,
                this.config::setSprintHitSlowdown
            )
        );
        return var2;
    }

    private boolean explosionsOn() {
        return Config.particleEffectEnabled("tnt_explosion_blast");
    }

    private boolean insightCardOn() {
        return Config.particleEffectEnabled("insight_card");
    }

    private List<OptionEntry> quickEntries() {
        ArrayList var1 = new ArrayList();
        var1.add(
            OptionEntry.action(
                "Block highlight",
                () -> "Outline around the block you look at: Vanilla, Aqua, Pink, Gold, White or Rainbow. Click to switch.",
                () -> Cosmetics.blockHighlight().displayName(),
                Cosmetics::cycleBlockHighlight,
                () -> false,
                ALWAYS
            )
        );
        var1.add(
            OptionEntry.action(
                "Explosion style",
                () -> "Visual style for TNT and explosions: Classic, Neon, Anime, Pixel or Vanilla. Click to switch.",
                () -> Cosmetics.explosionStyleName(),
                Cosmetics::cycleExplosionStyle,
                () -> false,
                ALWAYS
            )
        );
        var1.add(
            OptionEntry.action(
                "Low graphics",
                () -> "Use the performance-first preset. Individual options can still be changed in each tab.",
                () -> this.isLowPreset() ? "Active" : "Apply",
                this::applyLowPreset,
                this::isLowPreset,
                ALWAYS
            )
        );
        var1.add(
            OptionEntry.action(
                "High graphics",
                () -> "Re-enable all visual effects. If Low graphics is active, your current low setup will be remembered.",
                () -> this.isFullPreset() ? "Active" : "Apply",
                this::applyFullPreset,
                this::isFullPreset,
                ALWAYS
            )
        );
        var1.add(
            toggle(
                "Particle physics",
                "Lets particles collide, bounce and push each other in scenes full of dust, fire, water or combat effects.",
                () -> !this.config.disableParticleInteractions,
                var1x -> this.config.setDisableParticleInteractions(!var1x)
            )
        );
        var1.add(
            toggle(
                "Limit particle count",
                "Keeps only part of the particles to reduce load in busy scenes.",
                () -> this.config.reduceParticleCaps,
                this.config::setReduceParticleCaps
            )
        );
        if (this.config.reduceParticleCaps) {
            var1.add(
                OptionEntry.slider(
                    "Particle amount",
                    () -> "How many particles to keep when Limit particle count is on. Lower is lighter, but effects look sparser.",
                    () -> Math.round(this.config.lowParticleMultiplier * 100.0F) + "%",
                    () -> this.config.lowParticleMultiplier < 0.999F,
                    ALWAYS,
                    () -> (this.config.lowParticleMultiplier - 0.05F) / 0.95F,
                    var1x -> {
                        double var3 = Math.max(0.0, Math.min(1.0, var1x));
                        this.config.setLowParticleMultiplier((float)Math.round((0.05F + var3 * 0.95F) * 100.0) / 100.0F);
                    }
                )
            );
        }

        var1.add(
            toggle(
                "World effect scans",
                "Looks for nearby enchanting tables and ender chests to draw their glyphs and glow. Turn off to save CPU in big bases.",
                () -> !this.config.disableWorldScans,
                var1x -> this.config.setDisableWorldScans(!var1x)
            )
        );
        var1.add(
            OptionEntry.action(
                "Credits", () -> "Who made Nexora and the third-party work it includes.", () -> "Open", () -> open(CreditsScreen::new), () -> false, ALWAYS
            )
        );
        return var1;
    }

    private List<OptionEntry> overlayEntries() {
        ArrayList var1 = new ArrayList();
        var1.add(
            toggle(
                "Hotbar key labels",
                "Show keybind names on the hotbar and offhand slots.",
                () -> !this.config.disableHotbarText,
                var1x -> this.config.setDisableHotbarText(!var1x)
            )
        );
        var1.add(
            toggle(
                "Raised hotbar",
                "Lift the hotbar, health and hunger 2 pixels off the bottom edge. Turn off for the vanilla position.",
                () -> this.config.raiseHotbar,
                this.config::setRaiseHotbar
            )
        );
        var1.add(
            toggle(
                "Totem counter",
                "Show a totem icon and how many totems you carry above the XP bar.",
                () -> this.config.showTotemCounter,
                this.config::setShowTotemCounter
            )
        );
        var1.add(
            toggle(
                "Hide scoreboard numbers",
                "Hide the red score numbers on the sidebar scoreboard and give its text a shadow. Turn off to see the scores.",
                () -> this.config.hideScoreboardNumbers,
                this.config::setHideScoreboardNumbers
            )
        );
        var1.add(
            toggle(
                "Held item info",
                "Show an extended tooltip for the held item when switching items, including enchantments, lore, container contents and extra info.",
                () -> !this.config.disableHeldItemInfo,
                var1x -> this.config.setDisableHeldItemInfo(!var1x)
            )
        );
        if (!this.config.disableHeldItemInfo) {
            var1.add(
                OptionEntry.slider(
                    "Held item info size",
                    () -> "How big the held item info card is. Smaller keeps more of the screen clear.",
                    () -> Math.round(this.config.heldItemInfoScale * 100.0F) + "%",
                    () -> this.config.heldItemInfoScale < 0.999F,
                    ALWAYS,
                    () -> (this.config.heldItemInfoScale - 0.5F) / 0.5F,
                    var1x -> this.config.setHeldItemInfoScale((float)Math.round((0.5 + Math.max(0.0, Math.min(1.0, var1x)) * 0.5) * 20.0) / 20.0F)
                )
            );
            var1.add(
                OptionEntry.slider(
                    "Held item info height",
                    () -> "Lifts the held item info card above its normal place, clear of other HUD elements.",
                    () -> this.config.heldItemInfoRaise == 0 ? "Default" : "+" + this.config.heldItemInfoRaise + " px",
                    () -> this.config.heldItemInfoRaise > 0,
                    ALWAYS,
                    () -> this.config.heldItemInfoRaise / 80.0,
                    var1x -> this.config.setHeldItemInfoRaise((int)Math.round(Math.max(0.0, Math.min(1.0, var1x)) * 16.0) * 5)
                )
            );
            var1.add(
                OptionEntry.slider(
                    "Held item info background",
                    () -> "Opacity of the card behind the held item info. 0% shows the text only."
                        + (this.insightCardOn() ? "" : " Needs the Item insight card effect."),
                    () -> this.config.heldItemInfoBackground < 0.001F ? "Off" : Math.round(this.config.heldItemInfoBackground * 100.0F) + "%",
                    () -> Math.abs(this.config.heldItemInfoBackground - 0.8F) > 0.001F,
                    this::insightCardOn,
                    () -> this.config.heldItemInfoBackground,
                    var1x -> this.config.setHeldItemInfoBackground((float)Math.round(Math.max(0.0, Math.min(1.0, var1x)) * 20.0) / 20.0F)
                )
            );
        }

        var1.addAll(this.effectToggles(Category.OVERLAY));
        return var1;
    }

    private List<OptionEntry> animationEntries() {
        ArrayList var1 = new ArrayList();
        var1.add(
            toggle(
                "Block place animation",
                "Newly placed blocks appear with an animation. Turn off to show them instantly and reduce load when building fast.",
                () -> !this.config.disableBlockPlacementAnimation,
                var1x -> this.config.setDisableBlockPlacementAnimation(!var1x)
            )
        );
        var1.add(
            OptionEntry.action(
                "Block place style",
                () -> "Smooth: blocks ease into place quickly. Bouncy: they overshoot, wobble and settle (the earlier look). Click to switch."
                    + (this.config.disableBlockPlacementAnimation ? " Needs Block place animation." : ""),
                () -> this.config.bouncyBlockPlacement ? "Bouncy" : "Smooth",
                () -> this.config.setBouncyBlockPlacement(!this.config.bouncyBlockPlacement),
                () -> false,
                () -> !this.config.disableBlockPlacementAnimation
            )
        );
        var1.add(
            toggle(
                "Dropped item physics",
                "Dropped items lie flat on the ground and tumble while airborne. Turn off to use vanilla item rendering.",
                () -> !this.config.disableItemPhysics,
                var1x -> this.config.setDisableItemPhysics(!var1x)
            )
        );
        var1.add(
            toggle(
                "Projectile physics",
                "Makes arrows, snowballs, eggs and other projectiles spin in flight. Turn off to stop the spinning.",
                () -> !this.config.disableProjectilePhysics,
                var1x -> this.config.setDisableProjectilePhysics(!var1x)
            )
        );
        var1.add(
            toggle(
                "Container open animation",
                "Animates container screens when they open. Turn off to open them instantly.",
                () -> !this.config.disableContainerOpenAnimation,
                var1x -> this.config.setDisableContainerOpenAnimation(!var1x)
            )
        );
        var1.add(
            toggle(
                "Recipe book animation",
                "Slides the recipe book in and out in crafting screens. Turn off to toggle it instantly.",
                () -> !this.config.disableRecipeBookAnimation,
                var1x -> this.config.setDisableRecipeBookAnimation(!var1x)
            )
        );
        var1.add(
            toggle(
                "Hotbar selector animation",
                "Makes the hotbar selector slide between slots. Turn off to snap instantly like vanilla.",
                () -> !this.config.disableHotbarSelectorAnimation,
                var1x -> this.config.setDisableHotbarSelectorAnimation(!var1x)
            )
        );
        var1.add(
            toggle(
                "Hotbar slot animation",
                "Hotbar items pop, rotate and react when they change. Off by default; off keeps vanilla's static slots.",
                () -> !this.config.disableHotbarSlotAnimation,
                var1x -> this.config.setDisableHotbarSlotAnimation(!var1x)
            )
        );
        var1.add(
            toggle(
                "Hotbar tooltip animation",
                "Animates the hotbar item name tooltip with scale, fade and slide. Turn off to use the vanilla tooltip.",
                () -> !this.config.disableHotbarTooltipAnimation,
                var1x -> this.config.setDisableHotbarTooltipAnimation(!var1x)
            )
        );
        var1.add(
            toggle(
                "Fire color effect",
                "Overlays animated fire colors on burning entities. Turn off to use the vanilla fire layer.",
                () -> !this.config.disableBurningEntityColorAnimation,
                var1x -> this.config.setDisableBurningEntityColorAnimation(!var1x)
            )
        );
        var1.add(
            toggle(
                "Hit color",
                "Flashes a color overlay on entities when they are hit. Turn off to use the vanilla damage effect.",
                () -> !this.config.disableHitColorAnimation,
                var1x -> this.config.setDisableHitColorAnimation(!var1x)
            )
        );
        var1.addAll(this.effectToggles(Category.ANIMATIONS));
        return var1;
    }

    private List<OptionEntry> effectToggles(Category var1) {
        ArrayList var2 = new ArrayList();

        for (ParticleEffect var4 : ParticleEffect.allForCategory(var1)) {
            String var5 = var4.id();
            var2.add(
                toggle(
                    var4.title(),
                    var4.summary(),
                    () -> !this.config.disabledParticleEffects.contains(var5),
                    var2x -> this.config.setParticleEffectDisabled(var5, !var2x)
                )
            );
            if (var5.equals("rain_water_circle")) {
                var2.add(this.vanillaRainSplashes());
            }
        }

        return var2;
    }

    private OptionEntry vanillaRainSplashes() {
        BooleanSupplier var1 = () -> Config.particleEffectEnabled("rain_water_circle");
        BooleanSupplier var2 = () -> this.config.vanillaRainSplashes;
        return OptionEntry.toggle(
            "Vanilla rain splashes",
            () -> "Keep Minecraft's rain splashes where no ripple appears. Off: ripples replace them." + (var1.getAsBoolean() ? "" : " Needs Rain ripples."),
            () -> this.config.setVanillaRainSplashes(!this.config.vanillaRainSplashes),
            var2,
            var1,
            var2
        );
    }

    private static OptionEntry toggle(String var0, String var1, BooleanSupplier var2, Consumer<Boolean> var3) {
        return OptionEntry.toggle(var0, () -> var1, () -> var3.accept(!var2.getAsBoolean()), var2, ALWAYS, var2);
    }

    private static void open(Function<Screen, Screen> var0) {
        Minecraft var1 = Minecraft.getInstance();
        var1.gui.setScreen((Screen)var0.apply(var1.gui.screen()));
    }

    public boolean lowMode() {
        return this.config.lowMode;
    }

    public boolean isLowPreset() {
        return this.config.isLowPreset();
    }

    public boolean isFullPreset() {
        return this.config.isFullPreset();
    }

    public boolean isCustomPreset() {
        return !this.isLowPreset() && !this.isFullPreset();
    }

    public String statusText() {
        if (this.isLowPreset()) {
            return "Low graphics";
        } else {
            return this.isFullPreset() ? "High graphics" : "Custom graphics";
        }
    }

    public void applyLowPreset() {
        this.config.applyLowPreset();
    }

    public void applyFullPreset() {
        this.config.applyFullPreset();
    }
}
