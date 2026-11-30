package com.vcraft.reborn.client.advancements;

import com.vcraft.reborn.client.advancements.utils.Utils;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientAdvancements;

public final class AdvancementTreeRecalculator {
    private AdvancementTreeRecalculator() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static void recalculateAll() {
        Minecraft var0 = Minecraft.getInstance();
        if (var0.player != null && var0.player.connection != null) {
            ClientAdvancements var1 = var0.player.connection.getAdvancements();
            if (var1 != null) {
                Utils.LOGGER.info("Recalculating all advancement tree positions due to configuration change");

                for (AdvancementNode var3 : var1.tree().roots()) {
                    if (var3.advancement().display().isPresent()) {
                        AdvancementTreePositioning.run(var3);
                    }
                }

                Utils.LOGGER.info("Advancement tree positions recalculated");
            }
        }
    }
}
