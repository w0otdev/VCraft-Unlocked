package com.vcraft.reborn.client.advancements;

import com.google.common.collect.Lists;
import com.vcraft.reborn.client.advancements.config.Configuration;
import com.vcraft.reborn.client.advancements.utils.Utils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.advancements.AdvancementNode;
import org.jetbrains.annotations.Nullable;

public class AdvancementTreePositioning {
    private final AdvancementNode node;
    @Nullable
    private final AdvancementTreePositioning parent;
    @Nullable
    private final AdvancementTreePositioning previousSibling;
    private final int childIndex;
    private final List<AdvancementTreePositioning> children = Lists.newArrayList();
    private AdvancementTreePositioning ancestor;
    @Nullable
    private AdvancementTreePositioning thread;
    private int x;
    private float y;
    private float mod;
    private float change;
    private float shift;

    public AdvancementTreePositioning(
        AdvancementNode var1, @Nullable AdvancementTreePositioning var2, @Nullable AdvancementTreePositioning var3, int var4, int var5
    ) {
        if (var1.advancement().display().isEmpty()) {
            throw new IllegalArgumentException("Can't position an invisible advancement!");
        }

        this.node = var1;
        this.parent = var2;
        this.previousSibling = var3;
        this.childIndex = var4;
        this.ancestor = this;
        this.x = var5;
        this.y = -1.0F;
        List var6 = this.getSortedChildren(var1);
        if (Configuration.advancementsOrder == Configuration.AdvancementOrder.CONFIGURED_ORDER && !var6.isEmpty()) {
            Utils.LOGGER.info("Sorting children of: " + var1.holder().id());

            for (int var7 = 0; var7 < var6.size(); var7++) {
                AdvancementNode var8 = (AdvancementNode)var6.get(var7);
                String var9 = var8.holder().id().toString();
                int var10 = Configuration.customAdvancementsOrder.indexOf(var9);
                Utils.LOGGER.info("  [" + var7 + "] " + var9 + " (config position: " + var10 + ")");
            }
        }

        AdvancementTreePositioning var11 = null;

        for (AdvancementNode var13 : var6) {
            var11 = this.addChild(var13, var11);
        }
    }

    private List<AdvancementNode> getSortedChildren(AdvancementNode var1) {
        ArrayList var2 = new ArrayList();
        var1.children().forEach(var2::add);
        if (Configuration.advancementsOrder != Configuration.AdvancementOrder.NONE && var2.size() > 1) {
            switch (Configuration.advancementsOrder) {
                case ALPHABETIC:
                    var2.sort(
                        Comparator.comparing(
                            var0 -> var0.advancement().display().map(var0x -> var0x.title().getString()).orElse(""), String.CASE_INSENSITIVE_ORDER
                        )
                    );
                    break;
                case CONFIGURED_ORDER:
                    var2.sort((var0, var1x) -> {
                        String var2x = var0.holder().id().toString();
                        String var3 = var1x.holder().id().toString();
                        int var4 = Configuration.customAdvancementsOrder.indexOf(var2x);
                        int var5 = Configuration.customAdvancementsOrder.indexOf(var3);
                        if (var4 != -1 && var5 != -1) {
                            return Integer.compare(var4, var5);
                        }

                        if (var4 != -1) {
                            return -1;
                        }

                        if (var5 != -1) {
                            return 1;
                        }

                        String var6 = var0.advancement().display().map(var0x -> var0x.title().getString()).orElse("");
                        String var7 = var1x.advancement().display().map(var0x -> var0x.title().getString()).orElse("");
                        return var6.compareToIgnoreCase(var7);
                    });
            }

            return var2;
        } else {
            return var2;
        }
    }

    @Nullable
    private AdvancementTreePositioning addChild(AdvancementNode var1, @Nullable AdvancementTreePositioning var2) {
        if (var1.advancement().display().isPresent()) {
            var2 = new AdvancementTreePositioning(var1, this, var2, this.children.size() + 1, this.x + 1);
            this.children.add(var2);
        } else {
            for (AdvancementNode var4 : var1.children()) {
                var2 = this.addChild(var4, var2);
            }
        }

        return var2;
    }

    private void firstWalk() {
        if (this.children.isEmpty()) {
            this.y = this.previousSibling != null ? this.previousSibling.y + 1.0F : 0.0F;
        } else {
            AdvancementTreePositioning var1 = null;

            for (AdvancementTreePositioning var3 : this.children) {
                var3.firstWalk();
                var1 = var3.apportion(var1 == null ? var3 : var1);
            }

            this.executeShifts();
            float var4 = (this.children.get(0).y + this.children.get(this.children.size() - 1).y) / 2.0F;
            if (this.previousSibling != null) {
                this.y = this.previousSibling.y + 1.0F;
                this.mod = this.y - var4;
            } else {
                this.y = var4;
            }
        }
    }

