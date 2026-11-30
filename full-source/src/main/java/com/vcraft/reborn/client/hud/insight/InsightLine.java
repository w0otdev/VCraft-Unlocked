package com.vcraft.reborn.client.hud.insight;

import java.util.List;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

public sealed interface InsightLine permits InsightLine.Text, InsightLine.Icons, InsightLine.Items, InsightLine.Meter {
    int TEXT_HEIGHT = 8;
    int ICON_ROW_HEIGHT = 9;
    int ITEM_ROW_HEIGHT = 17;
    int METER_HEIGHT = 9;

    int height();

    int width();

    String signature();

    static String signatureOf(FormattedCharSequence var0) {
        StringBuilder var1 = new StringBuilder();
        Style[] var2 = new Style[]{null};
        var0.accept(
            (var2x, var3, var4) -> {
                if (var3 != var2[0]) {
                    TextColor var5 = var3.getColor();
                    var1.append('\u0000')
                        .append(var5 == null ? -1 : var5.getValue())
                        .append((char)(var3.isItalic() ? 'i' : '-'))
                        .append((char)(var3.isBold() ? 'b' : '-'));
                    var2[0] = var3;
                }

                var1.appendCodePoint(var4);
                return true;
            }
        );
        return var1.toString();
    }

    record Icon(Identifier background, Identifier fill, int gapBefore) {
    }

    record Icons(List<InsightLine.Icon> icons) implements InsightLine {
        public static final int STEP = 8;
        public static final int SIZE = 9;

        @Override
        public int height() {
            return 9;
        }

        @Override
        public int width() {
            if (this.icons.isEmpty()) {
                return 0;
            }

            int var1 = 9;

            for (int var2 = 1; var2 < this.icons.size(); var2++) {
                var1 += 8 + this.icons.get(var2).gapBefore();
            }

            return var1;
        }

        @Override
        public String signature() {
            StringBuilder var1 = new StringBuilder("I:");

            for (InsightLine.Icon var3 : this.icons) {
                var1.append(var3.background()).append('/').append(var3.fill()).append('/').append(var3.gapBefore()).append(';');
            }

            return var1.toString();
        }
    }

    record Items(List<ItemStack> stacks, List<Integer> counts) implements InsightLine {
        public static final int CELL = 17;

        @Override
        public int height() {
            return 17;
        }

        @Override
        public int width() {
            return this.stacks.isEmpty() ? 0 : this.stacks.size() * 17 - 1;
        }

        @Override
        public String signature() {
            StringBuilder var1 = new StringBuilder("G:");

            for (int var2 = 0; var2 < this.stacks.size(); var2++) {
                var1.append(this.stacks.get(var2).getItem()).append('x').append(this.counts.get(var2)).append(';');
            }

            return var1.toString();
        }
    }

    record Meter(InsightLine.Meter.Kind kind, float fraction, int color, FormattedCharSequence label, int labelWidth, String signature) implements InsightLine {
        public static final int BAR_WIDTH = 48;
        public static final int GAP = 4;

        @Override
        public int height() {
            return 9;
        }

        @Override
        public int width() {
            return 48 + (this.labelWidth > 0 ? 4 + this.labelWidth : 0);
        }

        public enum Kind {
            DURABILITY,
            COOLDOWN;
        }
    }

    record Text(FormattedCharSequence text, int width, String signature) implements InsightLine {
        public static InsightLine.Text of(FormattedCharSequence var0, int var1) {
            return new InsightLine.Text(var0, var1, "T:" + InsightLine.signatureOf(var0));
        }

        @Override
        public int height() {
            return 8;
        }
    }
}
