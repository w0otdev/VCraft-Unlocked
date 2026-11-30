package com.vcraft.reborn.mixin.client.gui.scroll;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.vcraft.reborn.client.gui.scroll.HotbarGlide;
import com.vcraft.reborn.client.gui.scroll.PixelGrid;
import com.vcraft.reborn.client.hud.overlay.HotbarTextOverlayRenderer;
import com.vcraft.reborn.client.motion.slot.HotbarSlotMotion;
import com.vcraft.reborn.client.motion.slot.OffhandSlide;
import com.vcraft.reborn.client.particles.item.EnchantedOutline;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(Hud.class)
public abstract class HotbarGlideMixin {
    @Unique
    private static final String BLIT_SPRITE = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V";
    @Unique
    private static final String EXTRACT_SLOT = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V";
    @Shadow
    @Final
    private static Identifier HOTBAR_OFFHAND_LEFT_SPRITE;
    @Shadow
    @Final
    private static Identifier HOTBAR_OFFHAND_RIGHT_SPRITE;

    @Shadow
    private Player getCameraPlayer() {
        throw new AssertionError();
    }

    @Inject(method = "extractItemHotbar", at = @At("HEAD"))
    private void vcraft$beginHotbar(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
        Player var4 = this.getCameraPlayer();
        if (var4 != null) {
            HotbarSlotMotion.getInstance().beginFrame(var4);
            OffhandSlide.getInstance().beginFrame(var4);
            HotbarGlide.frame(var4.getInventory().getSelectedSlot());
        }
    }

