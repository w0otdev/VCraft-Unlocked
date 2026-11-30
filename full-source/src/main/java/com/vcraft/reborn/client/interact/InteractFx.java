package com.vcraft.reborn.client.interact;

import com.vcraft.reborn.client.ambient.AmbientFx;
import com.vcraft.reborn.client.interact.place.PlaceAnimator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class InteractFx {
    private InteractFx() {
    }

    public static void initialize() {
        FxField.register();
        PlaceAnimator.initialize();
        AmbientFx.initialize();
        ClientTickEvents.END_CLIENT_TICK.register(BlockFx::tick);
        ClientTickEvents.END_CLIENT_TICK.register(HeatFx::tick);
        ClientPlayConnectionEvents.JOIN.register((var0, var1, var2) -> {
            FxField.clear();
            MaterialTable.clear();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((var0, var1) -> FxField.clear());
    }

    public static void shieldBroken(Player var0) {
        float var1 = Fx.amount("item_sparks", var0.getX(), var0.getY(), var0.getZ());
        int var2 = Fx.count(12.0F, var1);
        if (var2 != 0) {
            Vec3 var3 = Vec3.directionFromRotation(0.0F, var0.getYRot());
            double var4 = var0.getX() + var3.x * 0.45;
            double var6 = var0.getY() + var0.getBbHeight() * 0.6;
            double var8 = var0.getZ() + var3.z * 0.45;
            float var10 = (float)Mth.atan2(var3.z, var3.x);

            for (int var11 = 0; var11 < var2; var11++) {
                float var12 = var10 + Fx.signed((float) (Math.PI / 2));
                float var13 = Fx.range(0.12F, 0.26F);
                int var14 = Fx.RANDOM.nextInt(3) == 0 ? -2872 : -20406;
                FxField.spawn(
                    Shape.STREAK,
                    var4,
                    var6,
                    var8,
                    Mth.cos(var12) * var13,
                    Fx.range(0.02F, 0.16F),
                    Mth.sin(var12) * var13,
                    0.03F,
                    var14,
                    0.04F,
                    0.03F,
                    0.5F,
                    0.0F,
                    Fx.RANDOM.nextInt(8) + 10,
                    true,
                    true
                );
            }
        }
    }
}
