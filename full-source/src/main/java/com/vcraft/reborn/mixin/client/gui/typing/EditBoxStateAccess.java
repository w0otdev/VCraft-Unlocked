package com.vcraft.reborn.mixin.client.gui.typing;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.IMEPreeditOverlay;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Environment(EnvType.CLIENT)
@Mixin(EditBox.class)
public interface EditBoxStateAccess {
    @Accessor("SPRITES")
    static WidgetSprites vcraft$sprites() {
        throw new AssertionError();
    }

    @Accessor("font")
    Font vcraft$font();

    @Accessor("value")
    String vcraft$value();

    @Accessor("maxLength")
    int vcraft$maxLength();

    @Accessor("isEditable")
    boolean vcraft$editable();

    @Accessor("centered")
    boolean vcraft$centered();

    @Accessor("textShadow")
    boolean vcraft$textShadow();

    @Accessor("invertHighlightedTextColor")
    boolean vcraft$invertHighlight();

    @Accessor("displayPos")
    int vcraft$displayPos();

    @Accessor("cursorPos")
    int vcraft$cursorPos();

    @Accessor("highlightPos")
    int vcraft$highlightPos();

    @Accessor("textColor")
    int vcraft$textColor();

    @Accessor("textColorUneditable")
    int vcraft$textColorUneditable();

    @Accessor("suggestion")
    String vcraft$suggestion();

    @Accessor("hint")
    Component vcraft$hint();

    @Accessor("preeditOverlay")
    IMEPreeditOverlay vcraft$preeditOverlay();

    @Accessor("focusedTime")
    long vcraft$focusedTime();

    @Accessor("textX")
    int vcraft$textX();

    @Accessor("textY")
    int vcraft$textY();

    @Invoker("applyFormat")
    FormattedCharSequence vcraft$applyFormat(String var1, int var2);
}
