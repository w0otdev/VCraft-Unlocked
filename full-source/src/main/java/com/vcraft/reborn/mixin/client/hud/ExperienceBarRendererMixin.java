package com.vcraft.reborn.mixin.client.hud;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.vcraft.reborn.client.hud.mask.HudBarEasingNamespace;
import com.vcraft.reborn.client.performance.Config;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.ExperienceBar;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ExperienceBar.class)
public abstract class ExperienceBarRendererMixin {
    @Unique
    private static final long VCRAFT$EXPERIENCE_BAR_EASING_MS = 180L;
    @Unique
    private static final int VCRAFT$EXPERIENCE_BAR_WIDTH = 182;
    @Unique
    private static final int VCRAFT$EXPERIENCE_BAR_HEIGHT = 5;
    @Unique
    private static final int VCRAFT$TOTEM_ICON_SIZE = 16;
    @Unique
    private static final int VCRAFT$TOTEM_OFFSET_Y = -24;
    @Unique
    private static final int VCRAFT$TOTEM_TEXT_OFFSET_Y = -16;
    @Unique
    private static final int VCRAFT$TOTEM_TEXT_COLOR = -6567;

    @WrapOperation(
        method = "extractBackground",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"
        )
    )
    private void vcraft$animateExperienceBarProgress(
        GuiGraphicsExtractor var1,
        RenderPipeline var2,
        Identifier var3,
        int var4,
        int var5,
        int var6,
        int var7,
        int var8,
        int var9,
        int var10,
        int var11,
        Operation<Void> var12
    ) {
        LocalPlayer var13 = Minecraft.getInstance().player;
        if (var13 == null) {
            var12.call(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11);
        } else {
            int var14 = vcraft$resolveWidth(var13.experienceProgress, var4);
            if (var14 > 0) {
                var12.call(var1, var2, var3, var4, var5, var6, var7, var8, var9, var14, var11);
            }
        }
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void vcraft$renderTotemCounterAtZeroLevel(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
        Minecraft var4 = Minecraft.getInstance();
        LocalPlayer var5 = var4.player;
        if (var5 != null && Config.totemCounterShown()) {
            int var6 = vcraft$countTotems(var5);
            if (var6 > 0) {
                int var7 = (var4.getWindow().getGuiScaledWidth() - 182) / 2;
                int var8 = var4.getWindow().getGuiScaledHeight() - 24 - 5;
                int var9 = var7 + 83;
                int var10 = var8 + -5;
                int var11 = var10 + -24;
                var1.item(new ItemStack(Items.TOTEM_OF_UNDYING), var9, var11);
                String var12 = Integer.toString(var6);
                int var13 = var9 + (16 - var4.font.width(var12)) / 2;
                Objects.requireNonNull(var4.font);
                int var14 = var10 + 3 + -16;
                var1.text(var4.font, var12, var13, var14, -6567, true);
            }
        }
    }

    @Unique
    private static int vcraft$resolveWidth(float var0, int var1) {
        float var2 = HudBarEasingNamespace.ease("experience_bar_progress", var0, 180L);
        return Mth.clamp(Math.round(var2 * var1), 0, var1);
    }

    @Unique
    private static int vcraft$countTotems(LocalPlayer var0) {
        int var1 = 0;

        for (int var2 = 0; var2 < var0.getInventory().getContainerSize(); var2++) {
            ItemStack var3 = var0.getInventory().getItem(var2);
            if (var3.is(Items.TOTEM_OF_UNDYING)) {
                var1 += var3.getCount();
            }
        }

        return var1;
    }
}