    private float secondWalk(float var1, int var2, float var3) {
        this.y += var1;
        this.x = var2;
        if (this.y < var3) {
            var3 = this.y;
        }

        for (AdvancementTreePositioning var5 : this.children) {
            var3 = var5.secondWalk(var1 + this.mod, var2 + 1, var3);
        }

        return var3;
    }

    private void thirdWalk(float var1) {
        this.y += var1;

        for (AdvancementTreePositioning var3 : this.children) {
            var3.thirdWalk(var1);
        }
    }

    private void executeShifts() {
        float var1 = 0.0F;
        float var2 = 0.0F;

        for (int var3 = this.children.size() - 1; var3 >= 0; var3--) {
            AdvancementTreePositioning var4 = this.children.get(var3);
            var4.y += var1;
            var4.mod += var1;
            var1 += var4.shift + (var2 += var4.change);
        }
    }

    @Nullable
    private AdvancementTreePositioning previousOrThread() {
        if (this.thread != null) {
            return this.thread;
        } else {
            return !this.children.isEmpty() ? this.children.get(0) : null;
        }
    }

    @Nullable
    private AdvancementTreePositioning nextOrThread() {
        if (this.thread != null) {
            return this.thread;
        } else {
            return !this.children.isEmpty() ? this.children.get(this.children.size() - 1) : null;
        }
    }

    private AdvancementTreePositioning apportion(AdvancementTreePositioning var1) {
        if (this.previousSibling == null) {
            return var1;
        }

        AdvancementTreePositioning var2 = this;
        AdvancementTreePositioning var3 = this;
        AdvancementTreePositioning var4 = this.previousSibling;
        AdvancementTreePositioning var5 = this.parent.children.get(0);
        float var6 = this.mod;
        float var7 = this.mod;
        float var8 = var4.mod;
        float var9 = var5.mod;

        while (var4.nextOrThread() != null && var2.previousOrThread() != null) {
            var4 = var4.nextOrThread();
            var2 = var2.previousOrThread();
            var5 = var5.previousOrThread();
            var3 = var3.nextOrThread();
            var3.ancestor = this;
            float var10 = var4.y + var8 - (var2.y + var6) + 1.0F;
            if (var10 > 0.0F) {
                var4.getAncestor(this, var1).moveSubtree(this, var10);
                var6 += var10;
                var7 += var10;
            }

            var8 += var4.mod;
            var6 += var2.mod;
            var9 += var5.mod;
            var7 += var3.mod;
        }

        if (var4.nextOrThread() != null && var3.nextOrThread() == null) {
            var3.thread = var4.nextOrThread();
            var3.mod += var8 - var7;
        } else {
            if (var2.previousOrThread() != null && var5.previousOrThread() == null) {
                var5.thread = var2.previousOrThread();
                var5.mod += var6 - var9;
            }

            var1 = this;
        }

        return var1;
    }

    private void moveSubtree(AdvancementTreePositioning var1, float var2) {
        float var3 = var1.childIndex - this.childIndex;
        if (var3 != 0.0F) {
            var1.change -= var2 / var3;
            this.change += var2 / var3;
        }

        var1.shift += var2;
        var1.y += var2;
        var1.mod += var2;
    }

    private AdvancementTreePositioning getAncestor(AdvancementTreePositioning var1, AdvancementTreePositioning var2) {
        return this.ancestor != null && var1.parent.children.contains(this.ancestor) ? this.ancestor : var2;
    }

    private void finalizePosition() {
        this.node.setLocation(this.x, this.y);
        if (!this.children.isEmpty()) {
            for (AdvancementTreePositioning var2 : this.children) {
                var2.finalizePosition();
            }
        }
    }

    public static void run(AdvancementNode var0) {
        if (var0.advancement().display().isEmpty()) {
            throw new IllegalArgumentException("Can't position children of an invisible root!");
        }

        AdvancementTreePositioning var1 = new AdvancementTreePositioning(var0, null, null, 1, 0);
        var1.firstWalk();
        float var2 = var1.secondWalk(0.0F, 0, var1.y);
        if (var2 < 0.0F) {
            var1.thirdWalk(-var2);
        }

        var1.finalizePosition();
    }
}
