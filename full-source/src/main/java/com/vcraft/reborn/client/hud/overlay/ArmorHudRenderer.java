package com.vcraft.reborn.client.hud.overlay;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.vcraft.reborn.client.gui.scroll.PixelGrid;
import com.vcraft.reborn.client.motion.Ease;
import com.vcraft.reborn.client.motion.MotionClock;
import com.vcraft.reborn.client.render.pipeline.VCraftRenderTypes;
import java.io.IOException;
import java.io.InputStream;
import java.util.IdentityHashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudStatusBarHeightRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import org.joml.Matrix3x2fStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class ArmorHudRenderer {
    private static final Logger LOGGER = LoggerFactory.getLogger("vcraft-reborn");
    private static final ArmorHudRenderer INSTANCE = new ArmorHudRenderer();
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/overlay/armor/armor_chroma.png");
    private static final Identifier GLINT = Identifier.withDefaultNamespace("textures/misc/enchanted_glint_item.png");
    private static final int SHEET_W = 81;
    private static final int SHEET_H = 18;
    private static final int ICON = 9;
    private static final int HALF = 5;
    private static final int ICONS = 10;
    private static final int POINTS = 20;
    private static final int BAR_WIDTH = 81;
    private static final int BAR_HEIGHT = 10;
    private static final int MASK_ALPHA = 16;
    private static final int HALF_DIVIDER_U = 0;
    private static final int SPLIT_DIVIDER_U = 9;
    private static final int BACKGROUND_U = 18;
    private static final int HELPER_V = 9;
    private static final int GLINT_COLOR = -855638017;
    private static final long GLINT_PERIOD_MS = 3000L;
    private static final float GLINT_TEXELS_PER_PIXEL = 4.0F;
    private static final float GLINT_SCROLL_TEXELS = 64.0F;
    private static final long FLASH_MS = 200L;
    private static final float SLIDE_DISTANCE = 12.0F;
    private static final long SLIDE_STAGGER_MS = 40L;
    private static final float SLIDE_MS_PER_UNIT = 220.0F;
    private static final float PROGRESS_EPSILON = 1.0E-4F;
    private static final float GLIDE_RATE = 16.0F;
    private static final float GLIDE_MAX_DT = 0.05F;
    private static final float GLIDE_SNAP = 0.05F;
    private static final long GLIDE_STALE_MS = 250L;
    private static final EquipmentSlot[] SLOTS = new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
    private static Map<Item, ArmorHudRenderer.Piece> pieces;
    private boolean registered;
    private ArmorHudRenderer.Snapshot current;
    private int entityId = Integer.MIN_VALUE;
    private final long[] flashStart = new long[20];
    private final ArmorHudRenderer.Material[] flashMaterial = new ArmorHudRenderer.Material[20];
    private final float[] progress = new float[10];
    private final float[] slideFrom = new float[10];
    private final float[] slideTo = new float[10];
    private final long[] slideStart = new long[10];
    private final long[] slideDelay = new long[10];
    private final long[] slideDuration = new long[10];
    private final boolean[] sliding = new boolean[10];
    private boolean glideStarted;
    private float glideTop;
    private long glideLastMs;
    private boolean[] mask;
    private int maskWidth;
    private int maskHeight;
    private Object maskSource;
    private boolean maskLoaded;

    private ArmorHudRenderer() {
        this.clearFlashes();
    }

    public static ArmorHudRenderer getInstance() {
        return INSTANCE;
    }

    public void registerEvents() {
        if (!this.registered) {
            this.registered = true;
            HudStatusBarHeightRegistry.addLeft(VanillaHudElements.ARMOR_BAR, var1 -> {
                long var2 = MotionClock.now();
                if (!this.sync(var2)) {
                    return 0;
                } else {
                    return this.current.level <= 0 && !this.animating(var2) ? 0 : 10;
                }
            });
            HudElementRegistry.replaceElement(VanillaHudElements.ARMOR_BAR, var1 -> this::render);
        }
    }

    private boolean sync(long var1) {
        if (!(Minecraft.getInstance().getCameraEntity() instanceof Player var4)) {
            this.fullReset();
            return false;
        } else {
            ArmorHudRenderer.Snapshot var7 = snapshot(var4);
            this.advanceSlides(var1);
            if (this.current != null && var4.getId() == this.entityId) {
                ArmorHudRenderer.Snapshot var8 = this.current;

                for (int var9 = 0; var9 < SLOTS.length; var9++) {
                    if (!unchanged(var8, var7, var9)) {
                        this.flashPoints(var8, var9, var1);
                        this.flashPoints(var7, var9, var1);
                    }
                }

                if (var8.level <= 0 && var7.level > 0) {
                    this.startSlides(1.0F, true, var1);
                } else if (var8.level > 0 && var7.level <= 0) {
                    this.startSlides(0.0F, false, var1);
                }

                this.current = var7;
                return true;
            } else {
                this.entityId = var4.getId();
                float var5 = var7.level > 0 ? 1.0F : 0.0F;

                for (int var6 = 0; var6 < 10; var6++) {
                    this.progress[var6] = var5;
                    this.sliding[var6] = false;
                }

                this.clearFlashes();
                this.current = var7;
                return true;
            }
        }
    }

    private static boolean unchanged(ArmorHudRenderer.Snapshot var0, ArmorHudRenderer.Snapshot var1, int var2) {
        ArmorHudRenderer.Material var3 = var0.slotMaterial[var2];
        ArmorHudRenderer.Material var4 = var1.slotMaterial[var2];
        return var3 == null && var4 == null
            ? true
            : var3 == var4 && var0.slotValue[var2] == var1.slotValue[var2] && ItemStack.isSameItem(var0.slotStack[var2], var1.slotStack[var2]);
    }

    private void flashPoints(ArmorHudRenderer.Snapshot var1, int var2, long var3) {
        ArmorHudRenderer.Material var6 = var1.slotMaterial[var2];
        if (var6 != null) {
            int var5;
            for (int var7 = var5 = var1.slotFirst[var2]; var7 < var5 + var1.slotCount[var2]; var7++) {
                this.flashStart[var7] = var3;
                this.flashMaterial[var7] = var6;
            }
        }
    }

    private void startSlides(float var1, boolean var2, long var3) {
        int var5 = 0;

        for (int var6 = 0; var6 < 10; var6++) {
            int var7 = var2 ? var6 : 9 - var6;
            if (Math.abs(this.progress[var7] - var1) <= 1.0E-4F) {
                this.progress[var7] = var1;
                this.sliding[var7] = false;
            } else {
                this.slideFrom[var7] = this.progress[var7];
                this.slideTo[var7] = var1;
                this.slideStart[var7] = var3;
                this.slideDelay[var7] = 40L * var5++;
                this.slideDuration[var7] = Math.max(1L, Math.round(220.0F * Math.abs(var1 - this.progress[var7])));
                this.sliding[var7] = true;
            }
        }
    }

    private void advanceSlides(long var1) {
        for (int var3 = 0; var3 < 10; var3++) {
            if (this.sliding[var3]) {
                long var4 = var1 - this.slideStart[var3] - this.slideDelay[var3];
                if (var4 < 0L) {
                    this.progress[var3] = this.slideFrom[var3];
                } else {
                    float var6 = Math.min(1.0F, (float)var4 / (float)this.slideDuration[var3]);
                    float var7 = this.slideTo[var3] > this.slideFrom[var3] ? Ease.outCubic(var6) : var6 * var6 * var6;
                    this.progress[var3] = this.slideFrom[var3] + (this.slideTo[var3] - this.slideFrom[var3]) * var7;
                    if (var6 >= 1.0F) {
                        this.progress[var3] = this.slideTo[var3];
                        this.sliding[var3] = false;
                    }
                }
            }
        }
    }

    private boolean animating(long var1) {
        for (int var3 = 0; var3 < 10; var3++) {
            if (this.sliding[var3]) {
                return true;
            }
        }

        for (int var4 = 0; var4 < 20; var4++) {
            if (this.flashAlpha(var4, var1) > 0.0F) {
                return true;
            }
        }

        return false;
    }

    private boolean slidesActive() {
        for (int var1 = 0; var1 < 10; var1++) {
            if (this.sliding[var1]) {
                return true;
            }
        }

        return false;
    }

    private float flashAlpha(int var1, long var2) {
        return this.flashStart[var1] < 0L ? 0.0F : Math.max(0.0F, 1.0F - (float)(var2 - this.flashStart[var1]) / 200.0F);
    }

    private void clearFlashes() {
        for (int var1 = 0; var1 < 20; var1++) {
            this.flashStart[var1] = -1L;
            this.flashMaterial[var1] = null;
        }
    }

    private void fullReset() {
        this.current = null;
        this.entityId = Integer.MIN_VALUE;
        this.clearFlashes();

        for (int var1 = 0; var1 < 10; var1++) {
            this.progress[var1] = 0.0F;
            this.sliding[var1] = false;
        }

        this.glideStarted = false;
    }

    private static ArmorHudRenderer.Snapshot snapshot(Player var0) {
        ArmorHudRenderer.Snapshot var2 = new ArmorHudRenderer.Snapshot();

        for (int var1 = 0; var1 < 20; var1++) {
            var2.pointSlot[var1] = -1;
        }

        int var9 = 0;

        for (int var3 = 0; var3 < SLOTS.length; var3++) {
            ItemStack var5 = var0.getItemBySlot(SLOTS[var3]);
            var2.slotStack[var3] = var5.copy();
            var2.slotFirst[var3] = var9;
            ArmorHudRenderer.Piece var4 = !var5.isEmpty() && var9 < 20 ? pieces().get(var5.getItem()) : null;
            if (var4 != null && var4.value() > 0) {
                int var7 = Math.min(var4.value(), 20 - var9);
                var2.slotMaterial[var3] = var4.material();
                var2.slotValue[var3] = var4.value();
                var2.slotCount[var3] = var7;

                for (int var8 = 0; var8 < var7; var8++) {
                    var2.pointMaterial[var9 + var8] = var4.material();
                    var2.pointSlot[var9 + var8] = var3;
                }

                var9 += var7;
            }
        }

        var2.level = var9;
        return var2;
    }

    private static Map<Item, ArmorHudRenderer.Piece> pieces() {
        if (pieces == null) {
            IdentityHashMap var0 = new IdentityHashMap();
            set(
                var0,
                ArmorHudRenderer.Material.LEATHER,
                ArmorMaterials.LEATHER,
                Items.LEATHER_HELMET,
                Items.LEATHER_CHESTPLATE,
                Items.LEATHER_LEGGINGS,
                Items.LEATHER_BOOTS
            );
            set(
                var0,
                ArmorHudRenderer.Material.COPPER,
                ArmorMaterials.COPPER,
                Items.COPPER_HELMET,
                Items.COPPER_CHESTPLATE,
                Items.COPPER_LEGGINGS,
                Items.COPPER_BOOTS
            );
            set(
                var0,
                ArmorHudRenderer.Material.CHAIN,
                ArmorMaterials.CHAINMAIL,
                Items.CHAINMAIL_HELMET,
                Items.CHAINMAIL_CHESTPLATE,
                Items.CHAINMAIL_LEGGINGS,
                Items.CHAINMAIL_BOOTS
            );
            set(var0, ArmorHudRenderer.Material.IRON, ArmorMaterials.IRON, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);
            set(
                var0,
                ArmorHudRenderer.Material.GOLD,
                ArmorMaterials.GOLD,
                Items.GOLDEN_HELMET,
                Items.GOLDEN_CHESTPLATE,
                Items.GOLDEN_LEGGINGS,
                Items.GOLDEN_BOOTS
            );
            set(
                var0,
                ArmorHudRenderer.Material.DIAMOND,
                ArmorMaterials.DIAMOND,
                Items.DIAMOND_HELMET,
                Items.DIAMOND_CHESTPLATE,
                Items.DIAMOND_LEGGINGS,
                Items.DIAMOND_BOOTS
            );
            set(
                var0,
                ArmorHudRenderer.Material.NETHERITE,
                ArmorMaterials.NETHERITE,
                Items.NETHERITE_HELMET,
                Items.NETHERITE_CHESTPLATE,
                Items.NETHERITE_LEGGINGS,
                Items.NETHERITE_BOOTS
            );
            var0.put(Items.TURTLE_HELMET, new ArmorHudRenderer.Piece(ArmorHudRenderer.Material.TURTLE, defense(ArmorMaterials.TURTLE_SCUTE, ArmorType.HELMET)));
            var0.put(Items.ELYTRA, new ArmorHudRenderer.Piece(ArmorHudRenderer.Material.ELYTRA, 2));
            pieces = var0;
        }

        return pieces;
    }

    private static void set(
        Map<Item, ArmorHudRenderer.Piece> var0, ArmorHudRenderer.Material var1, ArmorMaterial var2, Item var3, Item var4, Item var5, Item var6
    ) {
        var0.put(var3, new ArmorHudRenderer.Piece(var1, defense(var2, ArmorType.HELMET)));
        var0.put(var4, new ArmorHudRenderer.Piece(var1, defense(var2, ArmorType.CHESTPLATE)));
        var0.put(var5, new ArmorHudRenderer.Piece(var1, defense(var2, ArmorType.LEGGINGS)));
        var0.put(var6, new ArmorHudRenderer.Piece(var1, defense(var2, ArmorType.BOOTS)));
    }

    private static int defense(ArmorMaterial var0, ArmorType var1) {
        Integer var2 = var0.defense().get(var1);
        return var2 == null ? 0 : var2;
    }

    private void render(GuiGraphicsExtractor var1, DeltaTracker var2) {
        long var3 = MotionClock.now();
        if (this.sync(var3)) {
            if (this.current.level > 0 || this.animating(var3)) {
                Minecraft var5 = Minecraft.getInstance();
                this.refreshMask(var5);
                int var6 = var1.guiWidth();
                int var7 = var1.guiHeight();
                float var8 = this.glide(var7 - barOffset(var7), var3);
                int var9 = (int)Math.floor(var8);
                int var10 = var6 / 2 - 91;
                ArmorHudRenderer.Snapshot var11 = this.current;
                TexturedQuads var12 = new TexturedQuads();
                float var13 = (float)(var3 % 3000L) / 3000.0F * 64.0F;
                Matrix3x2fStack var14 = var1.pose();
                var14.pushMatrix();
                var14.translate(0.0F, var8 - var9);
                boolean var15 = this.slidesActive();
                if (var15) {
                    var1.enableScissor(var10, var9, var10 + 81, var9 + 10);
                }

                try {
                    for (int var17 = 0; var17 < 10; var17++) {
                        float var16 = PixelGrid.snap((1.0F - this.progress[var17]) * 12.0F);
                        var14.pushMatrix();
                        var14.translate(0.0F, var16);
                        this.drawIcon(var1, var11, var17, var10 + 8 * var17, var9, var16, var12, var13);
                        var14.popMatrix();
                    }

                    for (int var23 = 0; var23 < 10; var23++) {
                        float var21 = PixelGrid.snap((1.0F - this.progress[var23]) * 12.0F);
                        var14.pushMatrix();
                        var14.translate(0.0F, var21);
                        this.drawFlash(var1, var11, var23, var10 + 8 * var23, var9, var3);
                        var14.popMatrix();
                    }

                    for (int var24 = 0; var24 < 10; var24++) {
                        float var22 = PixelGrid.snap((1.0F - this.progress[var24]) * 12.0F);
                        var14.pushMatrix();
                        var14.translate(0.0F, var22);
                        drawDivider(var1, var11, var24, var10 + 8 * var24, var9);
                        var14.popMatrix();
                    }
                } finally {
                    if (var15) {
                        var1.disableScissor();
                    }
                }

                if (!var12.isEmpty()) {
                    var12.submit(var1, VCraftRenderTypes.guiAdditiveTextured(), GLINT, RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR));
                }

                var14.popMatrix();
            }
        }
    }

    private static int barOffset(int var0) {
        try {
            return HudStatusBarHeightRegistry.getHeight(VanillaHudElements.ARMOR_BAR);
        } catch (RuntimeException var2) {
            return 49;
        }
    }

    private float glide(float var1, long var2) {
        if (this.glideStarted && var2 - this.glideLastMs <= 250L) {
            float var4 = Math.max(0.0F, Math.min(0.05F, (float)(var2 - this.glideLastMs) / 1000.0F));
            this.glideTop = this.glideTop + (var1 - this.glideTop) * (1.0F - (float)Math.exp(-16.0F * var4));
            if (Math.abs(var1 - this.glideTop) < 0.05F) {
                this.glideTop = var1;
            }
        } else {
            this.glideTop = var1;
        }

        this.glideStarted = true;
        this.glideLastMs = var2;
        return PixelGrid.snap(this.glideTop);
    }

    private static boolean merged(ArmorHudRenderer.Snapshot var0, int var1, int var2) {
        ArmorHudRenderer.Material var3 = var0.pointMaterial[var1];
        ArmorHudRenderer.Material var4 = var0.pointMaterial[var2];
        if (var3 == null || var3 != var4) {
            return false;
        }

        if (var3 != ArmorHudRenderer.Material.LEATHER) {
            return true;
        }

        int var5 = var0.pointSlot[var1];
        int var6 = var0.pointSlot[var2];
        return var5 == var6 || (dye(var0.slotStack[var5]) & 16777215) == (dye(var0.slotStack[var6]) & 16777215);
    }

    private static int dye(ItemStack var0) {
        return ARGB.opaque(DyedItemColor.getOrDefault(var0, -6265536));
    }

    private static int tint(ArmorHudRenderer.Snapshot var0, int var1) {
        return var0.pointMaterial[var1] != ArmorHudRenderer.Material.LEATHER ? -1 : dye(var0.slotStack[var0.pointSlot[var1]]);
    }

    private static boolean foil(ArmorHudRenderer.Snapshot var0, int var1) {
        int var2 = var0.pointSlot[var1];
        return var2 >= 0 && var0.slotStack[var2].hasFoil();
    }

    private void drawIcon(GuiGraphicsExtractor var1, ArmorHudRenderer.Snapshot var2, int var3, int var4, int var5, float var6, TexturedQuads var7, float var8) {
        int var9 = var3 * 2;
        int var10 = var9 + 1;
        ArmorHudRenderer.Material var11 = var2.pointMaterial[var9];
        ArmorHudRenderer.Material var12 = var2.pointMaterial[var10];
        if (var11 != ArmorHudRenderer.Material.ELYTRA) {
            sprite(var1, var4, var5, 18, 9, 5, -1);
        }

        if (var12 != ArmorHudRenderer.Material.ELYTRA) {
            sprite(var1, var4 + 4, var5, 22, 9, 5, -1);
        }

        float var13 = var5 + var6;
        if (var11 != null && var12 != null) {
            boolean var14 = foil(var2, var9);
            boolean var15 = foil(var2, var10);
            if (merged(var2, var9, var10)) {
                sprite(var1, var4, var5, var11.u(), 0, 9, tint(var2, var9));
                if (var14 && var15) {
                    this.glintRuns(var7, var11.u(), 0, 9, var4, var13, var8);
                } else if (var14) {
                    this.glintRuns(var7, var11.u(), 0, 5, var4, var13, var8);
                } else if (var15) {
                    this.glintRuns(var7, var11.u(), 4, 9, var4, var13, var8);
                }
            } else {
                sprite(var1, var4, var5, var11.u(), 0, 5, tint(var2, var9));
                sprite(var1, var4 + 4, var5, var12.u() + 4, 0, 5, tint(var2, var10));
                if (var14) {
                    this.glintRuns(var7, var11.u(), 0, 5, var4, var13, var8);
                }

                if (var15) {
                    this.glintRuns(var7, var12.u(), 4, 9, var4, var13, var8);
                }
            }
        } else if (var11 != null) {
            sprite(var1, var4, var5, var11.u(), 0, 5, tint(var2, var9));
            if (foil(var2, var9)) {
                this.glintRuns(var7, var11.u(), 0, 5, var4, var13, var8);
            }
        }
    }

    private void drawFlash(GuiGraphicsExtractor var1, ArmorHudRenderer.Snapshot var2, int var3, int var4, int var5, long var6) {
        int var9 = var3 * 2;
        int var10 = var9 + 1;
        float var11 = this.flashAlpha(var9, var6);
        float var12 = this.flashAlpha(var10, var6);
        if (!(var11 <= 0.0F) || !(var12 <= 0.0F)) {
            if (var2.pointMaterial[var10] != null && merged(var2, var9, var10)) {
                this.flashShape(var1, var2.pointMaterial[var9], 0, 9, var4, var5, Math.max(var11, var12));
            } else {
                if (var11 > 0.0F) {
                    ArmorHudRenderer.Material var8 = this.flashMaterial[var9] != null ? this.flashMaterial[var9] : var2.pointMaterial[var9];
                    this.flashShape(var1, var8, 0, 5, var4, var5, var11);
                }

                if (var12 > 0.0F) {
                    ArmorHudRenderer.Material var13 = this.flashMaterial[var10] != null ? this.flashMaterial[var10] : var2.pointMaterial[var10];
                    this.flashShape(var1, var13, 4, 9, var4, var5, var12);
                }
            }
        }
    }

    private void flashShape(GuiGraphicsExtractor var1, ArmorHudRenderer.Material var2, int var3, int var4, int var5, int var6, float var7) {
        int var8 = ARGB.white(var7);
        if (var2 != ArmorHudRenderer.Material.ELYTRA) {
            this.fillRuns(var1, 18, 9, var3, var4, var5, var6, var8);
        }

        if (var2 != null) {
            this.fillRuns(var1, var2.u(), 0, var3, var4, var5, var6, var8);
        }
    }

    private static void drawDivider(GuiGraphicsExtractor var0, ArmorHudRenderer.Snapshot var1, int var2, int var3, int var4) {
        int var5 = var2 * 2;
        int var6 = var5 + 1;
        if (var1.pointMaterial[var5] != null) {
            if (var1.pointMaterial[var6] == null) {
                sprite(var0, var3, var4, 0, 9, 9, -1);
            } else if (!merged(var1, var5, var6)) {
                sprite(var0, var3, var4, 9, 9, 9, -1);
            }
        }
    }

    private static void sprite(GuiGraphicsExtractor var0, int var1, int var2, int var3, int var4, int var5, int var6) {
        var0.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, var1, var2, var3, var4, var5, 9, 81, 18, var6);
    }

    private void fillRuns(GuiGraphicsExtractor var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8) {
        if (this.mask != null) {
            for (int var9 = 0; var9 < 9; var9++) {
                int var10 = var4;

                while (var10 < var5) {
                    if (!this.opaque(var2 + var10, var3 + var9)) {
                        var10++;
                    } else {
                        int var11 = var10;

                        while (var10 < var5 && this.opaque(var2 + var10, var3 + var9)) {
                            var10++;
                        }

                        var1.fill(var6 + var11, var7 + var9, var6 + var10, var7 + var9 + 1, var8);
                    }
                }
            }
        }
    }

    private void glintRuns(TexturedQuads var1, int var2, int var3, int var4, float var5, float var6, float var7) {
        if (this.mask != null) {
            float var8 = glintSize(true);
            float var9 = glintSize(false);

            for (int var10 = 0; var10 < 9; var10++) {
                int var11 = var3;

                while (var11 < var4) {
                    if (!this.opaque(var2 + var11, var10)) {
                        var11++;
                    } else {
                        int var12 = var11;

                        while (var11 < var4 && this.opaque(var2 + var11, var10)) {
                            var11++;
                        }

                        float var13 = (var12 * 4.0F + var7) / var8;
                        float var14 = (var11 * 4.0F + var7) / var8;
                        float var15 = (var10 * 4.0F + var7) / var9;
                        float var16 = ((var10 + 1) * 4.0F + var7) / var9;
                        var1.rect(var5 + var12, var6 + var10, var5 + var11, var6 + var10 + 1.0F, var13, var15, var14, var16, -855638017);
                    }
                }
            }
        }
    }

    private static float glintSize(boolean var0) {
        try {
            GpuTexture var1 = Minecraft.getInstance().getTextureManager().getTexture(GLINT).getTexture();
            int var2 = var0 ? var1.getWidth(0) : var1.getHeight(0);
            return var2 > 0 ? var2 : 64.0F;
        } catch (RuntimeException var3) {
            return 64.0F;
        }
    }

    private boolean opaque(int var1, int var2) {
        return var1 >= 0 && var2 >= 0 && var1 < this.maskWidth && var2 < this.maskHeight && this.mask[var2 * this.maskWidth + var1];
    }

    private void refreshMask(Minecraft var1) {
        GpuTexture var2;
        try {
            var2 = var1.getTextureManager().getTexture(TEXTURE).getTexture();
        } catch (RuntimeException var12) {
            var2 = null;
        }

        if (!this.maskLoaded || var2 != this.maskSource) {
            this.maskLoaded = true;
            this.maskSource = var2;
            this.mask = null;

            try (
                InputStream var3 = var1.getResourceManager().open(TEXTURE);
                NativeImage var4 = NativeImage.read(var3);
            ) {
                int var5 = var4.getWidth();
                int var6 = var4.getHeight();
                boolean[] var7 = new boolean[var5 * var6];

                for (int var8 = 0; var8 < var6; var8++) {
                    for (int var9 = 0; var9 < var5; var9++) {
                        var7[var8 * var5 + var9] = ARGB.alpha(var4.getPixel(var9, var8)) > 16;
                    }
                }

                this.maskWidth = var5;
                this.maskHeight = var6;
                this.mask = var7;
            } catch (IOException | RuntimeException var15) {
                LOGGER.warn("Could not read armor icon mask {}", TEXTURE, var15);
            }
        }
    }

    private enum Material {
        CHAIN,
        DIAMOND,
        GOLD,
        IRON,
        LEATHER,
        NETHERITE,
        TURTLE,
        ELYTRA,
        COPPER;

        int u() {
            return this.ordinal() * 9;
        }
    }

    private record Piece(ArmorHudRenderer.Material material, int value) {
    }

    private static final class Snapshot {
        final ArmorHudRenderer.Material[] pointMaterial = new ArmorHudRenderer.Material[20];
        final int[] pointSlot = new int[20];
        final ArmorHudRenderer.Material[] slotMaterial = new ArmorHudRenderer.Material[ArmorHudRenderer.SLOTS.length];
        final int[] slotValue = new int[ArmorHudRenderer.SLOTS.length];
        final ItemStack[] slotStack = new ItemStack[ArmorHudRenderer.SLOTS.length];
        final int[] slotFirst = new int[ArmorHudRenderer.SLOTS.length];
        final int[] slotCount = new int[ArmorHudRenderer.SLOTS.length];
        int level;
    }
}
