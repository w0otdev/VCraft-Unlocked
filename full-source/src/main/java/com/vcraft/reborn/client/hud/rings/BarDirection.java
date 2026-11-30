package com.vcraft.reborn.client.hud.rings;

public enum BarDirection {
    LEFT_TO_RIGHT,
    RIGHT_TO_LEFT,
    BOTTOM_TO_TOP,
    TOP_TO_BOTTOM;

    public boolean vertical() {
        return this == BOTTOM_TO_TOP || this == TOP_TO_BOTTOM;
    }
}
