package com.vcraft.reborn.client.advancements;

import com.vcraft.reborn.client.advancements.config.Configuration;
import java.lang.reflect.Field;

public enum TabPlacement {
    ABOVE(26, 26, 5, 5),
    BELOW(26, 26, 5, 5);

    private final int width;
    private final int height;
    private final int topMargin;
    private final int leftMargin;

    TabPlacement(int nullxx, int nullxxx, int nullxxxx, int nullxxxxx) {
        this.width = nullxx;
        this.height = nullxxx;
        this.topMargin = nullxxxx;
        this.leftMargin = nullxxxxx;
    }

    public int getTabLimit() {
        return this.getDynamicLimit();
    }

    private int getDynamicLimit() {
        String var1 = this.name().toLowerCase() + "WidgetLimit";

        try {
            Field var2 = Configuration.class.getField(var1);
            return (Integer)var2.get(Configuration.class);
        } catch (Exception var3) {
            var3.printStackTrace();
            return 14;
        }
    }

    public int getTabX(int var1) {
        switch (this) {
            case ABOVE:
                return (this.width + 2) * var1;
            case BELOW:
                if (Configuration.aboveWidgetLimit <= var1) {
                    return (this.width + 2) * (var1 - Configuration.aboveWidgetLimit);
                }

                return (this.width + 2) * var1;
            default:
                throw new UnsupportedOperationException("Don't know what this tab type is!" + this);
        }
    }

    public int getTabY(int var1) {
        switch (this) {
            case ABOVE:
                return -this.height + 4;
            case BELOW:
                return -4;
            default:
                throw new UnsupportedOperationException("Don't know what this tab type is!" + this);
        }
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public int getTopMargin() {
        return this.topMargin;
    }

    public int getLeftMargin() {
        return this.leftMargin;
    }
}
