package com.vcraft.reborn.client.particles.entity;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.motion.Ease;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.FxClock;
import com.vcraft.reborn.client.particles.Particles;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

@Environment(EnvType.CLIENT)
public final class JumpBoost extends WorldEffect {
    private static final JumpBoost INSTANCE = new JumpBoost();
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/jumpring.png");
    private static final int FRAMES = 10;
    private static final int LAST_FRAME = 9;
    private static final float LIFE = 13.0F;
    private static final int JUMP_KEY_TICKS = 4;
    private final Int2ObjectOpenHashMap<JumpBoost.State> states = new Int2ObjectOpenHashMap<>();
    private final List<JumpBoost.Ring> rings = new ArrayList<>();
    private int lastJumpKeyTick = -1073741824;

    private JumpBoost() {
    }

    public static JumpBoost getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "jump_boost";
    }

    @Override
    protected void clear() {
        this.rings.clear();
    }

    public void onEntityRemoved(int var1) {
        this.states.remove(var1);
    }

    public void onLevelChanged() {
        this.states.clear();
        this.rings.clear();
    }

    public void tickPlayer(AbstractClientPlayer var1) {
        Minecraft var3 = Minecraft.getInstance();
        if (this.enabled() && Particles.clientLevel(var1.level()) != null && !var3.isPaused()) {
            boolean var4 = var1 == var3.player;
            if (var4 && var3.options.keyJump.isDown()) {
                this.lastJumpKeyTick = FxClock.ticks();
            }

            JumpBoost.State var2;
            if ((var2 = this.states.get(var1.getId())) == null) {
                var2 = new JumpBoost.State();
                this.states.put(var1.getId(), var2);
                var2.onGround = var1.onGround();
                var2.y = var1.getY();
            } else {
                boolean var6 = var2.onGround && !var1.onGround() && (var1.getDeltaMovement().y > 0.0 || var1.getY() - var2.y > 0.02);
                var2.onGround = var1.onGround();
                var2.y = var1.getY();
                if (var6) {
                    MobEffectInstance var7 = var1.getEffect(MobEffects.JUMP_BOOST);
                    if (var7 != null && !var1.getAbilities().flying && !var1.isSpectator() && !var1.isInvisible()) {
                        if (var4 ? FxClock.ticks() - this.lastJumpKeyTick <= 4 : var1.hurtTime <= 0) {
                            JumpBoost.Ring var8 = new JumpBoost.Ring();
                            var8.x = var1.getX();
                            var8.y = var1.getY() + 0.05;
                            var8.z = var1.getZ();
                            var8.maxHalf = 1.0F + 0.18F * (var7.getAmplifier() + 1);
                            this.rings.add(var8);
                        }
                    }
                }
            }
        }
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        this.rings.removeIf(var0 -> {
            var0.age++;
            return var0.age >= 13.0F;
        });
    }

    @Override
    protected void render(Frame var1) {
        if (!this.rings.isEmpty()) {
            VertexConsumer var2 = var1.additive(TEXTURE);

            for (JumpBoost.Ring var4 : this.rings) {
                float var5;
                int var6;
                if (var1.within(var4.x, var4.y, var4.z, 220.0) && (var6 = (int)((var5 = (var4.age + var1.partialTick) / 13.0F) * 15.0F)) < 9) {
                    float var7 = Ease.outCirc(var5) * var4.maxHalf;
                    Quads.flat(var1, var2, var4.x, var4.y, var4.z, var7, 0.0F, 16777215, 1.0F, 0.0F, var6 / 10.0F, 1.0F, (var6 + 1) / 10.0F, 15728880);
                }
            }
        }
    }

    private static final class Ring {
        double x;
        double y;
        double z;
        float maxHalf;
        int age;
    }

    private static final class State {
        boolean onGround = true;
        double y;
    }
}
