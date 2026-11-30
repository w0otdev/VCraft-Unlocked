package com.vcraft.reborn.mixin.client.visuality;

import com.vcraft.reborn.client.visuality.VisualityClient;
import com.vcraft.reborn.client.visuality.registry.VisualityParticles;
import com.vcraft.reborn.client.visuality.util.ParticleUtils;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Entity.class, priority = 1100)
abstract class EntityMixin {
    @Shadow
    public abstract Level level();

    @Inject(method = "spawnSprintParticle", at = @At("HEAD"))
    private void vcraft$visuality$spawnSprintingParticles(CallbackInfo var1) {
        Entity var2 = (Entity)this;
        Level var3 = this.level();
        BlockState var4 = var2.getBlockStateOn();
        if (var3.isClientSide()
            && VisualityClient.soulParticles()
            && var4.is(BlockTags.WITHER_SUMMON_BASE_BLOCKS)
            && ThreadLocalRandom.current().nextInt(5) == 0) {
            ParticleUtils.add(var3, VisualityParticles.SOUL, var2.getX(), var2.getY() + 0.1, var2.getZ());
        }
    }
}
