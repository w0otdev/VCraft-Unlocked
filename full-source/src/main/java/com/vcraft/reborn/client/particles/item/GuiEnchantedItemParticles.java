package com.vcraft.reborn.client.particles.item;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.motion.Ease;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.render.pipeline.VCraftRenderTypes;
import com.vcraft.reborn.mixin.client.AbstractContainerScreenAccessor;
import com.vcraft.reborn.mixin.client.GuiGraphicsAccessor;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
public final class GuiEnchantedItemParticles {
    private static final GuiEnchantedItemParticles INSTANCE = new GuiEnchantedItemParticles();
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/galactic_alphabet.png");
    private static final int GLYPHS = 16;
    private static final int ATLAS = 5;
    private static final int DEEP = 6099376;
    private static final int LIGHT = 16480253;
    private final List<GuiEnchantedItemParticles.Burst> bursts = new ArrayList<>();

    private GuiEnchantedItemParticles() {
    }

    public static GuiEnchantedItemParticles getInstance() {
        return INSTANCE;
    }

    private static boolean enabled() {
        Config.get();
        return Config.particleEffectEnabled("gui_enchanted_item_particles");
    }

    public void spawnForEnchantment(EnchantmentMenu var1) {
        Minecraft var3 = Minecraft.getInstance();
        if (var3.isSameThread() && enabled()) {
            Screen var4 = var3.gui.screen();
            EnchantmentScreen var2;
            if (var4 instanceof EnchantmentScreen && (var2 = (EnchantmentScreen)var4).getMenu() == var1) {
                this.start(var2, var1, 0);
            }
        }
    }

    public void spawnForAnvilResult(AnvilMenu var1, ItemStack var2) {
        Minecraft var4 = Minecraft.getInstance();
        if (var4.isSameThread() && enabled() && !var2.isEmpty() && (var2.isEnchanted() || var2.hasFoil())) {
            Screen var5 = var4.gui.screen();
            AnvilScreen var3;
            if (var5 instanceof AnvilScreen && (var3 = (AnvilScreen)var5).getMenu() == var1) {
                this.start(var3, var1, 2);
            }
        }
    }

    private void start(AbstractContainerScreen<?> var1, AbstractContainerMenu var2, int var3) {
        if (var3 >= 0 && var3 < var2.slots.size()) {
            GuiEnchantedItemParticles.Burst var4 = new GuiEnchantedItemParticles.Burst();
            var4.screen = var1;
            var4.slot = var2.slots.get(var3);
            var4.startMs = System.currentTimeMillis();

            for (int var5 = 0; var5 < 16; var5++) {
                float var6 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
                GuiEnchantedItemParticles.Glyph var7 = new GuiEnchantedItemParticles.Glyph(
                    Mth.cos(var6),
                    Mth.sin(var6),
                    Fx.range(8.0F, 18.0F),
                    Fx.range(4.0F, 9.0F),
                    Fx.signed(1.0F),
                    Fx.range(0.0F, 0.2F),
                    Fx.range(0.45F, 0.95F),
                    Fx.range(4.0F, 7.5F),
                    Fx.RANDOM.nextInt(25),
                    ARGB.srgbLerp(Fx.RANDOM.nextFloat(), 6099376, 16480253) & 16777215
                );
                var4.glyphs.add(var7);
                var4.endSeconds = Math.max(var4.endSeconds, var7.delay() + var7.life());
            }

            this.bursts.add(var4);
        }
    }

    public boolean shouldRender(AbstractContainerScreen<?> var1) {
        long var2 = System.currentTimeMillis();
        this.bursts.removeIf(var3 -> var3.screen != var1 || (float)(var2 - var3.startMs) / 1000.0F >= var3.endSeconds);
        return !this.bursts.isEmpty();
    }

