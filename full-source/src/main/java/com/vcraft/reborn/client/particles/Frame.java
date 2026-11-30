package com.vcraft.reborn.client.particles;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.render.compat.MultiBufferSource;
import com.vcraft.reborn.client.render.pipeline.VCraftRenderTypes;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class Frame {
    public final ClientLevel level;
    public final Camera camera;
    public final Matrix4f pose;
    public final Vec3 cam;
    public final Vec3 camPos;
    public final Vector3f right = new Vector3f();
    public final Vector3f up = new Vector3f();
    public final float partialTick;
    public final float time;
    public final boolean firstPerson;
    public final MultiBufferSource buffers;

    Frame(ClientLevel var1, Camera var2, Matrix4f var3, float var4, boolean var5, MultiBufferSource var6) {
        this.level = var1;
        this.camera = var2;
        this.pose = var3;
        this.camPos = this.cam = var2.position();
        this.partialTick = var4;
        this.time = FxClock.ticks() + var4;
        this.firstPerson = var5;
        this.buffers = var6;
        this.right.set(var2.leftVector()).mul(-1.0F);
        this.up.set(var2.upVector());
    }

    public boolean within(double var1, double var3, double var5, double var7) {
        return this.cam.distanceToSqr(var1, var3, var5) <= var7 * var7;
    }

    public boolean hiddenInFirstPerson(Entity var1) {
        return this.firstPerson && var1 == this.camera.entity();
    }

    public VertexConsumer additive(Identifier var1) {
        return VCraftRenderTypes.additiveParticleConsumer(this.buffers, var1);
    }

    public VertexConsumer translucent(Identifier var1) {
        return VCraftRenderTypes.translucentParticleConsumer(this.buffers, var1);
    }

    public VertexConsumer dust(Identifier var1) {
        return VCraftRenderTypes.dustParticleConsumer(this.buffers, var1);
    }

    public VertexConsumer additiveNoDepth(Identifier var1) {
        return VCraftRenderTypes.additiveParticleNoDepthConsumer(this.buffers, var1);
    }
}
