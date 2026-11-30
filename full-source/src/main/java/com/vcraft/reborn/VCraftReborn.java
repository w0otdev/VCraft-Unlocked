package com.vcraft.reborn;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class VCraftReborn implements ModInitializer {
    public static final String MOD_ID = "vcraft-reborn";
    public static final Logger LOGGER = LoggerFactory.getLogger("vcraft-reborn");

    @Override
    public void onInitialize() {
        LOGGER.info("Nexora common side loaded");
    }
}
