package com.vcraft.reborn.client.advancements.mixin;

import com.vcraft.reborn.client.advancements.AdvancementTreePositioning;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementTree;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AdvancementTree.class)
public class AdvancementTreeMixin {
    @Inject(method = "tryInsert", at = @At("RETURN"))
    private void recalculateTreePositions(AdvancementHolder var1, CallbackInfoReturnable<Boolean> var2) {
        if ((Boolean)var2.getReturnValue() && var1.value().parent().isEmpty()) {
            for (AdvancementNode var4 : ((AdvancementTree)this).roots()) {
                if (var4.holder().equals(var1) && var4.advancement().display().isPresent()) {
                    AdvancementTreePositioning.run(var4);
                    break;
                }
            }
        }
    }
}
