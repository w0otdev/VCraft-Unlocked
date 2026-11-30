package com.vcraft.reborn.mixin.client.visuality;

import com.vcraft.reborn.client.visuality.VisualityClient;
import com.vcraft.reborn.client.visuality.registry.VisualityParticles;
import com.vcraft.reborn.client.visuality.util.ParticleUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
public abstract class BlockMixin extends BlockBehaviour implements ItemLike {
    public BlockMixin(Properties var1) {
        super(var1);
    }

    @Inject(method = "animateTick", at = @At("TAIL"))
    private void vcraft$visuality$randomDisplayTick(BlockState var1, Level var2, BlockPos var3, RandomSource var4, CallbackInfo var5) {
        if (VisualityClient.soulParticles()
            && var1.is(BlockTags.WITHER_SUMMON_BASE_BLOCKS)
            && var2.getBlockState(var3.above()).isAir()
            && var4.nextFloat() > 0.995F) {
            ParticleUtils.add(var2, VisualityParticles.SOUL, var3.getX() + var4.nextDouble(), var3.getY() + 1.1, var3.getZ() + var4.nextDouble());
        }
    }
}
