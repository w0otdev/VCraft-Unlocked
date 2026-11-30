package com.vcraft.reborn.client.gui.scroll;

import com.vcraft.reborn.client.gui.typing.FieldState;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;

@Environment(EnvType.CLIENT)
public final class TextFieldInput {
    private TextFieldInput() {
    }

    public static boolean wheel(EditBox var0, FieldState var1, Font var2, String var3, double var4, double var6, double var8) {
        if (ScrollSettings.active() && var1.painted() && var8 != 0.0 && var2 != null && var3 != null && var0.isVisible() && var0.isMouseOver(var4, var6)) {
            int var11 = var2.width(var3);
            int var10;
            if (var11 <= (var10 = var0.getInnerWidth())) {
                return false;
            }

            var1.view().wheel(-var8 * 100.0, var11, var10);
            return true;
        } else {
            return false;
        }
    }
}
