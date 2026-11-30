package com.vcraft.reborn.client.advancements;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public final class ClickableRegion {
    private String name;
    private int minX;
    private int minY;
    private int maxX;
    private int maxZ;
    private boolean clicked = false;

    private ClickableRegion(String var1, int var2, int var3, int var4, int var5) {
        this.minX = var2;
        this.maxX = var3;
        this.minY = var4;
        this.maxZ = var5;
        this.name = var1;
    }

    public boolean isInside(double var1, double var3) {
        return var1 >= this.minX && var1 <= this.maxX && var3 >= this.minY && var3 <= this.maxZ;
    }

    public void setName(String var1) {
        this.name = var1;
    }

    public void setWidth(int var1) {
        this.maxX = this.minX + var1;
    }

    public void setHeight(int var1) {
        this.maxZ = this.minY + var1;
    }

    public void setOriginX(int var1) {
        this.minX = var1;
    }

    public void setOriginY(int var1) {
        this.minY = var1;
    }

    public void setClicked(boolean var1) {
        this.clicked = var1;
    }

    public boolean isClicked() {
        return this.clicked;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public String toString() {
        return "ClickableRegion{name='"
            + this.name
            + "', minX="
            + this.minX
            + ", minY="
            + this.minY
            + ", maxX="
            + this.maxX
            + ", maxZ="
            + this.maxZ
            + ", clicked="
            + this.clicked
            + "}";
    }

    public static ClickableRegion create(String var0, int var1, int var2, int var3, int var4) {
        return new ClickableRegion(var0, var1, var1 + var3, var2, var2 + var4);
    }

    public static List<ClickableRegion> foundRegions(List<ClickableRegion> var0, double var1, double var3) {
        ArrayList var5 = new ArrayList();

        for (ClickableRegion var7 : var0) {
            if (var7.isInside(var1, var3)) {
                var5.add(var7);
            }
        }

        return var5;
    }

    public static List<ClickableRegion> foundClickedRegions(List<ClickableRegion> var0) {
        ArrayList var1 = new ArrayList();
        if (var0 == null) {
            return var1;
        }

        for (ClickableRegion var3 : var0) {
            if (var3.isClicked()) {
                var1.add(var3);
            }
        }

        return var1;
    }

    public static Optional<ClickableRegion> findRegion(List<ClickableRegion> var0, Predicate<ClickableRegion> var1) {
        for (ClickableRegion var3 : var0) {
            if (var1.test(var3)) {
                return Optional.of(var3);
            }
        }

        return Optional.empty();
    }
}
