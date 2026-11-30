package com.vcraft.reborn.client.motion.slot;

import com.vcraft.reborn.client.motion.Ease;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
final class SlotMotion {
    private static final float BUMP_LOW = 0.65F;
    private static final long BUMP_DOWN_MS = 40L;
    private static final long BUMP_UP_MS = 200L;
    private static final long POP_MS = 670L;
    private static final long GHOST_MS = 350L;
    private long bumpStartMs = -1L;
    private long popStartMs = -1L;
    private long ghostStartMs = -1L;
    private ItemStack ghost = ItemStack.EMPTY;

    void bump(long var1) {
        this.bumpStartMs = var1;
    }

    void cancelBump() {
        this.bumpStartMs = -1L;
    }

    void popIn(long var1) {
        this.popStartMs = var1;
    }

    void ghost(ItemStack var1, long var2) {
        this.ghost = var1.copy();
        this.ghostStartMs = var2;
    }

    void clearGhost() {
        this.ghost = ItemStack.EMPTY;
        this.ghostStartMs = -1L;
    }

    void clear() {
        this.bumpStartMs = -1L;
        this.popStartMs = -1L;
        this.clearGhost();
    }

    boolean active(long var1) {
        return this.bumpScale(var1) != 1.0F || this.popScale(var1) != 1.0F || this.ghostScale(var1) > 0.0F;
    }

    float bumpScale(long var1) {
        if (this.bumpStartMs < 0L) {
            return 1.0F;
        } else {
            long var3 = var1 - this.bumpStartMs;
            if (var3 < 40L) {
                return 1.0F + -0.35000002F * Ease.outQuad((float)var3 / 40.0F);
            } else if ((var3 = var3 - 40L) >= 200L) {
                this.bumpStartMs = -1L;
                return 1.0F;
            } else {
                return 0.65F + 0.35000002F * Ease.outCubic((float)var3 / 200.0F);
            }
        }
    }

    float popScale(long var1) {
        if (this.popStartMs < 0L) {
            return 1.0F;
        } else {
            long var3 = var1 - this.popStartMs;
            if (var3 >= 670L) {
                this.popStartMs = -1L;
                return 1.0F;
            } else {
                return Ease.outElastic((float)var3 / 670.0F);
            }
        }
    }

    float ghostScale(long var1) {
        if (this.ghostStartMs < 0L) {
            return 0.0F;
        } else {
            long var3 = var1 - this.ghostStartMs;
            if (var3 >= 350L) {
                this.clearGhost();
                return 0.0F;
            } else {
                return 1.0F - Ease.outQuart((float)var3 / 350.0F);
            }
        }
    }

    ItemStack ghostStack() {
        return this.ghost;
    }
}
