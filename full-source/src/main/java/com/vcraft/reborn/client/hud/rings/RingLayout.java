package com.vcraft.reborn.client.hud.rings;

public final class RingLayout {
    public boolean enabled = true;
    public RingStyle style = RingStyle.RING;
    public float ringCenterX;
    public float ringCenterY;
    public float ringRadius;
    public float ringThickness = 1.5F;
    public BarDirection direction = BarDirection.LEFT_TO_RIGHT;
    public boolean anchorFarEdge = true;
    public float thickness = 1.0F;
    public float sidePadding;
    public float alongShift;
    public float edgeOffset;

    public RingLayout copy() {
        RingLayout var1 = new RingLayout();
        var1.enabled = this.enabled;
        var1.style = this.style;
        var1.ringCenterX = this.ringCenterX;
        var1.ringCenterY = this.ringCenterY;
        var1.ringRadius = this.ringRadius;
        var1.ringThickness = this.ringThickness;
        var1.direction = this.direction;
        var1.anchorFarEdge = this.anchorFarEdge;
        var1.thickness = this.thickness;
        var1.sidePadding = this.sidePadding;
        var1.alongShift = this.alongShift;
        var1.edgeOffset = this.edgeOffset;
        return var1;
    }

    public static RingLayout hudDefaults() {
        RingLayout var0 = new RingLayout();
        var0.ringCenterX = 12.0F;
        var0.ringCenterY = 12.0F;
        var0.ringRadius = 11.5F;
        var0.ringThickness = 1.5F;
        var0.sidePadding = 3.0F;
        var0.edgeOffset = 2.0F;
        return var0;
    }

    public static RingLayout inventoryDefaults() {
        RingLayout var0 = new RingLayout();
        var0.ringCenterX = 16.0F;
        var0.ringCenterY = 16.0F;
        var0.ringRadius = 12.5F;
        var0.ringThickness = 1.5F;
        var0.sidePadding = 4.0F;
        var0.edgeOffset = 3.0F;
        return var0;
    }
}
