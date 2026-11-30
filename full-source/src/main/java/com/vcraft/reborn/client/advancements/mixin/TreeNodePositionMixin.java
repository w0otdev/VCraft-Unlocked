package com.vcraft.reborn.client.advancements.mixin;

import com.vcraft.reborn.client.advancements.AdvancementTreePositioning;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.TreeNodePosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TreeNodePosition.class)
public class TreeNodePositionMixin {
    @Inject(method = "run", at = @At("HEAD"), cancellable = true)
    private static void replaceTreePositioning(AdvancementNode var0, CallbackInfo var1) {
        AdvancementTreePositioning.run(var0);
        var1.cancel();
    }
}
