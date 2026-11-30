package com.vcraft.reborn.client.gui.typing;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Style;

@Environment(EnvType.CLIENT)
final class GlyphTrack {
    private final ArrayList<GlyphTrack.Sprout> sprouts = new ArrayList<>();
    private final ArrayList<GlyphTrack.Ghost> ghosts = new ArrayList<>();
    private String text;
    private long lastEdit;

    boolean sync(String var1, long var2, GlyphTrack.GhostSite var4, boolean var5) {
        this.prune(var2);
        if (this.text == null) {
            this.text = var1;
            return false;
        }

        if (this.text.equals(var1)) {
            return false;
        }

        this.lastEdit = var2;
        if (!var5) {
            this.text = var1;
            this.sprouts.clear();
            this.ghosts.clear();
            return true;
        }

        String var8 = this.text;
        int var9 = var8.length();
        int var10 = var1.length();
        int var11 = Math.min(var9, var10);
        int var7 = 0;

        while (var7 < var11 && var8.charAt(var7) == var1.charAt(var7)) {
            var7++;
        }

        if (var7 > 0 && Character.isHighSurrogate(var8.charAt(var7 - 1))) {
            var7--;
        }

        int var6 = 0;

        while (var6 < var11 - var7 && var8.charAt(var9 - 1 - var6) == var1.charAt(var10 - 1 - var6)) {
            var6++;
        }

        if (var6 > 0 && Character.isLowSurrogate(var8.charAt(var9 - var6))) {
            var6--;
        }

        int var12 = var9 - var6;
        int var13 = var10 - var6;
        int var14 = var10 - var9;

        for (int var15 = this.sprouts.size() - 1; var15 >= 0; var15--) {
            GlyphTrack.Sprout var16 = this.sprouts.get(var15);
            if (var16.from >= var12) {
                var16.from += var14;
                var16.to += var14;
            } else if (var16.to > var7) {
                int var17 = Math.max(var16.from, var12);
                int var18 = var16.to;
                var16.to = Math.min(var16.to, var7);
                if (var18 > var17) {
                    this.sprouts.add(new GlyphTrack.Sprout(var17 + var14, var18 + var14, var16.born));
                }

                if (var16.to <= var16.from) {
                    this.sprouts.remove(var15);
                }
            }
        }

        if (var4 != null && var12 > var7) {
            var4.place(var8, var7, var12, var2, this.ghosts);
        }

        if (var13 > var7) {
            this.sprouts.add(new GlyphTrack.Sprout(var7, var13, var2));
        }

        this.text = var1;
        return true;
    }

    private void prune(long var1) {
        if (!this.sprouts.isEmpty()) {
            this.sprouts.removeIf(var2 -> var1 - var2.born >= 170L);
        }

        if (!this.ghosts.isEmpty()) {
            this.ghosts.removeIf(var2 -> var1 - var2.died >= 125L);
        }
    }

    float growth(int var1, long var2) {
        int var4 = this.sprouts.size();

        for (int var5 = 0; var5 < var4; var5++) {
            GlyphTrack.Sprout var6 = this.sprouts.get(var5);
            if (var1 >= var6.from && var1 < var6.to) {
                return TypingCurves.cubicOut(TypingCurves.progress(var2 - var6.born, 170L));
            }
        }

        return 1.0F;
    }

    boolean growingWithin(int var1, int var2) {
        int var3 = this.sprouts.size();

        for (int var4 = 0; var4 < var3; var4++) {
            GlyphTrack.Sprout var5 = this.sprouts.get(var4);
            if (var5.from < var2 && var5.to > var1) {
                return true;
            }
        }

        return false;
    }

    static float shrink(GlyphTrack.Ghost var0, long var1) {
        return 1.0F - TypingCurves.cubicOut(TypingCurves.progress(var1 - var0.died, 125L));
    }

    boolean busy() {
        return !this.sprouts.isEmpty() || !this.ghosts.isEmpty();
    }

    List<GlyphTrack.Ghost> ghosts() {
        return this.ghosts;
    }

    long lastEdit() {
        return this.lastEdit;
    }

    String text() {
        return this.text;
    }

    void forget() {
        this.text = null;
        this.sprouts.clear();
        this.ghosts.clear();
    }

    static final class Ghost {
        final String glyph;
        final Style style;
        final float x;
        final float y;
        final long died;

        Ghost(String var1, Style var2, float var3, float var4, long var5) {
            this.glyph = var1;
            this.style = var2;
            this.x = var3;
            this.y = var4;
            this.died = var5;
        }
    }

    interface GhostSite {
        void place(String var1, int var2, int var3, long var4, List<GlyphTrack.Ghost> var6);
    }

    static final class Sprout {
        int from;
        int to;
        final long born;

        Sprout(int var1, int var2, long var3) {
            this.from = var1;
            this.to = var2;
            this.born = var3;
        }
    }
}
