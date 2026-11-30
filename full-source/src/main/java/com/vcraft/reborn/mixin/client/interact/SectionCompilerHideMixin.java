package com.vcraft.reborn.mixin.client.interact;

import com.mojang.blaze3d.vertex.VertexSorting;
import com.vcraft.reborn.client.interact.place.HiddenBlocks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.client.renderer.chunk.SectionCompiler.Results;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(SectionCompiler.class)
public abstract class SectionCompilerHideMixin {
    @Unique
    private static final ThreadLocal<BlockAndTintGetter> vcraft$hidingView = new ThreadLocal<>();

    @Inject(method = "compile", at = @At("HEAD"))
    private void vcraft$beginSection(
        SectionPos var1, RenderSectionRegion var2, VertexSorting var3, SectionBufferBuilderPack var4, CallbackInfoReturnable<Results> var5
    ) {
        vcraft$hidingView.set(HiddenBlocks.touches(var1) ? HiddenBlocks.view(var2) : null);
    }

    @Inject(method = "compile", at = @At("RETURN"))
    private void vcraft$endSection(
        SectionPos var1, RenderSectionRegion var2, VertexSorting var3, SectionBufferBuilderPack var4, CallbackInfoReturnable<Results> var5
    ) {
        vcraft$hidingView.remove();
    }

    @Redirect(
        method = "compile",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/chunk/RenderSectionRegion;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"
        )
    )
    private BlockState vcraft$skipHidden(RenderSectionRegion var1, BlockPos var2) {
        return vcraft$hidingView.get() != null && HiddenBlocks.isHidden(var2) ? Blocks.AIR.defaultBlockState() : var1.getBlockState(var2);
    }

    @ModifyArg(
        method = "compile",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/block/ModelBlockRenderer;tesselateBlock(Lnet/minecraft/client/renderer/block/BlockQuadOutput;FFFLnet/minecraft/client/renderer/block/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;J)V"
        ),
        index = 4
    )
    private BlockAndTintGetter vcraft$neighboursSeeAir(BlockAndTintGetter var1) {
        BlockAndTintGetter var2 = vcraft$hidingView.get();
        return var2 != null ? var2 : var1;
    }
}
