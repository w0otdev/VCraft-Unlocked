package com.vcraft.reborn.client.interact;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum Material {
    SOLID(Shape.CUBE, 0.075F, 0.06F, 0.02F, 0.35F, 0.0F, 1.0F, 1.0F, false),
    POWDER(Shape.CUBE, 0.045F, 0.05F, 0.06F, 0.1F, 0.0F, 1.2F, 0.55F, false),
    LEAF(Shape.FLAKE, 0.11F, 0.012F, 0.12F, 0.0F, 0.6F, 0.8F, 0.6F, true),
    PETAL(Shape.FLAKE, 0.07F, 0.016F, 0.1F, 0.0F, 0.9F, 0.8F, 0.7F, true),
    BLADE(Shape.BLADE, 0.13F, 0.03F, 0.08F, 0.0F, 0.4F, 0.7F, 0.7F, true),
    MOSS(Shape.CUBE, 0.065F, 0.07F, 0.05F, 0.05F, 0.0F, 0.9F, 0.7F, true),
    SNOW(Shape.FLAKE, 0.06F, 0.008F, 0.14F, 0.0F, 0.3F, 1.0F, 0.45F, false),
    SHARD(Shape.FLAKE, 0.09F, 0.055F, 0.02F, 0.25F, 1.2F, 0.9F, 0.9F, false),
    METAL(Shape.CUBE, 0.06F, 0.08F, 0.015F, 0.45F, 0.0F, 0.7F, 0.9F, false),
    REDSTONE(Shape.GLOW, 0.05F, 0.004F, 0.08F, 0.0F, 0.0F, 0.6F, 0.4F, false),
    NONE(Shape.CUBE, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, false);

    public final Shape shape;
    public final float size;
    public final float gravity;
    public final float drag;
    public final float bounce;
    public final float spin;
    public final float amount;
    public final float speed;
    public final boolean tinted;

    Material(
        Shape nullxx,
        float nullxxx,
        float nullxxxx,
        float nullxxxxx,
        float nullxxxxxx,
        float nullxxxxxxx,
        float nullxxxxxxxx,
        float nullxxxxxxxxx,
        boolean nullxxxxxxxxxx
    ) {
        this.shape = nullxx;
        this.size = nullxxx;
        this.gravity = nullxxxx;
        this.drag = nullxxxxx;
        this.bounce = nullxxxxxx;
        this.spin = nullxxxxxxx;
        this.amount = nullxxxxxxxx;
        this.speed = nullxxxxxxxxx;
        this.tinted = nullxxxxxxxxxx;
    }

    public boolean rustles() {
        return this == LEAF || this == PETAL || this == BLADE || this == SNOW;
    }
}