    public void renderScreen(AbstractContainerScreen<?> var1, GuiGraphicsExtractor var2) {
        if (enabled() && var2 instanceof GuiGraphicsAccessor && var1 instanceof AbstractContainerScreenAccessor) {
            GuiGraphicsAccessor var3 = (GuiGraphicsAccessor)var2;
            AbstractContainerScreenAccessor var4 = (AbstractContainerScreenAccessor)var1;
            GuiRenderState var5 = var3.vcraft$getGuiRenderState();
            if (var5 != null) {
                long var6 = System.currentTimeMillis();
                ArrayList var8 = new ArrayList();

                for (GuiEnchantedItemParticles.Burst var10 : this.bursts) {
                    float var11 = var4.vcraft$getLeftPos() + var10.slot.x + 8.0F;
                    float var12 = var4.vcraft$getTopPos() + var10.slot.y + 8.0F;
                    float var13 = (float)(var6 - var10.startMs) / 1000.0F;

                    for (GuiEnchantedItemParticles.Glyph var15 : var10.glyphs) {
                        float var16 = (var13 - var15.delay()) / var15.life();
                        if (!(var16 < 0.0F) && !(var16 >= 1.0F)) {
                            float var17 = var15.radius() * Ease.outQuad(var16);
                            float var18 = var11 + var15.dirX() * var17 + var15.drift() * var16;
                            float var19 = var12 + var15.dirY() * var17 - var15.lift() * var16;
                            float var20 = var15.size() * (1.0F - 0.3F * var16) * 0.5F;
                            float var21 = var15.tile() % 5 / 5.0F;
                            float var22 = var15.tile() / 5 / 5.0F;
                            var8.add(
                                new GuiEnchantedItemParticles.Quad(
                                    var18 - var20,
                                    var19 - var20,
                                    var18 + var20,
                                    var19 + var20,
                                    var21,
                                    var22,
                                    var21 + 0.2F,
                                    var22 + 0.2F,
                                    ARGB.color(0.85F * (1.0F - var16), var15.color())
                                )
                            );
                        }
                    }
                }

                if (!var8.isEmpty()) {
                    TextureSetup var23 = TextureSetup.singleTexture(
                        Minecraft.getInstance().getTextureManager().getTexture(TEXTURE).getTextureView(),
                        RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST)
                    );
                    Matrix3x2f var24 = new Matrix3x2f(var2.pose());
                    var5.addGuiElement(
                        new GuiEnchantedItemParticles.GlyphQuads(
                            VCraftRenderTypes.guiAdditiveTextured(),
                            var23,
                            var24,
                            var8,
                            new ScreenRectangle(0, 0, var1.width, var1.height).transformMaxBounds(var24)
                        )
                    );
                }
            }
        }
    }

    private static final class Burst {
        AbstractContainerScreen<?> screen;
        Slot slot;
        long startMs;
        float endSeconds;
        final List<GuiEnchantedItemParticles.Glyph> glyphs = new ArrayList<>(16);
    }

    private record Glyph(float dirX, float dirY, float radius, float lift, float drift, float delay, float life, float size, int tile, int color) {
    }

    private record GlyphQuads(
        RenderPipeline pipeline, TextureSetup textureSetup, Matrix3x2f pose, List<GuiEnchantedItemParticles.Quad> quads, ScreenRectangle bounds
    ) implements GuiElementRenderState {
        @Override
        public void buildVertices(VertexConsumer var1) {
            for (GuiEnchantedItemParticles.Quad var3 : this.quads) {
                var1.addVertexWith2DPose(this.pose, var3.x0(), var3.y1()).setUv(var3.u0(), var3.v1()).setColor(var3.color());
                var1.addVertexWith2DPose(this.pose, var3.x1(), var3.y1()).setUv(var3.u1(), var3.v1()).setColor(var3.color());
                var1.addVertexWith2DPose(this.pose, var3.x1(), var3.y0()).setUv(var3.u1(), var3.v0()).setColor(var3.color());
                var1.addVertexWith2DPose(this.pose, var3.x0(), var3.y0()).setUv(var3.u0(), var3.v0()).setColor(var3.color());
            }
        }

        @Override
        public ScreenRectangle scissorArea() {
            return null;
        }
    }

    private record Quad(float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, int color) {
    }
}
