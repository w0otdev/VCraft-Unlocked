package com.vcraft.reborn.client.hud.manager;

import com.vcraft.reborn.client.hud.widget.EffectIconWidget;
import com.vcraft.reborn.client.util.LevelLifecycle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class HudManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("vcraft-reborn");
    private static final Identifier HUD_ELEMENT_ID = Identifier.fromNamespaceAndPath("vcraft", "legacy_hud_overlay");
    private static final HudManager INSTANCE = new HudManager();
    private final List<HudWidget> widgets = new ArrayList<>();
    private final List<HudWidget> widgetsView = Collections.unmodifiableList(this.widgets);
    private final Set<String> reportedFailures = new HashSet<>();
    private boolean eventsRegistered;

    private HudManager() {
    }

    public static HudManager getInstance() {
        return INSTANCE;
    }

    public void register(HudWidget var1) {
        this.widgets.add(var1);
    }

    public List<HudWidget> getWidgets() {
        return this.widgetsView;
    }

    public void saveConfig() {
        HudConfig.get().save();
    }

    public void registerEvents() {
        if (!this.eventsRegistered) {
            this.eventsRegistered = true;
            ClientTickEvents.END_CLIENT_TICK.register(this::tick);
            LevelLifecycle.onLevelChanged(() -> this.widgets.forEach(HudWidget::onLevelChanged));
            HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR, HUD_ELEMENT_ID, this::render);

            try {
                HudElementRegistry.replaceElement(VanillaHudElements.MOB_EFFECTS, var0 -> (var1x, var2x) -> {
                    if (!EffectIconWidget.shouldHideVanillaHud()) {
                        var0.extractRenderState(var1x, var2x);
                    }
                });
            } catch (IllegalArgumentException var4) {
                LOGGER.debug("Vanilla effect icons element not available yet; leaving it as is", var4);
            }

            HudConfig var1 = HudConfig.get();
            long var2 = this.widgets.stream().filter(HudWidget::isVisible).count();
            LOGGER.info("Nexora HUD config {} (hudEnabled={}, widgets={}, visible={})", var1.path(), var1.hudEnabled, this.widgets.size(), var2);
        }
    }

    private void tick(Minecraft var1) {
        if (var1.player != null && var1.level != null) {
            for (HudWidget var3 : this.widgets) {
                try {
                    if (var3.isVisible()) {
                        var3.tick();
                    }
                } catch (VirtualMachineError var5) {
                    throw var5;
                } catch (Throwable var6) {
                    this.reportFailure("tick", var3, var6);
                }
            }
        }
    }

    private void render(GuiGraphicsExtractor var1, DeltaTracker var2) {
        Minecraft var3 = Minecraft.getInstance();
        if (var3.player != null && var3.level != null && !(var3.gui.screen() instanceof HudEditorScreen)) {
            int var4 = var1.guiWidth();
            int var5 = var1.guiHeight();
            Matrix3x2fStack var6 = var1.pose();

            for (HudWidget var8 : this.widgets) {
                boolean var9 = false;

                try {
                    if (var8.isVisible()) {
                        var6.pushMatrix();
                        var9 = true;
                        var6.translate(var8.screenX(var4), var8.screenY(var5));
                        float var10 = var8.effectiveScale();
                        var6.scale(var10, var10);
                        var8.extractRenderState(var1, var2);
                    }
                } catch (VirtualMachineError var15) {
                    throw var15;
                } catch (Throwable var16) {
                    this.reportFailure("render", var8, var16);
                } finally {
                    if (var9) {
                        var6.popMatrix();
                    }
                    continue;
                }
            }
        }
    }

    private void reportFailure(String var1, HudWidget var2, Throwable var3) {
        if (this.reportedFailures.add(var1 + ":" + var2.getId())) {
            LOGGER.warn("Nexora HUD widget '{}' failed during {}; remaining widgets will continue rendering", var2.getId(), var1, var3);
        }
    }
}
