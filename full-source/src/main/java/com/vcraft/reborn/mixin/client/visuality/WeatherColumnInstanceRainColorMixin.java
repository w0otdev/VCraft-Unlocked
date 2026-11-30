package com.vcraft.reborn.mixin.client.visuality;

import com.vcraft.reborn.client.visuality.render.RainColumnColorAccess;
import net.minecraft.client.renderer.WeatherEffectRenderer.ColumnInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ColumnInstance.class)
public class WeatherColumnInstanceRainColorMixin implements RainColumnColorAccess {
    @Unique
    private int vcraft$visuality$rainColor = -1;

    @Override
    public int vcraft$visuality$getRainColor() {
        return this.vcraft$visuality$rainColor;
    }

    @Override
    public void vcraft$visuality$setRainColor(int var1) {
        this.vcraft$visuality$rainColor = var1;
    }
}
