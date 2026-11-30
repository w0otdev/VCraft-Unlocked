package com.vcraft.reborn.mixin.client.hud;

import com.vcraft.reborn.client.hud.mask.HudBarEasingNamespace;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.JumpableVehicleBar;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.PlayerRideableJumping;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(JumpableVehicleBar.class)
public abstract class JumpableVehicleBarRendererMixin {
    @Unique
    private static final int VCRAFT$JUMP_BAR_WIDTH = 182;
    @Unique
    private static final int VCRAFT$JUMP_BAR_HEIGHT = 5;
    @Unique
    private static final long VCRAFT$JUMP_BAR_EASING_MS = 140L;
    @Shadow
    @Final
    private static Identifier JUMP_BAR_BACKGROUND_SPRITE;
    @Shadow
    @Final
    private static Identifier JUMP_BAR_COOLDOWN_SPRITE;
    @Shadow
    @Final
    private static Identifier JUMP_BAR_PROGRESS_SPRITE;
    @Shadow
    @Final
    private Minecraft minecraft;
    @Shadow
    @Final
    private PlayerRideableJumping playerJumpableVehicle;

    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
    private void vcraft$renderAnimatedJumpBar(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
        var3.cancel();
        int var4 = (this.minecraft.getWindow().getGuiScaledWidth() - 182) / 2;
        int var5 = this.minecraft.getWindow().getGuiScaledHeight() - 24 - 5;
        var1.blitSprite(RenderPipelines.GUI_TEXTURED, JUMP_BAR_BACKGROUND_SPRITE, var4, var5, 182, 5);
        LocalPlayer var6 = this.minecraft.player;
        if (var6 != null) {
            float var7 = this.playerJumpableVehicle.getJumpCooldown() > 0 ? 0.0F : var6.getJumpRidingScale();
            int var8 = vcraft$resolveWidth(var7, 182);
            if (this.playerJumpableVehicle.getJumpCooldown() > 0) {
                var1.blitSprite(RenderPipelines.GUI_TEXTURED, JUMP_BAR_COOLDOWN_SPRITE, var4, var5, 182, 5);
            }

            if (var8 > 0) {
                var1.blitSprite(RenderPipelines.GUI_TEXTURED, JUMP_BAR_PROGRESS_SPRITE, 182, 5, 0, 0, var4, var5, var8, 5);
            }
        }
    }

    @Unique
    private static int vcraft$resolveWidth(float var0, int var1) {
        float var2 = HudBarEasingNamespace.ease("jump_bar_progress", var0, 140L);
        return Mth.clamp(Math.round(var2 * var1), 0, var1);
    }
}
