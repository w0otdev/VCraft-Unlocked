package com.vcraft.reborn.client.particles;

import com.vcraft.reborn.client.performance.Config;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.chunk.LevelChunk;

@Environment(EnvType.CLIENT)
public abstract class WorldEffect {
    protected abstract String effectId();

    public boolean enabled() {
        Config.get();
        return Config.particleEffectEnabled(this.effectId());
    }

    protected abstract void clear();

    protected void tick(Minecraft var1, ClientLevel var2) {
    }

    protected void render(Frame var1) {
    }

    protected boolean tracksChunks() {
        return false;
    }

    protected void onChunkLoad(ClientLevel var1, LevelChunk var2) {
    }

    protected void onChunkUnload(ClientLevel var1, LevelChunk var2) {
    }
}
