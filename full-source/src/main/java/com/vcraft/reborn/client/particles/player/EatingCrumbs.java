package com.vcraft.reborn.client.particles.player;

import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.interact.FxField;
import com.vcraft.reborn.client.interact.ItemPalette;
import com.vcraft.reborn.client.interact.Shape;
import com.vcraft.reborn.client.particles.Particles;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class EatingCrumbs {
    private static final int MILK = -724246;
    private static final int HONEY = -1070806;
    private static final int OMINOUS = -6266474;
    private static final int POTION = -12618012;

    private EatingCrumbs() {
    }

    public static boolean crumbs(LivingEntity var0, ItemStack var1, int var2) {
        ClientLevel var3 = level(var0, var1);
        if (var3 == null) {
            return false;
        }

        Vec3 var4 = mouth(var0);
        float var5 = Fx.amount("eating_crumbs", var4.x, var4.y, var4.z);
        int var6 = Fx.count(var2, var5);
        if (var6 > 0 && FxField.size() + var6 <= 4096) {
            int[] var7 = ItemPalette.of(var1, var3);

            for (int var8 = 0; var8 < var6; var8++) {
                Vec3 var9 = launch(var0, Fx.range(0.03F, 0.07F), Fx.range(0.05F, 0.12F));
                FxField.spawn(
                    Shape.CUBE,
                    var4.x,
                    var4.y,
                    var4.z,
                    (float)var9.x,
                    (float)var9.y,
                    (float)var9.z,
                    Fx.range(0.025F, 0.045F),
                    Fx.shade(ItemPalette.pick(var7, Fx.RANDOM), Fx.range(0.85F, 1.1F)),
                    0.045F,
                    0.03F,
                    0.3F,
                    0.0F,
                    Fx.RANDOM.nextInt(20) + 35,
                    false,
                    true
                );
            }

            return true;
        } else {
            return false;
        }
    }

    public static boolean droplets(LivingEntity var0, ItemStack var1, int var2) {
        ClientLevel var3 = level(var0, var1);
        if (var3 == null) {
            return false;
        }

        Vec3 var4 = mouth(var0);
        float var5 = Fx.amount("eating_crumbs", var4.x, var4.y, var4.z);
        int var6 = Fx.count(var2 * 0.6F, var5);
        if (var6 > 0 && FxField.size() + var6 <= 4096) {
            int var7 = liquidColor(var1, var3);

            for (int var8 = 0; var8 < var6; var8++) {
                Vec3 var9 = launch(var0, Fx.range(0.01F, 0.04F), Fx.range(-0.02F, 0.05F));
                FxField.spawn(
                    Shape.CUBE,
                    var4.x,
                    var4.y,
                    var4.z,
                    (float)var9.x,
                    (float)var9.y,
                    (float)var9.z,
                    Fx.range(0.022F, 0.038F),
                    Fx.shade(var7, Fx.range(0.9F, 1.15F)),
                    0.06F,
                    0.02F,
                    0.0F,
                    0.0F,
                    Fx.RANDOM.nextInt(12) + 18,
                    false,
                    true
                );
            }

            return true;
        } else {
            return false;
        }
    }

    private static ClientLevel level(LivingEntity var0, ItemStack var1) {
        return var0 instanceof Player && !var1.isEmpty() ? Particles.clientLevel(var0.level()) : null;
    }

    private static Vec3 mouth(LivingEntity var0) {
        Vec3 var1 = new Vec3(Fx.signed(0.12F), -Fx.range(0.2F, 0.35F), 0.5);
        var1 = var1.xRot(-var0.getXRot() * (float) (Math.PI / 180.0)).yRot(-var0.getYRot() * (float) (Math.PI / 180.0));
        return var1.add(var0.getX(), var0.getEyeY(), var0.getZ());
    }

    private static Vec3 launch(LivingEntity var0, float var1, float var2) {
        Vec3 var3 = new Vec3(Fx.signed(0.04F), 0.0, var1).yRot(-var0.getYRot() * (float) (Math.PI / 180.0));
        return var3.add(0.0, var2, 0.0);
    }

    private static int liquidColor(ItemStack var0, ClientLevel var1) {
        if (var0.is(Items.MILK_BUCKET)) {
            return -724246;
        }

        if (var0.is(Items.HONEY_BOTTLE)) {
            return -1070806;
        }

        if (var0.is(Items.OMINOUS_BOTTLE)) {
            return -6266474;
        }

        PotionContents var2 = var0.get(DataComponents.POTION_CONTENTS);
        return var2 != null ? 0xFF000000 | var2.getColorOr(-12618012) : ItemPalette.pick(ItemPalette.of(var0, var1), Fx.RANDOM);
    }
}
