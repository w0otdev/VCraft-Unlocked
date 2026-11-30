package com.vcraft.reborn.client.gui.typing;

import com.vcraft.reborn.client.gui.scroll.FieldScroll;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Style;

@Environment(EnvType.CLIENT)
public final class FieldState {
    final GlyphTrack glyphs = new GlyphTrack();
    final FieldScroll view = new FieldScroll();
    final CaretTween caret = new CaretTween();
    boolean painted;
    float shownView;
    int shownTextX;
    int shownInner;
    Style[] lastStyles;
    int lastStylesFrom;
    boolean wasFocused;
    long blinkPhaseStart;
    float lastCaretTextX;
    String measuredText;
    int measuredWidth;
    boolean masked;
    boolean wasAllSelected;
    long sweepStart;
    float sweepFrom;

    public boolean painted() {
        return this.painted;
    }

    public FieldScroll view() {
        return this.view;
    }

    public float shownView() {
        return this.shownView;
    }

    public int shownTextX() {
        return this.shownTextX;
    }

    public String drawnText(String var1) {
        return this.masked && this.measuredText != null && this.measuredText.length() == var1.length() ? this.measuredText : var1;
    }

    void lostPainter() {
        this.painted = false;
        this.glyphs.forget();
        this.caret.reset();
        this.view.reset();
        this.wasFocused = false;
        this.lastStyles = null;
    }
}
