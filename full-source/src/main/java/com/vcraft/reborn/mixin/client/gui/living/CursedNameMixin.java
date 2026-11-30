package com.vcraft.reborn.mixin.client.gui.living;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.vcraft.reborn.client.gui.living.CursedGlyphs;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(Enchantment.class)
public abstract class CursedNameMixin {
    @ModifyReturnValue(method = "getFullname", at = @At("RETURN"))
    private static Component vcraft$livingCursedName(Component var0, Holder<Enchantment> var1, int var2) {
        return CursedGlyphs.decorate(var1, var2, var0);
    }
}
