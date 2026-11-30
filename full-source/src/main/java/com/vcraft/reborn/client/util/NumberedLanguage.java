package com.vcraft.reborn.client.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

@Environment(EnvType.CLIENT)
public final class NumberedLanguage extends Language {
    private final Language inner;

    private NumberedLanguage(Language var1) {
        this.inner = var1;
    }

    public static Language around(Language var0) {
        return var0 != null && !(var0 instanceof NumberedLanguage) ? new NumberedLanguage(var0) : var0;
    }

    @Override
    public String getOrDefault(String var1, String var2) {
        if (this.inner.has(var1)) {
            return this.inner.getOrDefault(var1, var2);
        }

        String var3 = LevelNumerals.forKey(var1);
        return var3 != null ? var3 : this.inner.getOrDefault(var1, var2);
    }

    @Override
    public boolean has(String var1) {
        return this.inner.has(var1) || LevelNumerals.forKey(var1) != null;
    }

    @Override
    public boolean isDefaultRightToLeft() {
        return this.inner.isDefaultRightToLeft();
    }

    @Override
    public FormattedCharSequence getVisualOrder(FormattedText var1) {
        return this.inner.getVisualOrder(var1);
    }
}
