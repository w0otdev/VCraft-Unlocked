package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.util.NumberedLanguage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.locale.Language;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Environment(EnvType.CLIENT)
@Mixin(Language.class)
public abstract class LanguageInstallMixin {
    @ModifyVariable(method = "inject", at = @At("HEAD"), argsOnly = true)
    private static Language vcraft$wrap(Language var0) {
        return NumberedLanguage.around(var0);
    }
}
