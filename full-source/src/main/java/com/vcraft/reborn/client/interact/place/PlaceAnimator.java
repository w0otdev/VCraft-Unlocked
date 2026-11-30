package com.vcraft.reborn.client.interact.place;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.util.LightmapUtil;
import com.vcraft.reborn.mixin.client.interact.ClientLevelExtractorAccess;
import com.vcraft.reborn.mixin.client.interact.LevelExtractorDirtyInvoker;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class PlaceAnimator {
    private static final double MAX_DIST2 = 1024.0;
    private static final int LINGER = 3;
    private static final float LINGER_SCALE = 0.996F;
    private static final int MAX_ACTIVE = 64;
    private static final int BOUNCY_GROW_TICKS = 12;
    private static final List<PlaceAnimator.Anim> active = new ArrayList<>();

    private PlaceAnimator() {
    }

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(PlaceAnimator::tick);
        LevelRenderEvents.COLLECT_SUBMITS.register(PlaceAnimator::render);
    }

    public static void placed(ClientLevel var0, BlockPos var1, BlockState var2, Direction var3) {
        if (Config.blockPlacementAnimationEnabled() && animatable(var0, var1, var2)) {
            start(var0, new PlaceAnimator.Anim(var1, var2, PlaceAnimator.Curve.GROW, var3.getOpposite(), true));
        }
    }

    public static void ignited(ClientLevel var0, BlockPos var1) {
        BlockState var2 = var0.getBlockState(var1);
        if (Config.blockPlacementAnimationEnabled() && var2.getBlock() instanceof BaseFireBlock && !tooFar(var1)) {
            start(var0, new PlaceAnimator.Anim(var1, var2, PlaceAnimator.Curve.IGNITE, Direction.DOWN, true));
        }
    }

    public static void blockChanged(ClientLevel var0, BlockPos var1, BlockState var2, BlockState var3) {
        if (var2 != var3) {
            for (PlaceAnimator.Anim var5 : active) {
                if (var5.pos.equals(var1) && var5.curve != PlaceAnimator.Curve.EXTINGUISH && var5.state != var3) {
                    finish(var0, var5);
                    var5.age = var5.ticks + 3;
                }
            }

            if (var2.getBlock() instanceof BaseFireBlock
                && !(var3.getBlock() instanceof BaseFireBlock)
                && Config.blockPlacementAnimationEnabled()
                && !tooFar(var1)) {
                start(var0, new PlaceAnimator.Anim(var1, var2, PlaceAnimator.Curve.EXTINGUISH, Direction.DOWN, false));
            }
        }
    }

    private static boolean animatable(ClientLevel var0, BlockPos var1, BlockState var2) {
        if (var2.getRenderShape() != RenderShape.MODEL || var2.hasBlockEntity()) {
            return false;
        } else if (var2.is(BlockTags.BEDS) || var2.getBlock() instanceof DoublePlantBlock || var2.getBlock() instanceof DoorBlock) {
            return false;
        } else {
            return var2.getCollisionShape(var0, var1).isEmpty() ? false : !tooFar(var1);
        }
    }

    private static boolean tooFar(BlockPos var0) {
        Vec3 var1 = Minecraft.getInstance().gameRenderer.mainCamera().position();
        return var1.distanceToSqr(var0.getX() + 0.5, var0.getY() + 0.5, var0.getZ() + 0.5) > 1024.0;
    }

    private static void start(ClientLevel var0, PlaceAnimator.Anim var1) {
        Iterator var2 = active.iterator();

        while (var2.hasNext()) {
            PlaceAnimator.Anim var3 = (PlaceAnimator.Anim)var2.next();
            if (var3.pos.equals(var1.pos)) {
                finish(var0, var3);
                var2.remove();
            }
        }

        if (active.size() < 64) {
            var1.render.randomSeedPos = var1.pos;
            var1.render.blockPos = var1.pos;
            var1.render.blockState = var1.state;
            var1.render.biome = var0.getBiome(var1.pos);
            var1.render.cardinalLighting = var0.cardinalLighting();
            var1.render.lightEngine = var0.getLightEngine();
            var1.render.level = var0;
            var1.render.blockLight = LightmapUtil.brightestNeighbour(var0, LightLayer.BLOCK, var1.pos);
            var1.render.skyLight = LightmapUtil.brightestNeighbour(var0, LightLayer.SKY, var1.pos);
            active.add(var1);
            if (var1.hides) {
                HiddenBlocks.hide(var1.pos);
                remesh(var0, var1.pos);
            }
        }
    }

    private static void finish(ClientLevel var0, PlaceAnimator.Anim var1) {
        if (var1.hides && !var1.shown) {
            var1.shown = true;
            HiddenBlocks.show(var1.pos);
            remesh(var0, var1.pos);
        }
    }

    private static void remesh(ClientLevel var0, BlockPos var1) {
        ((LevelExtractorDirtyInvoker)((ClientLevelExtractorAccess)var0).vcraft$levelExtractor()).vcraft$setBlockDirty(var1, true);
    }

    public static void reset() {
        active.clear();
        HiddenBlocks.clear();
    }

    private static void tick(Minecraft var0) {
        ClientLevel var1 = var0.level;
        if (var1 == null) {
            reset();
        } else if (!active.isEmpty()) {
            if (Config.blockPlacementAnimationEnabled()) {
                if (!var0.isPaused()) {
                    Iterator var4 = active.iterator();

                    while (var4.hasNext()) {
                        PlaceAnimator.Anim var5 = (PlaceAnimator.Anim)var4.next();
                        var5.age++;
                        if (var5.age >= var5.ticks) {
                            finish(var1, var5);
                        }

                        if (var5.age >= var5.ticks + 3) {
                            var4.remove();
                        }
                    }
                }
            } else {
                for (PlaceAnimator.Anim var3 : active) {
                    finish(var1, var3);
                }

                active.clear();
            }
        }
    }

    public static void submitShadow(PoseStack var0, SubmitNodeCollector var1) {
        if (!active.isEmpty()) {
            submit(var0, var1, true);
        }
    }

    private static void render(LevelRenderContext var0) {
        if (!active.isEmpty()) {
            PoseStack var1 = var0.poseStack();
            SubmitNodeCollector var2 = var0.submitNodeCollector();
            if (var1 != null && var2 != null) {
                submit(var1, var2, false);
            }
        }
    }

    private static void submit(PoseStack var0, SubmitNodeCollector var1, boolean var2) {
        Minecraft var3 = Minecraft.getInstance();
        Vec3 var4 = var3.gameRenderer.mainCamera().position();
        float var5 = var3.getDeltaTracker().getGameTimeDeltaPartialTick(false);

        for (PlaceAnimator.Anim var7 : active) {
            if (!var2 || var7.curve == PlaceAnimator.Curve.GROW) {
                float var8 = Mth.clamp((var7.age + var5) / var7.ticks, 0.0F, 1.0F);
                if (var7.curve != PlaceAnimator.Curve.EXTINGUISH || !(var8 >= 1.0F)) {
                    var0.pushPose();
                    var0.translate(var7.pos.getX() - var4.x, var7.pos.getY() - var4.y, var7.pos.getZ() - var4.z);
                    switch (var7.curve) {
                        case GROW:
                            grow(var0, var7, var8);
                            break;
                        case IGNITE:
                            ignite(var0, var8);
                            break;
                        case EXTINGUISH:
                            extinguish(var0, var8);
                    }

                    if (var7.shown) {
                        var0.translate(0.5F, 0.5F, 0.5F);
                        var0.scale(0.996F, 0.996F, 0.996F);
                        var0.translate(-0.5F, -0.5F, -0.5F);
                    }

                    var1.submitMovingBlock(var0, var7.render, 0);
                    var0.popPose();
                }
            }
        }
    }

    private static float easeOut(float var0) {
        float var1 = 1.0F - var0;
        return 1.0F - var1 * var1 * var1;
    }

    private static float spring(float var0) {
        return 1.0F - (float)Math.exp(-5.5F * var0) * Mth.cos(9.5F * var0);
    }

    private static void grow(PoseStack var0, PlaceAnimator.Anim var1, float var2) {
        float var3 = var2 >= 1.0F ? 1.0F : (var1.bouncy ? spring(var2) : easeOut(var2));
        Direction var4 = var1.attached;
        float var5 = 0.5F + var4.getStepX() * 0.5F;
        float var6 = 0.5F + var4.getStepY() * 0.5F;
        float var7 = 0.5F + var4.getStepZ() * 0.5F;
        float var8 = var3 * (1.0F + var1.squash * (1.0F - var3));
        float var9 = var3 * (1.0F - var1.squash * 0.5F * (1.0F - var3));
        float var10 = var4.getAxis() == Axis.X ? var8 : var9;
        float var11 = var4.getAxis() == Axis.Y ? var8 : var9;
        float var12 = var4.getAxis() == Axis.Z ? var8 : var9;
        var0.translate(var5, var6, var7);
        if (var1.bouncy) {
            float var13 = (1.0F - var2) * (1.0F - var2);
            var0.rotate(com.mojang.math.Axis.XP.rotationDegrees(var1.tiltX * var13));
            var0.rotate(com.mojang.math.Axis.ZP.rotationDegrees(var1.tiltZ * var13));
        }

        var0.scale(Math.max(var10, 0.001F), Math.max(var11, 0.001F), Math.max(var12, 0.001F));
        var0.translate(-var5, -var6, -var7);
    }

    private static void ignite(PoseStack var0, float var1) {
        float var2 = 1.9F;
        float var3 = var1 - 1.0F;
        float var4 = 1.0F + (var2 + 1.0F) * var3 * var3 * var3 + var2 * var3 * var3;
        float var5 = 1.2F - 0.2F * var1;
        var0.translate(0.5F, 0.0F, 0.5F);
        var0.scale(var5, Math.max(var4, 0.001F), var5);
        var0.translate(-0.5F, 0.0F, -0.5F);
    }

    private static void extinguish(PoseStack var0, float var1) {
        float var2 = 1.0F - var1;
        float var3 = var2 * var2 * var2;
        var0.translate(0.5F, -0.05F * var1, 0.5F);
        var0.scale(1.0F, Math.max(var3, 0.001F), 1.0F);
        var0.translate(-0.5F, 0.0F, -0.5F);
    }

    private static final class Anim {
        final BlockPos pos;
        final BlockState state;
        final PlaceAnimator.Curve curve;
        final Direction attached;
        final float squash;
        final boolean bouncy;
        final float tiltX;
        final float tiltZ;
        final int ticks;
        final boolean hides;
        final PlaceAnimator.LitBlockState render = new PlaceAnimator.LitBlockState();
        int age;
        boolean shown;

        Anim(BlockPos var1, BlockState var2, PlaceAnimator.Curve var3, Direction var4, boolean var5) {
            this.pos = var1.immutable();
            this.state = var2;
            this.curve = var3;
            this.attached = var4;
            this.hides = var5;
            this.squash = Fx.range(0.1F, 0.2F);
            this.bouncy = var3 == PlaceAnimator.Curve.GROW && Config.bouncyBlockPlacement();
            this.tiltX = this.bouncy ? Fx.signed(14.0F) : 0.0F;
            this.tiltZ = this.bouncy ? Fx.signed(14.0F) : 0.0F;
            this.ticks = this.bouncy ? 12 : var3.ticks;
        }
    }

    private enum Curve {
        GROW(4),
        IGNITE(10),
        EXTINGUISH(6);

        final int ticks;

        Curve(int nullxx) {
            this.ticks = nullxx;
        }
    }

    private static final class LitBlockState extends MovingBlockRenderState {
        int blockLight;
        int skyLight;
        ClientLevel level;

        @Override
        public BlockState getBlockState(BlockPos var1) {
            return this.level != null && !var1.equals(this.blockPos) && !HiddenBlocks.isHidden(var1)
                ? this.level.getBlockState(var1)
                : super.getBlockState(var1);
        }

        @Override
        public int getBrightness(LightLayer var1, BlockPos var2) {
            int var3 = var2.equals(this.blockPos) ? 0 : super.getBrightness(var1, var2);
            return var3 > 0 ? var3 : (var1 == LightLayer.SKY ? this.skyLight : this.blockLight);
        }
    }
}
