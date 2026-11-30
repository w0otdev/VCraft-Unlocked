package com.vcraft.reborn.client.ambient;

import com.vcraft.reborn.client.interact.BlockPalette;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.interact.FxField;
import com.vcraft.reborn.client.interact.HeatFx;
import com.vcraft.reborn.client.interact.Material;
import com.vcraft.reborn.client.interact.Shape;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public final class AmbientFx {
    private static final int TOTEM_GOLD = -10934;
    private static final int TOTEM_GREEN = -8527766;

    private AmbientFx() {
    }

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(MobAmbience::tick);
        ClientTickEvents.END_CLIENT_TICK.register(BlockAmbience::tick);
        ClientBlockEntityEvents.BLOCK_ENTITY_LOAD.register((var0, var1) -> {
            if (var0 instanceof BeaconBlockEntity) {
                BlockAmbience.beaconLoaded(var0.getBlockPos());
            }
        });
        ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((var0, var1) -> {
            if (var0 instanceof BeaconBlockEntity) {
                BlockAmbience.beaconUnloaded(var0.getBlockPos());
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((var0, var1) -> {
            MobAmbience.reset();
            BlockAmbience.reset();
        });
        UseEntityCallback.EVENT
            .register(
                (var0, var1, var2, var3, var4) -> {
                    Sheep var5;
                    if (var1.isClientSide()
                        && var3 instanceof Sheep
                        && !(var5 = (Sheep)var3).isSheared()
                        && !var5.isBaby()
                        && var5.isAlive()
                        && var0.getItemInHand(var2).is(Items.SHEARS)) {
                        MobAmbience.shorn(var5);
                    }

                    return InteractionResult.PASS;
                }
            );
    }

    public static void maceSlam(LevelAccessor var0, BlockPos var1) {
        if (var0 instanceof ClientLevel var2) {
            double var3 = var1.getX() + 0.5;
            double var5 = var1.getY() + 1.02;
            double var7 = var1.getZ() + 0.5;
            float var9 = Fx.amount("mace_slam", var3, var5, var7);
            if (!(var9 <= 0.0F)) {
                FxField.spawnRing(var3, var5, var7, 0.0F, 0.0F, 0.6F, 5.5F, -1445121, 34);
                FxField.spawnRing(var3, var5 + 0.01, var7, 0.0F, 0.0F, 0.3F, 1.8F, -1, 18);
                FxField.spawn(Shape.GLOW, var3, var5 + 0.3, var7, 0.0F, 0.0F, 0.0F, 1.6F, -1, 0.0F, 0.0F, 0.0F, 0.0F, 8, true, false);
                HeatFx.sparks(var3, var5 + 0.1, var7, Fx.count(10.0F, var9), 0.35F, 0.7F, false);
                BlockState var10 = var2.getBlockState(var1);
                if (!var10.isAir()) {
                    int var11 = Fx.count(18.0F, var9);

                    for (int var12 = 0; var12 < var11; var12++) {
                        float var13 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
                        float var14 = Fx.range(0.12F, 0.3F);
                        FxField.spawn(
                            Shape.CUBE,
                            var3 + Mth.cos(var13) * 0.6,
                            var5 + 0.05,
                            var7 + Mth.sin(var13) * 0.6,
                            Mth.cos(var13) * var14,
                            Fx.range(0.15F, 0.35F),
                            Mth.sin(var13) * var14,
                            Material.SOLID.size * Fx.range(0.7F, 1.2F),
                            Fx.shade(BlockPalette.pick(var10, Fx.RANDOM), Fx.range(0.85F, 1.05F)),
                            Material.SOLID,
                            Fx.RANDOM.nextInt(25) + 30,
                            false,
                            true
                        );
                    }
                }
            }
        }
    }

    public static void totemUsed(LivingEntity var0) {
        double var6 = var0.getX();
        double var2;
        double var4;
        float var8 = Fx.amount("totem_burst", var6, var4 = var0.getY() + var0.getBbHeight() * 0.5, var2 = var0.getZ());
        if (!(var8 <= 0.0F)) {
            for (int var1 = 0; var1 < 3; var1++) {
                FxField.spawnRing(
                    var6,
                    var4 + (var1 - 1) * 0.35,
                    var2,
                    Fx.signed(0.6F),
                    Fx.RANDOM.nextFloat() * (float) (Math.PI * 2),
                    0.3F,
                    1.1F + var1 * 0.25F,
                    var1 % 2 == 0 ? -10934 : -8527766,
                    22 + var1 * 4
                );
            }

            int var13 = Fx.count(40.0F, var8);

            for (int var9 = 0; var9 < var13; var9++) {
                float var10 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
                float var11 = Fx.range(0.3F, 0.7F);
                int var12 = FxField.spawn(
                    Shape.GLOW,
                    var6 + Mth.cos(var10) * var11,
                    var0.getY() + Fx.range(0.0F, var0.getBbHeight()),
                    var2 + Mth.sin(var10) * var11,
                    Mth.cos(var10) * 0.04F,
                    Fx.range(0.04F, 0.12F),
                    Mth.sin(var10) * 0.04F,
                    Fx.range(0.06F, 0.11F),
                    Fx.RANDOM.nextBoolean() ? -10934 : -8527766,
                    -0.001F,
                    0.05F,
                    0.0F,
                    0.0F,
                    Fx.RANDOM.nextInt(20) + 25,
                    true,
                    false
                );
                FxField.swirl(var12);
            }
        }
    }

    static boolean beacon(BeaconBlockEntity var0) {
        return !var0.getBeamSections().isEmpty();
    }
}
