package com.vcraft.reborn.client.performance.ui;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public final class CreditsScreen extends Screen {
    private static final int LINE = 11;
    private static final List<String> LINES = List.of(
        "#Nexora",
        "By XylophVex_99",
        "",
        "#Third-party work (MIT unless noted)",
        "Visuality - PinkGoosik",
        "Fancy World Animations - maDU59",
        "Interactive Hotbar - DerpDerpling",
        "WalksyLib - Walksy",
        "Advancements Reloaded - 42atomys, AdvancementInfo - Gbl",
        "Fancy Glint shaders - archon_andromeda (CC BY 4.0)",
        "",
        "#Libraries",
        "MixinExtras - LlamaLad7 (MIT)",
        "JNA - JNA contributors (Apache-2.0)",
        "Fabric Loader and Fabric API - FabricMC (Apache-2.0)",
        "",
        "Full licence texts: THIRD_PARTY_NOTICES.md inside the mod jar.",
        "Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft."
    );
    private final Screen parent;

    public CreditsScreen(Screen var1) {
        super(Component.literal("Nexora Credits"));
        this.parent = var1;
    }

    private int panelWidth() {
        return Math.min(this.width - 32, 340);
    }

    private int panelHeight() {
        return Math.min(this.height - 32, LINES.size() * 11 + 52);
    }

    @Override
    protected void init() {
        int var1 = (this.width - this.panelWidth()) / 2;
        int var2 = (this.height - this.panelHeight()) / 2;
        this.addRenderableWidget(new FlatButton(var1 + this.panelWidth() - 26, var2 + 7, 18, 18, Component.literal("x"), this::onClose, false, false));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
        int var5 = this.panelWidth();
        int var6 = this.panelHeight();
        int var7 = (this.width - var5) / 2;
        int var8 = (this.height - var6) / 2;
        var1.fill(0, 0, this.width, this.height, 1711276032);
        var1.fill(var7, var8, var7 + var5, var8 + var6, -434496998);
        var1.fill(var7 + 1, var8 + 1, var7 + var5 - 1, var8 + 32, -266523852);
        var1.outline(var7, var8, var5, var6, 1715629446);
        var1.text(this.font, "Nexora Credits", var7 + 12, var8 + 12, -1, false);
        int var9 = var8 + 40;

        for (String var11 : LINES) {
            if (var11.startsWith("#")) {
                var1.text(this.font, var11.substring(1), var7 + 12, var9, -13719297, false);
            } else if (!var11.isEmpty()) {
                var1.text(this.font, var11, var7 + 12, var9, -5592406, false);
            }

            var9 += 11;
        }

        super.extractRenderState(var1, var2, var3, var4);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}
