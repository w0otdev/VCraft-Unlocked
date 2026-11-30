package com.vcraft.reborn.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.vcraft.reborn.client.gui.scroll.PixelGrid;
import com.vcraft.reborn.client.hud.mask.HudBarEasingNamespace;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(value = Hud.class, priority = 1100)
public abstract class HungerHudMixin {
    @Unique
    private static final long EASE_MS = 180L;
    @Unique
    private static final int ICON = 9;
    @Shadow
    @Final
    private static Identifier FOOD_EMPTY_HUNGER_SPRITE;
    @Shadow
    @Final
    private static Identifier FOOD_FULL_HUNGER_SPRITE;
    @Shadow
    @Final
    private static Identifier FOOD_EMPTY_SPRITE;
    @Shadow
    @Final
    private static Identifier FOOD_FULL_SPRITE;
    @Shadow
    @Final
    private RandomSource random;
    @Shadow
    private int tickCount;

    @Inject(method = "extractFood", at = @At("HEAD"))
    private void vcraft$animatedFood(GuiGraphicsExtractor var1, Player var2, int var3, int var4, CallbackInfo var5) {
        FoodData var6 = var2.getFoodData();
        int var7 = var6.getFoodLevel();
        boolean var8 = var2.hasEffect(MobEffects.HUNGER);
        Identifier var9 = var8 ? FOOD_EMPTY_HUNGER_SPRITE : FOOD_EMPTY_SPRITE;
        Identifier var10 = var8 ? FOOD_FULL_HUNGER_SPRITE : FOOD_FULL_SPRITE;
        float var11 = HudBarEasingNamespace.ease("hunger_bar_progress", var7 / 20.0F, 180L) * 20.0F;

        for (int var12 = 0; var12 < 10; var12++) {
            int var13 = var4 - var12 * 8 - 9;
            int var14 = var3;
            if (var6.getSaturationLevel() <= 0.0F && this.tickCount % (var7 * 3 + 1) == 0) {
                var14 += this.random.nextInt(3) - 1;
            }

            var1.blitSprite(RenderPipelines.GUI_TEXTURED, var9, var13, var14, 9, 9);
            float var15 = Mth.clamp((var11 - var12 * 2) / 2.0F, 0.0F, 1.0F);
            int var16 = Mth.ceil(PixelGrid.snap(var15 * 9.0F));
            if (var16 > 0) {
                var1.enableScissor(var13 + 9 - var16, var14, var13 + 9, var14 + 9);
                var1.blitSprite(RenderPipelines.GUI_TEXTURED, var10, var13, var14, 9, 9);
                var1.disableScissor();
            }
        }
    }

    @WrapOperation(
        method = "extractFood",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
        ),
        require = 3
    )
    private void vcraft$skipVanillaFood(
        GuiGraphicsExtractor var1, RenderPipeline var2, Identifier var3, int var4, int var5, int var6, int var7, Operation<Void> var8
    ) {
    }
}
