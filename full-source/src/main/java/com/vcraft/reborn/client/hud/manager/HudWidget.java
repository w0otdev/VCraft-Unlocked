package com.vcraft.reborn.client.hud.manager;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

@Environment(EnvType.CLIENT)
public abstract class HudWidget {
    public static final float CONFIG_GUI_SCALE = 3.0F;
    private final String id;
    private final String displayName;
    private final boolean storedBeforeConstruction;

    protected HudWidget(String var1, String var2) {
        this.id = var1;
        this.displayName = var2;
        this.storedBeforeConstruction = HudConfig.get().hasWidget(var1);
    }

    public final String getId() {
        return this.id;
    }

    public final String getDisplayName() {
        return this.displayName;
    }

    public HudConfig.WidgetConfig config() {
        return HudConfig.get().getWidget(this.id);
    }

    public boolean isVisible() {
        return HudConfig.get().hudEnabled && this.config().enabled;
    }

    public abstract int getWidth();

    public abstract int getHeight();

    public int editorBoundsX() {
        return 0;
    }

    public int editorBoundsY() {
        return 0;
    }

    public int editorBoundsWidth() {
        return this.getWidth();
    }

    public int editorBoundsHeight() {
        return this.getHeight();
    }

    public int scaledWidth() {
        return Math.round(this.editorBoundsWidth() * this.effectiveScale());
    }

    public int scaledHeight() {
        return Math.round(this.editorBoundsHeight() * this.effectiveScale());
    }

    public abstract void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2);

    public void extractEditorRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        this.extractRenderState(var1, var2);
    }

    protected void renderPreviewContent(GuiGraphicsExtractor var1) {
    }

    public void tick() {
    }

    public void onLevelChanged() {
    }

    public int screenX(int var1) {
        return (int)(this.config().posX * var1);
    }

    public int screenY(int var1) {
        return (int)(this.config().posY * var1);
    }

    public float posXFromScreenX(int var1, int var2) {
        return (float)var1 / var2;
    }

    public float posYFromScreenY(int var1, int var2) {
        return (float)var1 / var2;
    }

    public float effectiveScale() {
        return this.config().scale * guiScaleMultiplier();
    }

    public float renderPhysicalScale() {
        return Math.max(currentGuiScale() * Math.max(this.effectiveScale(), 1.0E-4F), 1.0E-4F);
    }

    public static float currentGuiScale() {
        Minecraft var0 = Minecraft.getInstance();
        return var0 != null && var0.getWindow() != null ? Math.max(var0.getWindow().getGuiScale(), 1.0E-4F) : 3.0F;
    }

    public static float guiScaleMultiplier() {
        return HudConfig.get().scaleWithGuiScale ? currentGuiScale() / 3.0F : 1.0F;
    }

    public static float configScaleFromEffectiveScale(float var0) {
        return var0 / guiScaleMultiplier();
    }

    protected static Minecraft mc() {
        return Minecraft.getInstance();
    }

    protected final void fallbackLayout(float var1, float var2, Boolean var3, boolean var4) {
        HudConfig.WidgetConfig var5 = this.config();
        boolean var6 = var4 ? !this.storedBeforeConstruction : var5.posX == 0.5F && var5.posY == 0.5F;
        if (var6) {
            var5.posX = var1;
            var5.posY = var2;
            if (var3 != null) {
                var5.showBackground = var3;
            }
        }
    }
}
