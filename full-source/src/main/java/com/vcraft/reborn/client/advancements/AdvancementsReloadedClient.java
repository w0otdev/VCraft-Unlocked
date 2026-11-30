package com.vcraft.reborn.client.advancements;

import com.vcraft.reborn.client.advancements.utils.Utils;
import net.fabricmc.api.ClientModInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AdvancementsReloadedClient implements ClientModInitializer {
    public final Logger logger = LogManager.getLogger("advancements_reloaded");

    @Override
    public void onInitializeClient() {
        this.logger.info("[Advancements Reloaded] Loading...");
        Utils.modVersion("vcraft-reborn");
        AdvancementChatFallback.register();
        this.logger.info("[Advancements Reloaded] All done!");
    }
}
