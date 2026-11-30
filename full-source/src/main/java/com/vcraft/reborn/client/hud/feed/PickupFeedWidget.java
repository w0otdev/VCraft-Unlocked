package com.vcraft.reborn.client.hud.feed;

import com.vcraft.reborn.client.hud.manager.HudConfig;
import com.vcraft.reborn.client.hud.manager.HudWidget;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class PickupFeedWidget extends HudWidget {
    public static final String ID = "item_pickup_display";
    private static final int BOX_WIDTH = 128;
    private static final int BOX_HEIGHT = 54;
    private static final int ROW_H = 18;
    private static final int ICON = 16;
    private static final int GAP = 4;
    private static final int PAD_LEFT = 3;
    private static final int PAD_RIGHT = 5;
    private static final int SLIDE_MARGIN = 8;
    private static final Identifier ORB_TEXTURE = Identifier.withDefaultNamespace("textures/entity/experience/experience_orb.png");
    private List<FeedRow> previewRows;

    public PickupFeedWidget() {
        super("item_pickup_display", "Item Pickup Display");
    }

    public static boolean isActive() {
        HudConfig var0 = HudConfig.get();
        return var0.hudEnabled && var0.getWidget("item_pickup_display").enabled;
    }

    static boolean inventoryCountWanted() {
        return HudConfig.get().getWidget("item_pickup_display").pickupInventoryCount;
    }

    public static void onConfigChanged() {
        for (FeedRow var1 : PickupFeed.get().rows()) {
            var1.cachedFlags = -1;
        }
    }

    @Override
    public int getWidth() {
        return 128;
    }

    @Override
    public int getHeight() {
        return 54;
    }

    @Override
    public int editorBoundsX() {
        return -3;
    }

    @Override
    public int editorBoundsWidth() {
        return 136;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        List var3 = PickupFeed.get().rows();
        if (var3.isEmpty()) {
            this.updateCapacity(var1);
        } else {
            this.draw(var1, var3, var2.getGameTimeDeltaPartialTick(false), true);
        }
    }

    @Override
    public void extractEditorRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        List var3 = PickupFeed.get().rows();
        if (var3.isEmpty()) {
            this.draw(var1, this.previewRows(), 0.0F, false);
        } else {
            this.draw(var1, var3, 0.0F, true);
        }
    }

    @Override
    protected void renderPreviewContent(GuiGraphicsExtractor var1) {
        this.draw(var1, this.previewRows(), 0.0F, false);
    }

    private void updateCapacity(GuiGraphicsExtractor var1) {
        float var2 = Math.max(0.1F, this.effectiveScale());
        int var3 = Mth.floor(var1.guiHeight() / var2 * FeedSettings.maxHeightFraction / 18.0F) - 1;
        PickupFeed.get().setCapacity(Math.max(1, var3));
    }

    private void draw(GuiGraphicsExtractor var1, List<FeedRow> var2, float var3, boolean var4) {
        HudConfig.WidgetConfig var5 = this.config();
        boolean var6 = var5.pickupDrawSprite;
        boolean var7 = var5.pickupDisplayItemName;
        boolean var8 = var5.pickupInventoryCount;
        boolean var9 = var5.pickupDisplaySingleCount;
        FeedAmount var10 = FeedAmount.parse(var5.pickupDisplayAmount);
        boolean var11 = var5.pickupStackDirection == HudConfig.PickupStackDirection.UP;
        HudConfig.PickupSlideDirection var12 = var5.pickupSlideDirection == null ? HudConfig.PickupSlideDirection.RIGHT : var5.pickupSlideDirection;
        boolean var13 = var5.posX >= 0.5F;
        int var14 = var5.showBackground ? var5.backgroundColor : 0;
        int var15 = var1.guiWidth();
        int var16 = var1.guiHeight();
        float var17 = Math.max(0.1F, this.effectiveScale());
        float var18 = this.screenX(var15);
        float var19 = this.screenY(var16);
        float var20 = this.renderPhysicalScale();
        if (var4) {
            this.updateCapacity(var1);
        }

        int var21 = (var7 ? 1 : 0) | (var10.showsText() ? 2 : 0) | (var8 ? 4 : 0) | (var13 ? 8 : 0) | (var9 ? 16 : 0);
        Font var22 = mc().font;
        boolean var23 = FeedSettings.displayTicks > 0;

        for (int var24 = 0; var24 < var2.size(); var24++) {
            FeedRow var27 = (FeedRow)var2.get(var24);
            float var28 = rowY(var27, var11 ? 36 - 18 * var24 : 18 * var24, var3, var4);
            String var29 = rowText(var22, var27, var21, var7, var10.showsText(), var8, var9, var13);
            int var30 = var27.cachedTextWidth;
            boolean var26 = !var29.isEmpty();
            if (var6 || var26) {
                int var32 = (var6 ? 16 : 0) + (var26 ? (var6 ? 4 : 0) + var30 : 0);
                int var33 = var13 ? 128 - var32 : 0;
                boolean var34 = var6 && var10.showsSprite() && (var9 || var27.amount != 1L);
                int var35 = var34 ? 17 : 16;
                float var36 = 0.0F;
                float var37 = 0.0F;
                if (var4) {
                    float var38 = FeedMotion.slide(var27.age + var3, var27.remaining - var3, FeedSettings.slideTicks, var23);
                    float var25 = var38;
                    if (var38 > 0.0F) {
                        switch (var12) {
                            case RIGHT:
                                var36 = var25 * ((var15 - var18) / var17 - (var33 - 3) + 8.0F);
                                break;
                            case LEFT:
                                var36 = -var25 * (var18 / var17 + var33 + var32 + 5.0F + 8.0F);
                                break;
                            case DOWN:
                                var37 = var25 * ((var16 - var19) / var17 - var28 + 8.0F);
                                break;
                            case UP:
                                var37 = -var25 * (var19 / var17 + var28 + var35 + 8.0F);
                        }
                    }
                }

                float var43 = snap(var36, var20);
                float var44 = snap(var28 + var37, var20);
                Matrix3x2fStack var39 = var1.pose();
                var39.pushMatrix();
                var39.translate(var43, var44);

                try {
                    this.drawRow(var1, var22, var27, var29, var33, var32, var30, var35, var14, var6, var34, var13, var9, var3, var4);
                } finally {
                    var39.popMatrix();
                }
            }
        }
    }

    private void drawRow(
        GuiGraphicsExtractor var1,
        Font var2,
        FeedRow var3,
        String var4,
        int var5,
        int var6,
        int var7,
        int var8,
        int var9,
        boolean var10,
        boolean var11,
        boolean var12,
        boolean var13,
        float var14,
        boolean var15
    ) {
        int var16 = var5 - 3;
        int var17 = var5 + var6 + 5;
        if (ARGB.alpha(var9) > 0) {
            var1.fill(var16 + 1, 0, var17 - 1, var8, var9);
            var1.fill(var16, 1, var16 + 1, var8 - 1, var9);
            var1.fill(var17 - 1, 1, var17, var8 - 1, var9);
            if (FeedSettings.accentStripe) {
                int var18 = ARGB.color(176, var3.nameColor);
                int var19 = var12 ? var17 - 2 : var16 + 1;
                var1.fill(var19, 2, var19 + 1, var8 - 2, var18);
            }
        }

        int var23 = var12 ? var5 + var6 - 16 : var5;
        int var24 = var12 ? var5 : var5 + (var10 ? 20 : 0);
        if (var10) {
            if (var3.experience) {
                drawOrb(var1, var3, var23, var14);
            } else {
                float var20 = var15 && var3.bumpAge >= 0 ? FeedMotion.bumpScale(var3.bumpAge + var14) : 1.0F;
                if (var20 != 1.0F) {
                    Matrix3x2fStack var22 = var1.pose();
                    var22.pushMatrix();
                    var22.translate(var23 + 8.0F, 8.0F);
                    var22.scale(var20, var20);
                    var22.translate(-8.0F, -8.0F);
                    var1.item(var3.icon, 0, 0);
                    var22.popMatrix();
                } else {
                    var1.item(var3.icon, var23, 0);
                }
            }

            if (var11) {
                drawSpriteAmount(var1, var2, var3.amount, var23);
            }
        }

        if (!var4.isEmpty()) {
            var1.text(var2, var4, var24, 4, 0xFF000000 | var3.nameColor, true);
        }
    }

    private static void drawOrb(GuiGraphicsExtractor var0, FeedRow var1, int var2, float var3) {
        int var4 = FeedMotion.orbFrame(var1.amount);
        int var5 = var4 % 4 * 16;
        int var6 = var4 / 4 * 16;
        float var7 = (var1.lifeTicks + var3) / 2.0F;
        float var8 = (Mth.sin(var7) + 1.0F) * 0.5F;
        float var9 = (Mth.sin(var7 + (float) (Math.PI * 4.0 / 3.0)) + 1.0F) * 0.1F;
        int var10 = ARGB.colorFromFloat(1.0F, var8, 1.0F, var9);
        var0.blit(RenderPipelines.GUI_TEXTURED, ORB_TEXTURE, var2, 0, var5, var6, 16, 16, 64, 64, var10);
    }

    private static void drawSpriteAmount(GuiGraphicsExtractor var0, Font var1, long var2, int var4) {
        String var5 = FeedMotion.shortAmount(var2);
        int var6 = var1.width(var5);
        float var7 = var6 > 16 ? 16.0F / var6 : 1.0F;
        Matrix3x2fStack var8 = var0.pose();
        var8.pushMatrix();
        var8.translate(var4 + 16 + 1 - var6 * var7, 9.0F + 8.0F * (1.0F - var7));
        var8.scale(var7, var7);
        var0.text(var1, var5, 0, 0, -1, true);
        var8.popMatrix();
    }

    private static float rowY(FeedRow var0, float var1, float var2, boolean var3) {
        if (!var3 || !var0.placed) {
            var0.yFrom = var1;
            var0.yTo = var1;
            var0.yAge = 10;
            var0.placed = var3;
            return var1;
        } else if (var0.yTo != var1) {
            float var4;
            var0.yFrom = var4 = currentY(var0, var2);
            var0.yTo = var1;
            var0.yAge = 0;
            var0.yPartialOffset = var2;
            return var4;
        } else {
            return currentY(var0, var2);
        }
    }

    private static float currentY(FeedRow var0, float var1) {
        float var2 = (var0.yAge + var1 - var0.yPartialOffset) / 10.0F;
        return var2 >= 1.0F ? var0.yTo : Mth.lerp(FeedMotion.easeOutCubic(Math.max(0.0F, var2)), var0.yFrom, var0.yTo);
    }

    private static String rowText(Font var0, FeedRow var1, int var2, boolean var3, boolean var4, boolean var5, boolean var6, boolean var7) {
        if (var1.cachedFlags != var2 || var1.cachedAmount != var1.amount || var5 && var1.cachedInventory != var1.inventoryCount) {
            ArrayList var9 = new ArrayList(3);
            if (var5 && !var1.experience) {
                var9.add("(" + var1.inventoryCount + ")");
            }

            if (var3) {
                var9.add(var1.name.getString());
            }

            if (var4 && (var6 || var1.amount != 1L)) {
                var9.add(var7 ? var1.amount + "x" : "x" + var1.amount);
            }

            if (var7) {
                Collections.reverse(var9);
            }

            String var8;
            var1.cachedText = var8 = String.join(" ", var9.stream().map(Object::toString).toList());
            var1.cachedTextWidth = var8.isEmpty() ? 0 : var0.width(var8);
            var1.cachedFlags = var2;
            var1.cachedAmount = var1.amount;
            var1.cachedInventory = var1.inventoryCount;
            return var8;
        } else {
            return var1.cachedText;
        }
    }

    private List<FeedRow> previewRows() {
        if (this.previewRows == null) {
            this.previewRows = List.of(
                previewRow(new ItemStack(Items.DIAMOND), 3), previewRow(new ItemStack(Items.OAK_LOG), 12), previewRow(new ItemStack(Items.IRON_INGOT), 1)
            );
        }

        return this.previewRows;
    }

    private static FeedRow previewRow(ItemStack var0, int var1) {
        Component var2 = var0.getHoverName();
        return new FeedRow(null, false, var0, var2, 16777215, var1, Integer.MAX_VALUE);
    }

    private static float snap(float var0, float var1) {
        return Math.round(var0 * var1) / var1;
    }
}
