package com.vcraft.reborn.client.particles.player;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.Particles;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.performance.Config;
import com.vcraft.reborn.client.render.pipeline.VCraftRenderTypes;
import com.vcraft.reborn.client.util.LightmapUtil;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayDeque;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public final class PlayerDust extends WorldEffect {
    private static final PlayerDust INSTANCE = new PlayerDust();
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/dust.png");
    private static final int COLUMNS = 9;
    private static final int ROWS = 4;
    private final Int2ObjectOpenHashMap<PlayerDust.State> states = new Int2ObjectOpenHashMap<>();
    private final ArrayDeque<PlayerDust.Puff> puffs = new ArrayDeque<>();
    private final MutableBlockPos cell = new MutableBlockPos();

    private PlayerDust() {
    }

    public static PlayerDust getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "player_movement_dust";
    }

    @Override
    public boolean enabled() {
        return Config.particleEffectEnabled("player_jump_dust")
            || Config.particleEffectEnabled("player_landing_dust")
            || Config.particleEffectEnabled("player_movement_dust");
    }

    public static boolean replacesSprintParticles() {
        return Config.particleEffectEnabled("player_movement_dust") && Config.particleEffectEnabled("sprint_particle_tweaks");
    }

    @Override
    protected void clear() {
        this.states.clear();
        this.puffs.clear();
    }

    public void tickPlayer(AbstractClientPlayer var1) {
        if (Particles.clientLevel(var1.level()) != null && !Minecraft.getInstance().isPaused() && this.enabled()) {
            PlayerDust.State var2 = this.states.get(var1.getId());
            boolean var3 = var1.onGround();
            if (var2 == null) {
                var2 = new PlayerDust.State();
                this.states.put(var1.getId(), var2);
                var2.onGround = var3;
            } else {
                boolean var4 = var2.onGround;
                int var5 = var2.airTicks;
                var2.onGround = var3;
                int var6 = var2.airTicks = var3 ? 0 : var5 + 1;
                if (!var1.isRemoved() && !var1.isInvisible()) {
                    if (var1 == Minecraft.getInstance().getCameraEntity()
                        || !(var1.distanceToSqr(Minecraft.getInstance().gameRenderer.mainCamera().position()) > 4096.0)) {
                        boolean var7 = var1.isInWater() || var1.isInLava();
                        double var8 = var1.getY() - var1.yo;
                        if (var4 && !var3 && var8 > 0.08 && !var1.isCrouching() && !var7 && Config.particleEffectEnabled("player_jump_dust")) {
                            this.jump(var1);
                        } else if (var3
                            && !var4
                            && var5 >= 2
                            && !var1.isInWater()
                            && !var1.isCrouching()
                            && Config.particleEffectEnabled("player_landing_dust")) {
                            this.land(var1);
                        }

                        if (var3 && !var7 && !var1.isCrouching() && Config.particleEffectEnabled("player_movement_dust")) {
                            this.move(var1);
                        }
                    }
                }
            }
        }
    }

    public void onEntityRemoved(int var1) {
        this.states.remove(var1);
    }

    private void jump(AbstractClientPlayer var1) {
        double var2 = var1.getBoundingBox().minY + 0.02;
        int var4 = Fx.count(8 + Fx.RANDOM.nextInt(6), Fx.particleSetting());

        for (int var5 = 0; var5 < var4; var5++) {
            PlayerDust.Puff var6 = puff(var1.getX(), var2 + Fx.RANDOM.nextFloat() * 0.04F, var1.getZ());
            float var7 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
            var6.dirX = Mth.cos(var7);
            var6.dirZ = Mth.sin(var7);
            var6.distance = Fx.range(0.45F, 0.8F);
            var6.risePerSecond = Fx.range(0.15F, 0.28F);
            var6.half = Fx.range(0.15F, 0.3F);
            var6.life = Math.max(1, Math.round(Fx.range(0.32F, 0.45F) * 20.0F));
            var6.alpha = 0.85F;
            var6.flipSpeed = 9.0F * Fx.range(0.6F, 1.2F);
            var6.flipOffset = Fx.signed(1.0F);
            this.add(var6);
        }
    }

    private void land(AbstractClientPlayer var1) {
        double var2 = var1.getBoundingBox().minY + 0.02 + 0.15;
        int var4 = Fx.count(10 + Fx.RANDOM.nextInt(7), Fx.particleSetting());

        for (int var5 = 0; var5 < var4; var5++) {
            PlayerDust.Puff var6 = puff(var1.getX(), var2, var1.getZ());
            float var7 = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
            var6.dirX = Mth.cos(var7);
            var6.dirZ = Mth.sin(var7);
            var6.distance = Fx.range(0.8F, 1.0F);
            var6.risePerSecond = Fx.range(0.35F, 0.8F);
            var6.sag = 0.08F;
            var6.half = Math.max(0.01F, Fx.range(0.1F, 0.23F) + Fx.signed(0.05F));
            var6.life = Math.max(1, Math.round(Fx.range(0.28F, 0.4F) * 20.0F));
            var6.alpha = 0.9F;
            var6.flipSpeed = 9.0F * Fx.range(0.7F, 1.3F);
            var6.flipOffset = Fx.signed(1.5F);
            this.add(var6);
        }
    }

    private void move(AbstractClientPlayer var1) {
        double var4 = var1.getX() - var1.xo;
        double var2;
        double var6 = Math.sqrt(var4 * var4 + (var2 = var1.getZ() - var1.zo) * var2);
        if (!(var6 < 0.08)) {
            boolean var8 = var1.isSprinting() && var6 >= 0.16;
            int var9 = Fx.count(var8 ? 3 + Fx.RANDOM.nextInt(3) : Fx.RANDOM.nextInt(2), Fx.particleSetting());
            float var10 = (float)(var4 / var6);
            float var11 = (float)(var2 / var6);
            double var12 = var1.getBoundingBox().minY + 0.05;

            for (int var14 = 0; var14 < var9; var14++) {
                float var15 = (var8 ? 0.35F : 0.25F) + Fx.signed(0.04F);
                float var16 = Fx.signed(var8 ? 0.28F : 0.18F) + Fx.signed(0.04F);
                PlayerDust.Puff var17 = puff(
                    var1.getX() - var10 * var15 - var11 * var16, var12 + Fx.RANDOM.nextFloat() * 0.05F, var1.getZ() - var11 * var15 + var10 * var16
                );
                var17.dirX = -var10;
                var17.dirZ = -var11;
                var17.distance = var8 ? Fx.range(0.8F, 1.5F) : Fx.range(0.35F, 0.9F);
                var17.riseQuad = Fx.range(0.2F, 0.35F);
                var17.half = Fx.range(0.12F, 0.25F);
                var17.life = Math.max(1, Math.round(Fx.range(0.35F, 0.55F) * 20.0F));
                var17.alpha = 0.65F;
                var17.flipSpeed = 9.0F * Fx.range(0.6F, 1.2F);
                var17.flipOffset = Fx.signed(1.0F);
                this.add(var17);
            }
        }
    }

    private static PlayerDust.Puff puff(double var0, double var2, double var4) {
        PlayerDust.Puff var6 = new PlayerDust.Puff();
        var6.x = var0;
        var6.y = var2;
        var6.z = var4;
        var6.row = Fx.RANDOM.nextInt(4);
        return var6;
    }

    private void add(PlayerDust.Puff var1) {
        int var2 = Config.particleLimit(1024, 256);

        while (this.puffs.size() >= var2) {
            this.puffs.pollFirst();
        }

        this.puffs.addLast(var1);
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        this.puffs.removeIf(var0 -> ++var0.age >= var0.life);
    }

    @Override
    protected void render(Frame var1) {
        if (!this.puffs.isEmpty()) {
            VertexConsumer var2 = VCraftRenderTypes.dustParticleConsumer(var1.buffers, TEXTURE);

            for (PlayerDust.Puff var4 : this.puffs) {
                float var9 = var4.age + var1.partialTick;
                float var10 = Math.min(1.0F, var9 / var4.life);
                double var11 = var4.x + var4.dirX * var4.distance * var10;
                double var5;
                double var7;
                if (var1.within(
                    var11,
                    var7 = var4.y + var4.risePerSecond * var9 / 20.0F + var4.riseQuad * var10 * var10 - var4.sag * var10,
                    var5 = var4.z + var4.dirZ * var4.distance * var10,
                    64.0
                )) {
                    int var13 = Mth.clamp(Mth.floor(var4.flipOffset + var4.flipSpeed * var10), 0, 8);
                    int var14 = LightmapUtil.getLightColorIfLoaded(var1.level, this.cell.set(var11, var7, var5));
                    Quads.billboard(
                        var1,
                        var2,
                        var11,
                        var7,
                        var5,
                        var4.half,
                        0.0F,
                        16777215,
                        var4.alpha * (1.0F - var10),
                        var13 / 9.0F,
                        var4.row / 4.0F,
                        (var13 + 1) / 9.0F,
                        (var4.row + 1) / 4.0F,
                        var14
                    );
                }
            }
        }
    }

    private static final class Puff {
        double x;
        double y;
        double z;
        float dirX;
        float dirZ;
        float distance;
        float risePerSecond;
        float riseQuad;
        float sag;
        float half;
        float alpha;
        float flipSpeed;
        float flipOffset;
        int row;
        int age;
        int life;
    }

    private static final class State {
        boolean onGround = true;
        int airTicks;
    }
}
