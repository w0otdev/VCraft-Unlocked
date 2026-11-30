package com.vcraft.reborn.client.particles.endportal;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.render.FxDraw;
import com.vcraft.reborn.client.util.LightmapUtil;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

@Environment(EnvType.CLIENT)
public final class EndPortalActivationRay extends WorldEffect {
    private static final EndPortalActivationRay INSTANCE = new EndPortalActivationRay();
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/chest.png");
    private static final int[] PALETTE = new int[]{8704697, 6739688, 11582589};
    private static final float[] CORNER_OFFSETS = new float[]{0.0F, 0.22F, 0.55F, 0.78F};
    private static final float HALF = 1.499F;
    private static final int BEAT_TICKS = 60;
    private static final int FLASH_TICKS = 24;
    private static final int FADE_OUT_TICKS = 18;
    private final Set<BlockPos> candidates = new HashSet<>();
    private final Map<BlockPos, EndPortalActivationRay.Ray> rays = new HashMap<>();

    private EndPortalActivationRay() {
    }

    public static EndPortalActivationRay getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "end_portal_activation_ray";
    }

    @Override
    protected boolean tracksChunks() {
        return true;
    }

    @Override
    protected void clear() {
        this.candidates.clear();
        this.rays.clear();
    }

    public void onEndPortalBlockUpdated(ClientLevel var1, BlockPos var2) {
        if (this.enabled()) {
            this.queueAround(var2);
        }
    }

    @Override
    protected void onChunkLoad(ClientLevel var1, LevelChunk var2) {
        LevelChunkSection[] var3 = var2.getSections();
        MutableBlockPos var4 = new MutableBlockPos();

        for (int var5 = 0; var5 < var3.length; var5++) {
            LevelChunkSection var6 = var3[var5];
            if (!var6.hasOnlyAir() && var6.maybeHas(var0 -> var0.is(Blocks.END_PORTAL))) {
                int var7 = SectionPos.sectionToBlockCoord(var2.getSectionYFromSectionIndex(var5));

                for (int var8 = 0; var8 < 16; var8++) {
                    for (int var9 = 0; var9 < 16; var9++) {
                        for (int var10 = 0; var10 < 16; var10++) {
                            if (var6.getBlockState(var10, var8, var9).is(Blocks.END_PORTAL)) {
                                this.queueAround(var4.set(var2.getPos().getMinBlockX() + var10, var7 + var8, var2.getPos().getMinBlockZ() + var9));
                            }
                        }
                    }
                }
            }
        }
    }

    private void queueAround(BlockPos var1) {
        for (int var2 = -1; var2 <= 1; var2++) {
            for (int var3 = -1; var3 <= 1; var3++) {
                this.candidates.add(new BlockPos(var1.getX() + var2, var1.getY(), var1.getZ() + var3));
            }
        }
    }

    private static boolean isComplete(ClientLevel var0, BlockPos var1) {
        MutableBlockPos var2 = new MutableBlockPos();

        for (int var3 = -1; var3 <= 1; var3++) {
            for (int var4 = -1; var4 <= 1; var4++) {
                var2.set(var1.getX() + var3, var1.getY(), var1.getZ() + var4);
                if (!LightmapUtil.hasLoadedChunk(var0, var2) || !var0.getBlockState(var2).is(Blocks.END_PORTAL)) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        if (!this.candidates.isEmpty()) {
            for (BlockPos var5 : this.candidates) {
                if (isComplete(var2, var5)) {
                    EndPortalActivationRay.Ray var3 = this.rays.get(var5);
                    if (var3 == null) {
                        var3 = newRay();
                        this.rays.put(var5, var3);
                    }

                    var3.fadingOut = false;
                }
            }

            this.candidates.clear();
        }

        Iterator var7 = this.rays.entrySet().iterator();

        while (var7.hasNext()) {
            Entry var8 = (Entry)var7.next();
            EndPortalActivationRay.Ray var6 = (EndPortalActivationRay.Ray)var8.getValue();
            var6.age++;
            var6.prevFade = var6.fade;
            if (!var6.fadingOut && var6.age % 10 == 0 && !isComplete(var2, (BlockPos)var8.getKey())) {
                var6.fadingOut = true;
            }

            if (var6.fadingOut) {
                var6.fade -= 0.055555556F;
                if (var6.fade <= 0.0F) {
                    var7.remove();
                }
            } else {
                var6.fade = Math.min(1.0F, var6.fade + 0.16F);
            }
        }
    }

    private static EndPortalActivationRay.Ray newRay() {
        EndPortalActivationRay.Ray var1 = new EndPortalActivationRay.Ray();
        int[] var2 = new int[]{0, 1, 2};

        for (int var0 = 2; var0 > 0; var0--) {
            int var3 = Fx.RANDOM.nextInt(var0 + 1);
            int var4 = var2[var0];
            var2[var0] = var2[var3];
            var2[var3] = var4;
        }

        for (int var5 = 0; var5 < 3; var5++) {
            var1.colors[var5] = PALETTE[var2[var5]];
        }

        return var1;
    }

    private static int sample(int[] var0, float var1) {
        float var2 = Mth.frac(var1) * 3.0F;
        int var3 = (int)var2;
        float var4 = FxDraw.smoothstep(0.0F, 1.0F, var2 - var3);
        return ARGB.srgbLerp(var4, var0[var3 % 3], var0[(var3 + 1) % 3]);
    }

    @Override
    protected void render(Frame var1) {
        if (!this.rays.isEmpty()) {
            VertexConsumer var2 = null;

            for (Entry var4 : this.rays.entrySet()) {
                BlockPos var7 = (BlockPos)var4.getKey();
                EndPortalActivationRay.Ray var8 = (EndPortalActivationRay.Ray)var4.getValue();
                double var9 = var7.getX() + 0.5;
                double var11 = var7.getZ() + 0.5;
                if (var1.within(var9, var7.getY() + 1.0, var11, 96.0)) {
                    float var13 = var8.age + var1.partialTick;
                    float var14 = var13 % 60.0F / 60.0F;
                    float var5;
                    if (var14 < 0.5F) {
                        float var6 = var14 / 0.5F;
                        var5 = var6 * var6;
                    } else {
                        float var32 = 1.0F - (var14 - 0.5F) / 0.5F;
                        var5 = var32 * var32;
                    }

                    float var33 = 0.25F + 0.75F * var5;
                    float var15 = var13 < 24.0F ? (1.0F - var13 / 24.0F) * (1.0F - var13 / 24.0F) : 0.0F;
                    float var17 = Mth.lerp(var1.partialTick, var8.prevFade, var8.fade) * Math.max(var33, var15);
                    if (!(var17 <= 0.01F)) {
                        if (var2 == null) {
                            var2 = var1.additive(TEXTURE);
                        }

                        float var18 = (float)(var9 - 1.499F - var1.camPos.x);
                        float var19 = (float)(var9 + 1.499F - var1.camPos.x);
                        float var20 = (float)(var11 - 1.499F - var1.camPos.z);
                        float var21 = (float)(var11 + 1.499F - var1.camPos.z);
                        float var22 = (float)(var7.getY() + 0.77 - var1.camPos.y);
                        float var23 = var22 + 1.0F;
                        float[][] var24 = new float[][]{
                            {var18, var20, var19, var20}, {var19, var20, var19, var21}, {var19, var21, var18, var21}, {var18, var21, var18, var20}
                        };

                        for (int var25 = 0; var25 < 4; var25++) {
                            float var26 = var13 * 0.012F + var25 * 0.13F;
                            int var27 = sample(var8.colors, var26 + CORNER_OFFSETS[0]);
                            int var28 = sample(var8.colors, var26 + CORNER_OFFSETS[1]);
                            int var29 = sample(var8.colors, var26 + CORNER_OFFSETS[2]);
                            int var30 = sample(var8.colors, var26 + CORNER_OFFSETS[3]);
                            float[] var31 = var24[var25];
                            Quads.wall(var1, var2, var31[0], var31[1], var31[2], var31[3], var22, var23, var27, var28, var29, var30, var17);
                        }
                    }
                }
            }
        }
    }

    private static final class Ray {
        final int[] colors = new int[3];
        int age;
        float fade;
        float prevFade;
        boolean fadingOut;
    }
}
