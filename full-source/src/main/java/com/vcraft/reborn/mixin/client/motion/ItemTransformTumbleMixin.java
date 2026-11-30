package com.vcraft.reborn.mixin.client.motion;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.vcraft.reborn.client.motion.projectile.ProjectileTumble;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ItemTransform.class)
public abstract class ItemTransformTumbleMixin {
    @Inject(method = "apply", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack$Pose;translate(FFF)Lorg/joml/Matrix4f;", ordinal = 0))
    private void vcraft$tumbleUntransformed(boolean var1, Pose var2, CallbackInfo var3) {
        ProjectileTumble.getInstance().apply(var2);
    }

    @Inject(method = "apply", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack$Pose;translate(FFF)Lorg/joml/Matrix4f;", ordinal = 2))
    private void vcraft$tumbleTransformed(boolean var1, Pose var2, CallbackInfo var3) {
        ProjectileTumble.getInstance().apply(var2);
    }
}
