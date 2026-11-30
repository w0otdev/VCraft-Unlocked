package com.vcraft.reborn.client.hud.mask;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;

@Environment(EnvType.CLIENT)
public final class BossBarRenderState {
    private BossBarRenderState() {
    }

    public record Lingering(
        UUID id, Component name, BossBarColor color, BossBarOverlay overlay, long removedAtMs, float removedProgress, boolean animateProgressToZero
    ) {
    }

    public record Snapshot(UUID id, Component name, BossBarColor color, BossBarOverlay overlay, float progress) {
    }
}
