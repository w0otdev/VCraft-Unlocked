package com.vcraft.reborn.client.hud.widget;

import java.util.Locale;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

@Environment(EnvType.CLIENT)
public final class BiomeWidget extends TextPillWidget {
    private String cached = "Biome: Plains";

    public BiomeWidget() {
        super("biome", "Biome");
        this.fallbackLayout(0.01F, 0.35F, true, false);
    }

    @Override
    public void tick() {
        Minecraft var1 = mc();
        if (var1.level != null && var1.player != null) {
            Optional var2 = var1.level.getBiome(var1.player.blockPosition()).unwrapKey();
            this.cached = "Biome: " + var2.<String>map(var0 -> displayName(((ResourceKey)var0).identifier())).orElse("Unknown");
        } else {
            this.cached = "Biome: Plains";
        }
    }

    static String displayName(Identifier var0) {
        String var1 = prettify(var0.getPath());
        if (!"minecraft".equals(var0.getNamespace())) {
            var1 = var0.getNamespace().toUpperCase(Locale.ROOT) + ": " + var1;
        }

        return String.valueOf(var1);
    }

    static String prettify(String var0) {
        StringBuilder var1 = new StringBuilder(var0.length());

        for (String var5 : var0.replace('_', ' ').replace('-', ' ').split(" ")) {
            if (!var5.isEmpty()) {
                if (var1.length() > 0) {
                    var1.append(' ');
                }

                var1.append(var5.substring(0, 1).toUpperCase(Locale.ROOT)).append(var5.substring(1).toLowerCase(Locale.ROOT));
            }
        }

        return var1.toString().trim();
    }

    @Override
    protected String text() {
        return this.cached;
    }
}
