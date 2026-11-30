package com.vcraft.reborn.client.performance.config;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

public record OptionEntry(
    String title,
    Supplier<String> summary,
    Supplier<String> buttonLabel,
    Runnable action,
    BooleanSupplier highlighted,
    BooleanSupplier buttonEnabled,
    OptionEntry.ControlType controlType,
    OptionEntry.KeybindTarget keybindTarget,
    BooleanSupplier toggleState,
    DoubleSupplier sliderValue,
    DoubleConsumer sliderAction
) {
    private static final BooleanSupplier NEVER = () -> false;
    private static final BooleanSupplier ALWAYS = () -> true;
    private static final DoubleSupplier NO_VALUE = () -> 0.0;
    private static final DoubleConsumer NO_SLIDE = var0 -> {};

    public static OptionEntry action(String var0, Supplier<String> var1, Supplier<String> var2, Runnable var3, BooleanSupplier var4, BooleanSupplier var5) {
        return new OptionEntry(var0, var1, var2, var3, var4, var5, OptionEntry.ControlType.ACTION, OptionEntry.KeybindTarget.NONE, NEVER, NO_VALUE, NO_SLIDE);
    }

    public static OptionEntry keybind(String var0, Supplier<String> var1, Supplier<String> var2, OptionEntry.KeybindTarget var3) {
        return new OptionEntry(var0, var1, var2, () -> {}, NEVER, ALWAYS, OptionEntry.ControlType.ACTION, var3, NEVER, NO_VALUE, NO_SLIDE);
    }

    public static OptionEntry toggle(String var0, Supplier<String> var1, Runnable var2, BooleanSupplier var3, BooleanSupplier var4, BooleanSupplier var5) {
        return new OptionEntry(
            var0,
            var1,
            () -> var5.getAsBoolean() ? "On" : "Off",
            var2,
            var3,
            var4,
            OptionEntry.ControlType.TOGGLE,
            OptionEntry.KeybindTarget.NONE,
            var5,
            NO_VALUE,
            NO_SLIDE
        );
    }

    public static OptionEntry slider(
        String var0, Supplier<String> var1, Supplier<String> var2, BooleanSupplier var3, BooleanSupplier var4, DoubleSupplier var5, DoubleConsumer var6
    ) {
        return new OptionEntry(var0, var1, var2, () -> {}, var3, var4, OptionEntry.ControlType.SLIDER, OptionEntry.KeybindTarget.NONE, NEVER, var5, var6);
    }

    public boolean isKeybind() {
        return this.keybindTarget != OptionEntry.KeybindTarget.NONE;
    }

    public enum ControlType {
        ACTION,
        TOGGLE,
        SLIDER;
    }

    public enum KeybindTarget {
        NONE,
        OPEN_CONFIG,
        OPEN_HUD_EDITOR;
    }
}
