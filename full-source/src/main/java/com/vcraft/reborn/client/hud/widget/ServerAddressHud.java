package com.vcraft.reborn.client.hud.widget;

import com.mojang.blaze3d.platform.NativeImage;
import com.vcraft.reborn.client.hud.manager.HudConfig;
import com.vcraft.reborn.client.hud.manager.HudWidget;
import com.vcraft.reborn.client.hud.util.HudDraw;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2fStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class ServerAddressHud extends HudWidget {
    private static final Logger LOGGER = LoggerFactory.getLogger("nexora-hud");
    private static final Identifier UNKNOWN_SERVER = Identifier.withDefaultNamespace("textures/misc/unknown_server.png");
    private static final Identifier LOGO_TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "hud/server_logo");
    private static final String UNKNOWN_ADDRESS = "Unknown Server";
    private static final String PREVIEW_ADDRESS = "play.example.net";
    private static final int LOGO_SOURCE = 32;
    private static final int PAD = 2;
    private static final int TEXT_GAP = 4;
    private static final int REFRESH_TICKS = 20;
    private String address;
    private int ticksUntilRefresh = 20;
    private String faviconAddress;
    private boolean logoRegistered;
    private Identifier logo = UNKNOWN_SERVER;

    public ServerAddressHud() {
        super("server_address", "Server Address");
        this.fallbackLayout(0.02F, 0.15F, true, false);
        this.address = currentAddress();
    }

    private static String currentAddress() {
        ServerData var0 = Minecraft.getInstance().getCurrentServer();
        return var0 != null && var0.ip != null && !var0.ip.isBlank() ? var0.ip : "Unknown Server";
    }

    @Override
    public void tick() {
        if (--this.ticksUntilRefresh <= 0) {
            this.ticksUntilRefresh = 20;
            this.address = currentAddress();
        }
    }

    @Override
    public void onLevelChanged() {
        this.releaseLogo();
        this.faviconAddress = null;
        this.address = currentAddress();
        this.ticksUntilRefresh = 20;
    }

    private void releaseLogo() {
        if (this.logoRegistered) {
            mc().getTextureManager().release(LOGO_TEXTURE);
            this.logoRegistered = false;
        }

        this.logo = UNKNOWN_SERVER;
    }

    private boolean hasContent() {
        return !mc().hasSingleplayerServer() && this.address != null && !this.address.isEmpty();
    }

    private void refreshFavicon() {
        if (!this.address.equals(this.faviconAddress)) {
            this.faviconAddress = this.address;
            this.releaseLogo();
            ServerData var2 = mc().getCurrentServer();
            byte[] var1 = var2 == null ? null : var2.getIconBytes();
            if (var1 != null) {
                try {
                    NativeImage var4 = NativeImage.read(var1);
                    mc().getTextureManager().register(LOGO_TEXTURE, new DynamicTexture(() -> "Nexora server logo", var4));
                    this.logoRegistered = true;
                    this.logo = LOGO_TEXTURE;
                } catch (Exception var5) {
                    LOGGER.warn("Failed to load server icon for {}", this.address, var5);
                    this.releaseLogo();
                }
            }
        }
    }

    private float logoSize(float var1) {
        float var2 = Mth.clamp(this.config().serverLogoScale, 0.25F, 4.0F);
        return Math.round(32.0F * var2 * var1) / var1;
    }

    private float contentHeight(float var1, float var2) {
        return Math.max(var1 + 2.0F / var2, 9.0F);
    }

    private float contentWidth(String var1, float var2) {
        return mc().font.width(var1) + 4 + var2 + 4.0F;
    }

    private String shownAddress() {
        return this.hasContent() ? this.address : "play.example.net";
    }

    @Override
    public int getWidth() {
        float var1 = this.renderPhysicalScale();
        return Mth.ceil(this.contentWidth(this.shownAddress(), this.logoSize(var1)));
    }

    @Override
    public int getHeight() {
        float var1 = this.renderPhysicalScale();
        return Mth.ceil(this.contentHeight(this.logoSize(var1), var1));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        if (this.hasContent()) {
            this.refreshFavicon();
            this.draw(var1, this.address, this.logo);
        }
    }

    @Override
    public void extractEditorRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        if (this.hasContent()) {
            this.refreshFavicon();
            this.draw(var1, this.address, this.logo);
        } else {
            this.renderPreviewContent(var1);
        }
    }

    @Override
    protected void renderPreviewContent(GuiGraphicsExtractor var1) {
        this.draw(var1, "play.example.net", UNKNOWN_SERVER);
    }

    private void draw(GuiGraphicsExtractor var1, String var2, Identifier var3) {
        HudConfig.WidgetConfig var4 = this.config();
        Font var5 = mc().font;
        float var6 = this.renderPhysicalScale();
        float var7 = this.logoSize(var6);
        float var8 = this.contentHeight(var7, var6);
        float var9 = this.contentWidth(var2, var7);
        if (var4.showBackground) {
            HudDraw.pillPhysical(var1, 0.0F, 0.0F, var9, var8, Math.round(var6), var6, var4.backgroundColor);
        }

        Matrix3x2fStack var10 = var1.pose();
        var10.pushMatrix();
        var10.translate(snap(2.0F, var6), snap((var8 - var7) / 2.0F, var6));
        var10.scale(var7 / 32.0F, var7 / 32.0F);
        var1.blit(RenderPipelines.GUI_TEXTURED, var3, 0, 0, 0.0F, 0.0F, 32, 32, 32, 32);
        var10.popMatrix();
        var10.pushMatrix();
        var10.translate(snap(2.0F + var7 + 4.0F, var6), snap((var8 - 9.0F) / 2.0F, var6));
        var1.text(var5, var2, 0, 0, var4.textColor, true);
        var10.popMatrix();
    }

    private static float snap(float var0, float var1) {
        return Math.round(var0 * var1) / var1;
    }
}
