package com.vcraft.reborn.client.particles.world;

import com.vcraft.reborn.client.interact.FxField;
import com.vcraft.reborn.client.interact.Shape;
import com.vcraft.reborn.client.performance.Config;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public final class RespawnAnchorChargeParticles {
    private static final int LIGHT = -5030968;
    private static final int DEEP = -8642604;
    private static final int MOTES = 24;

    private RespawnAnchorChargeParticles() {
    }

    public static void onBlockUpdated(BlockPos var0, BlockState var1, BlockState var2, RandomSource var3) {
        if (var2.getBlock() instanceof RespawnAnchorBlock && var1.getBlock() instanceof RespawnAnchorBlock) {
            if (var2.getValue(RespawnAnchorBlock.CHARGE) > var1.getValue(RespawnAnchorBlock.CHARGE)) {
                spawn(var0, var3);
            }
        }
    }

    public static void spawn(BlockPos var0, RandomSource var1) {
        Config.get();
        if (Config.particleEffectEnabled("respawn_anchor_charge")) {
            for (int var2 = 0; var2 < 24; var2++) {
                double var3 = var0.getX() + 0.5 + (var1.nextFloat() * 2.0F - 1.0F) * 0.12F;
                double var5 = var0.getZ() + 0.5 + (var1.nextFloat() * 2.0F - 1.0F) * 0.12F;
                float var7 = (var1.nextFloat() * 2.0F - 1.0F) * 0.012F;
                float var8 = (var1.nextFloat() * 2.0F - 1.0F) * 0.012F;
                float var9 = 0.032F + var1.nextFloat() * 0.107999995F;
                float var10 = 0.055F + var1.nextFloat() * 0.049999997F;
                int var11 = ARGB.srgbLerp(var1.nextFloat(), -5030968, -8642604);
                FxField.spawn(
                    Shape.GLOW, var3, var0.getY() + 1.01, var5, var7, var9, var8, var10, var11, 0.0F, 0.06F, 0.0F, 0.0F, 24 + var1.nextInt(12), true, false
                );
            }
        }
    }
}
