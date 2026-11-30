package com.vcraft.reborn.client.particles.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.compat.IrisCompat;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.particles.Enchants;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.FxClock;
import com.vcraft.reborn.client.particles.Particles;
import com.vcraft.reborn.client.particles.WorldEffect;
import com.vcraft.reborn.client.render.FxDraw;
import com.vcraft.reborn.client.render.pipeline.VCraftRenderTypes;
import it.unimi.dsi.fastutil.ints.Int2ByteOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class ChannelingTrident extends WorldEffect {
    private static final ChannelingTrident INSTANCE = new ChannelingTrident();
    private static final Identifier[] FRAMES = new Identifier[6];
    private static final int SPARKS = 12;
    private static final int THROW_WINDOW_TICKS = 20;
    private static final int DECIDE_TICKS = 5;
    private final Int2ObjectOpenHashMap<ChannelingTrident.Thrown> thrown = new Int2ObjectOpenHashMap<>();
    private final Long2ObjectOpenHashMap<ChannelingTrident.Aura> held = new Long2ObjectOpenHashMap<>();
    private final Int2IntOpenHashMap lastHeldTick = new Int2IntOpenHashMap();
    private final Int2ByteOpenHashMap thrownDecision = new Int2ByteOpenHashMap();
    private final Vector3f corner = new Vector3f();
    private boolean heldActive;
    private long heldKey;
    private boolean heldFirstPerson;

    private ChannelingTrident() {
    }

    public static ChannelingTrident getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "channeling_trident";
    }

    @Override
    protected void clear() {
        this.thrown.clear();
        this.held.clear();
        this.lastHeldTick.clear();
        this.thrownDecision.clear();
    }

    public void onLevelChanged() {
        this.clear();
    }

    public void onEntityRemoved(int var1) {
        this.thrown.remove(var1);
        this.thrownDecision.remove(var1);
        this.held.remove(key(var1, InteractionHand.MAIN_HAND));
        this.held.remove(key(var1, InteractionHand.OFF_HAND));
        this.lastHeldTick.remove(var1);
    }

    private static long key(int var0, InteractionHand var1) {
        return (long)var0 << 1 | var1.ordinal();
    }

    public static boolean isChannelingTrident(ItemStack var0) {
        return var0.is(Items.TRIDENT) && Enchants.level(var0, Enchantments.CHANNELING) > 0;
    }

    public void tickThrownTrident(ThrownTrident var1) {
        if (this.enabled() && Particles.clientLevel(var1.level()) != null && !Minecraft.getInstance().isPaused()) {
            int var2 = var1.getId();
            if (!var1.isRemoved() && var1.isAlive() && this.hasChanneling(var1)) {
                ChannelingTrident.Thrown var3 = this.thrown.get(var2);
                if (var3 == null) {
                    var3 = new ChannelingTrident.Thrown();
                    this.thrown.put(var2, var3);
                }

                var3.entity = var1;
                var3.aura.tick();
            } else {
                this.thrown.remove(var2);
            }
        }
    }

    private boolean hasChanneling(ThrownTrident var1) {
        int var2 = var1.getId();
        if (this.thrownDecision.containsKey(var2)) {
            return this.thrownDecision.get(var2) == 1;
        }

        Entity var3 = var1.getOwner();
        if (var3 == null && var1.tickCount <= 5) {
            return false;
        }

        boolean var4 = var1.isFoil()
            && var3 instanceof Player
            && this.lastHeldTick.containsKey(var3.getId())
            && FxClock.ticks() - this.lastHeldTick.get(var3.getId()) <= 20;
        this.thrownDecision.put(var2, (byte)(var4 ? 1 : 0));
        return var4;
    }

    public void tickHeldAuras(AbstractClientPlayer var1) {
        if (this.enabled() && Particles.clientLevel(var1.level()) != null && !Minecraft.getInstance().isPaused()) {
            for (InteractionHand var5 : InteractionHand.values()) {
                long var6 = key(var1.getId(), var5);
                if (var1.isAlive() && isChannelingTrident(var1.getItemInHand(var5))) {
                    ChannelingTrident.Aura var8 = this.held.get(var6);
                    if (var8 == null) {
                        var8 = new ChannelingTrident.Aura();
                        this.held.put(var6, var8);
                    }

                    var8.tick();
                    this.lastHeldTick.put(var1.getId(), FxClock.ticks());
                } else {
                    this.held.remove(var6);
                }
            }
        }
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        ObjectIterator var3 = this.thrown.values().iterator();

        while (var3.hasNext()) {
            ThrownTrident var4 = ((ChannelingTrident.Thrown)var3.next()).entity;
            if (var4 == null || var4.isRemoved() || var4.level() != var2) {
                var3.remove();
            }
        }
    }

    public void beginHeldItemModelAura(AbstractClientPlayer var1, ItemStack var2, ItemDisplayContext var3, boolean var4) {
        boolean var5 = var3 == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || var3 == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        HumanoidArm var6 = var5 ? HumanoidArm.RIGHT : HumanoidArm.LEFT;
        InteractionHand var7 = var6 == var1.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        this.beginHeldItemModelAura(var1.getId(), var7, var2, var4);
    }

    public void beginHeldItemModelAura(int var1, InteractionHand var2, ItemStack var3, boolean var4) {
        this.heldActive = this.enabled() && isChannelingTrident(var3);
        this.heldKey = key(var1, var2);
        this.heldFirstPerson = var4;
    }

    public void endHeldItemModelAura() {
        this.heldActive = false;
    }

    public void submitHeldItemModelAura(PoseStack var1, SubmitNodeCollector var2) {
        if (this.heldActive && !IrisCompat.renderingShadowPass()) {
            ChannelingTrident.Aura var3 = this.held.get(this.heldKey);
            if (var3 != null) {
                float var4 = this.heldFirstPerson ? 0.88F : 0.96F;

                for (int var5 = 0; var5 < FRAMES.length; var5++) {
                    List var6 = visible(var3, var5);
                    if (!var6.isEmpty()) {
                        RenderType var7 = this.heldFirstPerson
                            ? VCraftRenderTypes.additiveParticleNoDepth(FRAMES[var5])
                            : VCraftRenderTypes.additiveParticle(FRAMES[var5]);
                        var2.submitCustomGeometry(var1, var7, (var3x, var4x) -> {
                            for (ChannelingTrident.Spark var6x : var6) {
                                this.emit(var4x, var3x.pose(), var6x, var4);
                            }
                        });
                    }
                }
            }
        }
    }

    private static List<ChannelingTrident.Spark> visible(ChannelingTrident.Aura var0, int var1) {
        ArrayList var2 = new ArrayList();

        for (ChannelingTrident.Spark var6 : var0.sparks) {
            if (var6.visible && var6.frame == var1) {
                ChannelingTrident.Spark var7 = new ChannelingTrident.Spark();
                var7.along = var6.along;
                var7.angle = var6.angle;
                var7.radius = var6.radius;
                var7.edge = var6.edge;
                var7.orientation.set(var6.orientation);
                var2.add(var7);
            }
        }

        return var2;
    }

    @Override
    protected void render(Frame var1) {
        if (!this.thrown.isEmpty()) {
            float var2 = var1.partialTick;

            for (ChannelingTrident.Thrown var4 : this.thrown.values()) {
                ThrownTrident var9 = var4.entity;
                double var10 = Mth.lerp(var2, var9.xo, var9.getX());
                double var5;
                double var7;
                if (var1.within(var10, var7 = Mth.lerp(var2, var9.yo, var9.getY()), var5 = Mth.lerp(var2, var9.zo, var9.getZ()), 96.0)) {
                    Matrix4f var12 = new Matrix4f(var1.pose)
                        .translate((float)(var10 - var1.camPos.x), (float)(var7 - var1.camPos.y), (float)(var5 - var1.camPos.z))
                        .rotateY((var9.getYRot(var2) - 90.0F) * (float) (Math.PI / 180.0))
                        .rotateZ((var9.getXRot(var2) + 90.0F) * (float) (Math.PI / 180.0));

                    for (ChannelingTrident.Spark var16 : var4.aura.sparks) {
                        if (var16.visible) {
                            this.emit(var1.additive(FRAMES[var16.frame]), var12, var16, 1.0F);
                        }
                    }
                }
            }
        }
    }

    private void emit(VertexConsumer var1, Matrix4f var2, ChannelingTrident.Spark var3, float var4) {
        float var5 = Mth.cos(var3.angle) * var3.radius;
        float var6 = var3.along;
        float var7 = Mth.sin(var3.angle) * var3.radius;
        float var8 = var3.edge * var4 * 0.5F;
        this.corner(var1, var2, var3, var5, var6, var7, -var8, -var8, 0.0F, 1.0F);
        this.corner(var1, var2, var3, var5, var6, var7, -var8, var8, 0.0F, 0.0F);
        this.corner(var1, var2, var3, var5, var6, var7, var8, var8, 1.0F, 0.0F);
        this.corner(var1, var2, var3, var5, var6, var7, var8, -var8, 1.0F, 1.0F);
    }

    private void corner(
        VertexConsumer var1, Matrix4f var2, ChannelingTrident.Spark var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10
    ) {
        this.corner.set(var7, var8, 0.0F).rotate(var3.orientation);
        FxDraw.vertex(var1, var2, var4 + this.corner.x, var5 + this.corner.y, var6 + this.corner.z, var9, var10, 1.0F, 1.0F, 1.0F, 1.0F, 15728880);
    }

    static {
        for (int var0 = 0; var0 < FRAMES.length; var0++) {
            FRAMES[var0] = Identifier.fromNamespaceAndPath("visuality", "textures/particle/charge_" + var0 + ".png");
        }
    }

    private static final class Aura {
        final ChannelingTrident.Spark[] sparks = new ChannelingTrident.Spark[12];

        Aura() {
            for (int var1 = 0; var1 < 12; var1++) {
                ChannelingTrident.Spark var2 = new ChannelingTrident.Spark();
                var2.visible = Fx.RANDOM.nextBoolean();
                var2.countdown = 1 + Fx.RANDOM.nextInt(10);
                var2.reroll();
                this.sparks[var1] = var2;
            }
        }

        void tick() {
            for (int var1 = 0; var1 < 2; var1++) {
                for (ChannelingTrident.Spark var5 : this.sparks) {
                    if (--var5.countdown <= 0) {
                        var5.visible = !var5.visible;
                        boolean var6 = var5.visible;
                        if (var5.visible) {
                            var5.countdown = 2 + Fx.RANDOM.nextInt(4);
                            var5.reroll();
                        } else {
                            var5.countdown = 1 + Fx.RANDOM.nextInt(5);
                        }
                    }
                }
            }
        }
    }

    private static final class Spark {
        boolean visible;
        int countdown;
        int frame;
        float along;
        float angle;
        float radius;
        float edge;
        final Quaternionf orientation = new Quaternionf();

        void reroll() {
            this.frame = Fx.RANDOM.nextInt(ChannelingTrident.FRAMES.length);
            this.along = Fx.range(-0.15F, 1.55F);
            this.angle = Fx.RANDOM.nextFloat() * (float) (Math.PI * 2);
            this.radius = Fx.range(0.13F, 0.28F);
            this.edge = Fx.range(0.18F, 0.28F);
            this.orientation
                .identity()
                .rotateXYZ(
                    Fx.RANDOM.nextFloat() * (float) (Math.PI * 2), Fx.RANDOM.nextFloat() * (float) (Math.PI * 2), Fx.RANDOM.nextFloat() * (float) (Math.PI * 2)
                );
        }
    }

    private static final class Thrown {
        ThrownTrident entity;
        final ChannelingTrident.Aura aura = new ChannelingTrident.Aura();
    }
}
