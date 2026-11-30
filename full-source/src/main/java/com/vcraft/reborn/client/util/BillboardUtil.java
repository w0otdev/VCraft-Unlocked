package com.vcraft.reborn.client.util;

import net.minecraft.client.Camera;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class BillboardUtil {
    private BillboardUtil() {
    }

    public static void setCameraBasis(Camera var0, Vector3f var1, Vector3f var2) {
        Vector3fc var3 = var0.leftVector();
        var1.set(-var3.x(), -var3.y(), -var3.z());
        var2.set(var0.upVector());
    }

    public static Vector3f cameraRight(Camera var0) {
        Vector3fc var1 = var0.leftVector();
        return new Vector3f(-var1.x(), -var1.y(), -var1.z());
    }

    public static Vector3f cameraUp(Camera var0) {
        return new Vector3f(var0.upVector());
    }
}
