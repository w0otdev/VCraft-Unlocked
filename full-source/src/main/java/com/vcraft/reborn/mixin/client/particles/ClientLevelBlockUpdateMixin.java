package com.vcraft.reborn.mixin.client.particles;

import com.vcraft.reborn.client.particles.endportal.EndPortalActivationRay;
import com.vcraft.reborn.client.particles.endportal.EndPortalFrameEyeEffect;
import com.vcraft.reborn.client.particles.world.EnchantingTableGlyphField;
import com.vcraft.reborn.client.particles.world.EnderChestGlow;
import com.vcraft.reborn.client.particles.world.RespawnAnchorChargeParticles;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ClientLevel.class)
public abstract class ClientLevelBlockUpdateMixin {
    @Inject(method = "sendBlockUpdated", at = @At("TAIL"))
    private void vcraft$blockUpdated(BlockPos var1, BlockState var2, BlockState var3, int var4, CallbackInfo var5) {
        if (var2 != var3) {
            ClientLevel var6 = (ClientLevel)this;
            if (!var2.is(Blocks.END_PORTAL) && var3.is(Blocks.END_PORTAL)) {
                EndPortalActivationRay.getInstance().onEndPortalBlockUpdated(var6, var1.immutable());
            }

            if (var2.is(Blocks.END_PORTAL_FRAME)
                && var3.is(Blocks.END_PORTAL_FRAME)
                && !var2.getValue(EndPortalFrameBlock.HAS_EYE)
                && var3.getValue(EndPortalFrameBlock.HAS_EYE)) {
                EndPortalFrameEyeEffect.getInstance().onEndPortalFrameEyeAdded(var6, var1.immutable());
            }

            if (var2.is(Blocks.ENDER_CHEST) || var3.is(Blocks.ENDER_CHEST)) {
                EnderChestGlow.getInstance().onBlockUpdated(var6, var1, var2, var3);
            }

            if (var2.is(Blocks.ENCHANTING_TABLE) || var3.is(Blocks.ENCHANTING_TABLE)) {
                EnchantingTableGlyphField.getInstance().onBlockUpdated(var6, var1, var2, var3);
            }

            if (var3.is(Blocks.RESPAWN_ANCHOR)) {
                RespawnAnchorChargeParticles.onBlockUpdated(var1, var2, var3, var6.getRandom());
            }
        }
    }
}
