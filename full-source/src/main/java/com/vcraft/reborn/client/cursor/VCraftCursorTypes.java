package com.vcraft.reborn.client.cursor;

import com.mojang.blaze3d.platform.cursor.CursorType;
import com.mojang.blaze3d.platform.cursor.CursorTypes;

public final class VCraftCursorTypes {
    public static final CursorType GRABBING = create("grabbing");
    public static final CursorType SHIFT = create("shift");
    public static final CursorType BUSY = create("busy");
    public static final CursorType RESIZE_EW_HOLD = createStandard(221189, "resize_ew", CursorTypes.RESIZE_EW);
    public static final CursorType RESIZE_NS_HOLD = createStandard(221190, "resize_ns", CursorTypes.RESIZE_NS);
    public static final CursorType RESIZE_ALL_HOLD = createStandard(221193, "resize_all", CursorTypes.RESIZE_ALL);

    private VCraftCursorTypes() {
    }

    private static CursorType create(String var0) {
        return createStandard(221185, var0, CursorType.DEFAULT);
    }

    private static CursorType createStandard(int var0, String var1, CursorType var2) {
        return CursorType.createStandardCursor(var0, var1, var2);
    }

    public static boolean isHoldType(CursorType var0) {
        return var0 == RESIZE_EW_HOLD || var0 == RESIZE_NS_HOLD || var0 == RESIZE_ALL_HOLD;
    }
}
