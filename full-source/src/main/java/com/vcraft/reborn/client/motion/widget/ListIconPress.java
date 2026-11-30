package com.vcraft.reborn.client.motion.widget;

import com.vcraft.reborn.client.motion.GuiScope;
import java.lang.ref.WeakReference;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.SelectableEntry;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public final class ListIconPress {
    private static final int ICON = 32;
    private static WeakReference<Object> pressedEntry = new WeakReference<>(null);

    private ListIconPress() {
    }

    public static void pressed(Object var0) {
        pressedEntry = new WeakReference<>(var0);
    }

    public static int offset(SelectableEntry var0, Identifier var1, int var2, int var3) {
        if (pressedEntry.get() != var0) {
            return 0;
        } else if (!GuiScope.leftMouseDown()) {
            pressedEntry = new WeakReference<>(null);
            return 0;
        } else {
            return hotspotHovered(var0, var1.getPath(), var2, var3) ? 1 : 0;
        }
    }

    private static boolean hotspotHovered(SelectableEntry var0, String var1, int var2, int var3) {
        return switch (basePath(var1)) {
            case "server_list/join" -> var0.mouseOverRightHalf(var2, var3, 32);
            case "server_list/move_up" -> var0.mouseOverTopLeftQuarter(var2, var3, 32);
            case "server_list/move_down" -> var0.mouseOverBottomLeftQuarter(var2, var3, 32);
            case "transferable_list/select", "world_list/join", "world_list/marked_join" -> var0.mouseOverIcon(var2, var3, 32);
            case "transferable_list/unselect" -> var0.mouseOverLeftHalf(var2, var3, 32);
            case "transferable_list/move_up" -> var0.mouseOverTopRightQuarter(var2, var3, 32);
            case "transferable_list/move_down" -> var0.mouseOverBottomRightQuarter(var2, var3, 32);
            default -> false;
        };
    }

    private static String basePath(String var0) {
        return var0.endsWith("_highlighted") ? var0.substring(0, var0.length() - "_highlighted".length()) : var0;
    }
}
