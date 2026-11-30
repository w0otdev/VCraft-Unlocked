package com.vcraft.reborn.client.performance.ui;

public record ScreenLayout(int screenWidth, int screenHeight) {
    public static final int TOP = 28;
    public static final int CONTENT_WIDTH = 780;
    public static final int HEADER_HEIGHT = 34;
    public static final int ROW_HEIGHT = 40;
    public static final int ROW_GAP = 5;
    public static final int CARD_PAD = 10;
    public static final int SIDEBAR_NAV_HEIGHT = 18;

    public int contentWidth() {
        return Math.min(780, Math.max(300, this.screenWidth - 24));
    }

    public int contentX() {
        return (this.screenWidth - this.contentWidth()) / 2;
    }

    public int sidebarWidth() {
        int var1 = Math.max(112, Math.min(150, this.contentWidth() / 4));
        return Math.min(var1, Math.max(100, this.contentWidth() - 260));
    }

    public int rightX() {
        return this.contentX() + this.sidebarWidth();
    }

    public int rightWidth() {
        return this.contentWidth() - this.sidebarWidth();
    }

    public int rowsStartY() {
        return 70;
    }

    public int rowX() {
        return this.rightX() + 12;
    }

    public int rowWidth() {
        return this.rightWidth() - 24;
    }

    public int panelBottom() {
        return Math.max(238, this.screenHeight - 24);
    }

    public int optionButtonWidth() {
        return Math.max(86, Math.min(116, this.rightWidth() / 4));
    }
}
