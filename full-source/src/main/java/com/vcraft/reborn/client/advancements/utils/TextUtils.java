package com.vcraft.reborn.client.advancements.utils;

import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public final class TextUtils {
    private TextUtils() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static String toString(FormattedCharSequence var0) {
        if (var0 == null) {
            return "";
        }

        StringBuilder var1 = new StringBuilder();
        var0.accept((var1x, var2, var3) -> {
            var1.appendCodePoint(var3);
            return true;
        });
        return var1.toString();
    }

    public static String toString(Component var0) {
        return var0 == null ? "" : toString(var0.getVisualOrderText());
    }
}
