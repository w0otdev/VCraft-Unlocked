package com.vcraft.reborn.client.motion.slot;

import com.vcraft.reborn.client.motion.Ease;
import com.vcraft.reborn.client.motion.MotionClock;
import com.vcraft.reborn.client.performance.Config;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.player.Player;

@Environment(EnvType.CLIENT)
public final class OffhandSlide {
    private static final OffhandSlide INSTANCE = new OffhandSlide();
    private static final float HIDDEN_OFFSET = 52.0F;
    private static final long SHOW_MS = 700L;
    private static final long HIDE_MS = 450L;
    private OffhandSlide.State state = OffhandSlide.State.HIDDEN;
    private float offset = 52.0F;
    private float from;
    private long startMs;
    private UUID playerId;

    private OffhandSlide() {
    }

    public static OffhandSlide getInstance() {
        return INSTANCE;
    }

    public void beginFrame(Player var1) {
        boolean var2 = !var1.getOffhandItem().isEmpty();
        if (Config.hotbarSlotAnimationEnabled() && var1.getUUID().equals(this.playerId)) {
            long var4 = MotionClock.now();
            if (!var2 || this.state != OffhandSlide.State.HIDDEN && this.state != OffhandSlide.State.HIDING) {
                if (!var2 && (this.state == OffhandSlide.State.VISIBLE || this.state == OffhandSlide.State.SHOWING)) {
                    this.from = this.offset;
                    this.startMs = var4;
                    this.state = OffhandSlide.State.HIDING;
                }
            } else {
                this.from = this.offset;
                this.startMs = var4;
                this.state = OffhandSlide.State.SHOWING;
            }

            if (this.state == OffhandSlide.State.SHOWING) {
                float var6 = (float)(var4 - this.startMs) / 700.0F;
                if (var6 >= 1.0F) {
                    this.state = OffhandSlide.State.VISIBLE;
                    this.offset = 0.0F;
                } else {
                    this.offset = this.from * (1.0F - Ease.outCirc(var6));
                }
            } else if (this.state == OffhandSlide.State.HIDING) {
                float var7 = (float)(var4 - this.startMs) / 450.0F;
                if (var7 >= 1.0F) {
                    this.state = OffhandSlide.State.HIDDEN;
                    this.offset = 52.0F;
                } else {
                    this.offset = this.from + (52.0F - this.from) * Ease.inQuad(var7);
                }
            }
        } else {
            this.playerId = var1.getUUID();
            this.state = var2 ? OffhandSlide.State.VISIBLE : OffhandSlide.State.HIDDEN;
            this.offset = var2 ? 0.0F : 52.0F;
        }
    }

    public float getYOffset() {
        return this.offset;
    }

    public boolean shouldRender() {
        return this.state != OffhandSlide.State.HIDDEN;
    }

    private enum State {
        HIDDEN,
        SHOWING,
        VISIBLE,
        HIDING;
    }
}