    @WrapOperation(
        method = "extractItemHotbar",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
            ordinal = 0
        )
    )
    private void vcraft$carouselBar(
        GuiGraphicsExtractor var1, RenderPipeline var2, Identifier var3, int var4, int var5, int var6, int var7, Operation<Void> var8
    ) {
        if (!HotbarGlide.centred()) {
            var8.call(var1, var2, var3, var4, var5, var6, var7);
        } else {
            float var9 = PixelGrid.snap(HotbarGlide.barShift());
            var1.enableScissor(var4, var5 - 2, var4 + var6, var5 + var7 + 2);
            Matrix3x2fStack var10 = var1.pose();

            try {
                for (int var11 = -1; var11 <= 1; var11++) {
                    float var12 = var9 + var11 * 183;
                    if (!(var12 + var6 <= 0.0F) && !(var12 >= var6)) {
                        var10.pushMatrix();
                        var10.translate(var12, 0.0F);
                        var8.call(var1, var2, var3, var4, var5, var6, var7);
                        var10.popMatrix();
                    }
                }
            } finally {
                var1.disableScissor();
            }
        }
    }

    @WrapOperation(
        method = "extractItemHotbar",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
            ordinal = 1
        )
    )
    private void vcraft$glideSelector(
        GuiGraphicsExtractor var1, RenderPipeline var2, Identifier var3, int var4, int var5, int var6, int var7, Operation<Void> var8
    ) {
        if (!HotbarGlide.active()) {
            var8.call(var1, var2, var3, var4, var5, var6, var7);
        } else {
            int var9 = var1.guiWidth() / 2 - 91;
            int var10 = Math.max(var7, 24);
            if (HotbarGlide.centred()) {
                var8.call(var1, var2, var3, var9 - 1 + 80, var5, var6, var10);
            } else {
                float var11 = var9 - 1 + PixelGrid.snap(HotbarGlide.frameOffset());
                if (!HotbarGlide.crossing()) {
                    vcraft$frameAt(var1, var2, var3, var11, var5, var6, var10, var8);
                } else {
                    var1.enableScissor(var9 - 1, var5 - 1, var9 + 182 + 1, var5 + var10 + 1);

                    try {
                        vcraft$frameAt(var1, var2, var3, var11, var5, var6, var10, var8);
                        vcraft$frameAt(var1, var2, var3, var11 - 184.0F, var5, var6, var10, var8);
                    } finally {
                        var1.disableScissor();
                    }
                }
            }
        }
    }

    @Unique
    private static void vcraft$frameAt(
        GuiGraphicsExtractor var0, RenderPipeline var1, Identifier var2, float var3, int var4, int var5, int var6, Operation<Void> var7
    ) {
        Matrix3x2fStack var8 = var0.pose();
        var8.pushMatrix();
        var8.translate(var3, 0.0F);
        var7.call(var0, var1, var2, 0, var4, var5, var6);
        var8.popMatrix();
    }

    @Inject(
        method = "extractItemHotbar",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
            ordinal = 1,
            shift = Shift.AFTER
        )
    )
    private void vcraft$hidingOffhandSlot(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
        Player var4 = this.getCameraPlayer();
        OffhandSlide var5 = OffhandSlide.getInstance();
        if (var4 != null && var4.getOffhandItem().isEmpty() && var5.shouldRender()) {
            int var6 = var1.guiWidth() / 2;
            boolean var7 = var4.getMainArm().getOpposite() == HumanoidArm.LEFT;
            Matrix3x2fStack var8 = var1.pose();
            var8.pushMatrix();
            var8.translate(0.0F, var5.getYOffset());
            if (var7) {
                var1.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR_OFFHAND_LEFT_SPRITE, var6 - 91 - 29, var1.guiHeight() - 23, 29, 24);
            } else {
                var1.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR_OFFHAND_RIGHT_SPRITE, var6 + 91, var1.guiHeight() - 23, 29, 24);
            }

            HotbarSlotMotion.getInstance().renderOffhandGhost(var1, var4);
            var8.popMatrix();
        }
    }

    @WrapOperation(
        method = "extractItemHotbar",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
            ordinal = 2
        )
    )
    private void vcraft$slideOffhandLeft(
        GuiGraphicsExtractor var1, RenderPipeline var2, Identifier var3, int var4, int var5, int var6, int var7, Operation<Void> var8
    ) {
        vcraft$slidOffhand(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    @WrapOperation(
        method = "extractItemHotbar",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
            ordinal = 3
        )
    )
    private void vcraft$slideOffhandRight(
        GuiGraphicsExtractor var1, RenderPipeline var2, Identifier var3, int var4, int var5, int var6, int var7, Operation<Void> var8
    ) {
        vcraft$slidOffhand(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    @Unique
    private static void vcraft$slidOffhand(
        GuiGraphicsExtractor var0, RenderPipeline var1, Identifier var2, int var3, int var4, int var5, int var6, Operation<Void> var7
    ) {
        float var8 = OffhandSlide.getInstance().getYOffset();
        if (var8 == 0.0F) {
            var7.call(var0, var1, var2, var3, var4, var5, var6);
        } else {
            Matrix3x2fStack var9 = var0.pose();
            var9.pushMatrix();
            var9.translate(0.0F, var8);
            var7.call(var0, var1, var2, var3, var4, var5, var6);
            var9.popMatrix();
        }
    }

    @WrapOperation(
        method = "extractItemHotbar",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V",
            ordinal = 0
        )
    )
    private void vcraft$hotbarItem(
        Hud var1, GuiGraphicsExtractor var2, int var3, int var4, DeltaTracker var5, Player var6, ItemStack var7, int var8, Operation<Void> var9
    ) {
        int var10 = var8 - 1;
        HotbarTextOverlayRenderer.getInstance().captureSlotPosition(var10, var3, var4);
        Runnable var11 = () -> var9.call(var1, var2, var3, var4, var5, var6, var7, var8);
        if (!HotbarGlide.centred()) {
            vcraft$decoratedSlot(var2, var5, var6, var7, var3, var4, var10, var8, var11);
        } else {
            float var12 = PixelGrid.snap(HotbarGlide.barShift());
            int var13 = var2.guiWidth() / 2 - 91;
            var2.enableScissor(var13, var2.guiHeight() - 26, var13 + 182, var2.guiHeight());
            Matrix3x2fStack var14 = var2.pose();

            try {
                for (int var15 = -1; var15 <= 1; var15++) {
                    float var16 = var12 + var15 * 183;
                    if (!(var3 + var16 + 16.0F <= var13) && !(var3 + var16 >= var13 + 182)) {
                        var14.pushMatrix();
                        var14.translate(var16, 0.0F);
                        vcraft$decoratedSlot(var2, var5, var6, var7, var3, var4, var10, var8, var11);
                        var14.popMatrix();
                    }
                }
            } finally {
                var2.disableScissor();
            }
        }
    }

    @Unique
    private static void vcraft$decoratedSlot(
        GuiGraphicsExtractor var0, DeltaTracker var1, Player var2, ItemStack var3, int var4, int var5, int var6, int var7, Runnable var8
    ) {
        EnchantedOutline.renderItemOutline(var0, var3, var4, var5);
        HotbarSlotMotion.getInstance().renderHotbarSlot(var0, var1, var2, var3, var4, var5, var6, var7, var8);
    }

    @WrapOperation(
        method = "extractItemHotbar",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V",
            ordinal = 1
        )
    )
    private void vcraft$offhandItemLeft(
        Hud var1, GuiGraphicsExtractor var2, int var3, int var4, DeltaTracker var5, Player var6, ItemStack var7, int var8, Operation<Void> var9
    ) {
        vcraft$offhandItem(var1, var2, var3, var4, var5, var6, var7, var8, var9);
    }

    @WrapOperation(
        method = "extractItemHotbar",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V",
            ordinal = 2
        )
    )
    private void vcraft$offhandItemRight(
        Hud var1, GuiGraphicsExtractor var2, int var3, int var4, DeltaTracker var5, Player var6, ItemStack var7, int var8, Operation<Void> var9
    ) {
        vcraft$offhandItem(var1, var2, var3, var4, var5, var6, var7, var8, var9);
    }

    @Unique
    private static void vcraft$offhandItem(
        Hud var0, GuiGraphicsExtractor var1, int var2, int var3, DeltaTracker var4, Player var5, ItemStack var6, int var7, Operation<Void> var8
    ) {
        float var9 = OffhandSlide.getInstance().getYOffset();
        HotbarTextOverlayRenderer.getInstance().captureOffhandPosition(var2, var3 + var9);
        Matrix3x2fStack var10 = var1.pose();
        var10.pushMatrix();
        var10.translate(0.0F, var9);

        try {
            EnchantedOutline.renderItemOutline(var1, var6, var2, var3);
            HotbarSlotMotion.getInstance()
                .renderOffhandSlot(var1, var4, var5, var6, var2, var3, var7, () -> var8.call(var0, var1, var2, var3, var4, var5, var6, var7));
        } finally {
            var10.popMatrix();
        }
    }

    @Inject(
        method = "extractHotbarAndDecorations",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
            shift = Shift.AFTER
        )
    )
    private void vcraft$hotbarKeyLabels(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
        HotbarTextOverlayRenderer var4 = HotbarTextOverlayRenderer.getInstance();
        if (!HotbarGlide.centred()) {
            var4.extractRenderState(var1);
        } else {
            float var5 = PixelGrid.snap(HotbarGlide.barShift());
            int var6 = var1.guiWidth() / 2 - 91;
            var1.enableScissor(var6, var1.guiHeight() - 32, var6 + 182, var1.guiHeight());
            Matrix3x2fStack var7 = var1.pose();

            try {
                for (int var8 = -1; var8 <= 1; var8++) {
                    float var9 = var5 + var8 * 183;
                    if (!(var9 + 182.0F <= 0.0F) && !(var9 >= 182.0F)) {
                        var7.pushMatrix();
                        var7.translate(var9, 0.0F);
                        var4.renderHotbar(var1);
                        var7.popMatrix();
                    }
                }
            } finally {
                var1.disableScissor();
            }

            var4.renderOffhand(var1);
        }
    }
}
