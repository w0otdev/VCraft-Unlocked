package com.vcraft.reborn.client.particles.endportal;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public final class EndPortalFrameEyeEffect extends WorldEffect {
    private static final EndPortalFrameEyeEffect INSTANCE = new EndPortalFrameEyeEffect();
    private static final Identifier FLASH_TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/chest.png");
    private static final Identifier MOTE_TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/glowing.png");
    private static final int COLOR = 16745983;
    private static final int FLASH_TICKS = 24;
    private static final int MOTE_TICKS = 18;
    private static final int MOTES = 18;
    private static final double EYE_BOTTOM = 0.7775;
    private static final float EYE_HEIGHT = 0.3125F;
    private final List<EndPortalFrameEyeEffect.Flash> flashes = new ArrayList<>();
    private final List<EndPortalFrameEyeEffect.Mote> motes = new ArrayList<>();

    private EndPortalFrameEyeEffect() {
    }

    public static EndPortalFrameEyeEffect getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "end_portal_frame_eye";
    }

    @Override
    protected void clear() {
        this.flashes.clear();
        this.motes.clear();
    }

    public void onEndPortalFrameEyeAdded(ClientLevel var1, BlockPos var2) {
        if (this.enabled()) {
            EndPortalFrameEyeEffect.Flash var3 = new EndPortalFrameEyeEffect.Flash();
            var3.pos = var2.immutable();
            this.flashes.add(var3);
            double var4 = var2.getX() + 0.5;
            double var6 = var2.getY() + 0.7775 + 0.15625;
            double var8 = var2.getZ() + 0.5;

            for (int var10 = 0; var10 < 18; var10++) {
                EndPortalFrameEyeEffect.Mote var11 = new EndPortalFrameEyeEffect.Mote();
                float var12 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
                float var13 = Fx.range(0.08F, 0.3F);
                var11.x = var11.ox = var4 + Mth.cos(var12) * var13;
                var11.y = var11.oy = var6 + Fx.signed(0.06F);
                var11.z = var11.oz = var8 + Mth.sin(var12) * var13;
                float var14 = Fx.range(0.012F, 0.037F);
                var11.vx = Mth.cos(var12) * var14;
                var11.vz = Mth.sin(var12) * var14;
                var11.vy = Fx.range(0.018F, 0.046F);
                var11.half = Fx.range(0.08F, 0.16F);
                var11.spin = Fx.signed(8.0F);
                var11.rotation = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
                this.motes.add(var11);
            }
        }
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        this.flashes.removeIf(var0 -> ++var0.age >= 24);
        this.motes.removeIf(var0 -> {
            var0.ox = var0.x;
            var0.oy = var0.y;
            var0.oz = var0.z;
            var0.x = var0.x + var0.vx;
            var0.y = var0.y + var0.vy;
            var0.z = var0.z + var0.vz;
            var0.vy *= 0.92F;
            var0.rotation = var0.rotation + var0.spin;
            return ++var0.age >= 18;
        });
    }

    @Override
    protected void render(Frame var1) {
        float var3 = var1.partialTick;
        if (!this.flashes.isEmpty()) {
            VertexConsumer var2 = var1.additive(FLASH_TEXTURE);

            for (EndPortalFrameEyeEffect.Flash var5 : this.flashes) {
                BlockPos var6 = var5.pos;
                if (var1.within(var6.getX() + 0.5, var6.getY() + 1.0, var6.getZ() + 0.5, 96.0)) {
                    float var7 = Math.min(1.0F, (var5.age + var3) / 24.0F);
                    Quads.openBox(
                        var1, var2, var6.getX() + 0.5, var6.getY() + 0.7775, var6.getZ() + 0.5, 0.26F, 0.3125F, 16745983, (1.0F - var7) * (1.0F - var7)
                    );
                }
            }
        }

        if (!this.motes.isEmpty()) {
            VertexConsumer var13 = var1.additive(MOTE_TEXTURE);

            for (EndPortalFrameEyeEffect.Mote var15 : this.motes) {
                double var10 = Mth.lerp(var3, var15.ox, var15.x);
                double var8;
                double var16;
                if (var1.within(var10, var8 = Mth.lerp(var3, var15.oy, var15.y), var16 = Mth.lerp(var3, var15.oz, var15.z), 96.0)) {
                    float var12 = Math.min(1.0F, (var15.age + var3) / 18.0F);
                    Quads.billboard(
                        var1,
                        var13,
                        var10,
                        var8,
                        var16,
                        var15.half * (1.0F + 0.45F * var12),
                        var15.rotation + var15.spin * var3,
                        16745983,
                        (1.0F - var12) * (1.0F - var12),
                        15728880
                    );
                }
            }
        }
    }

    private static final class Flash {
        BlockPos pos;
        int age;
    }

    private static final class Mote {
        double x;
        double y;
        double z;
        double ox;
        double oy;
        double oz;
        float vx;
        float vy;
        float vz;
        float half;
        float spin;
        float rotation;
        int age;
    }
}
