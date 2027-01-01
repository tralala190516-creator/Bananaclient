package dev.bananaclient;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BananaClient implements ClientModInitializer {
    public static final String MOD_ID = "bananaclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("Bananaclient loaded. Welcome to the banana gang!");
        ModuleRegistry.registerDefaults();
        ClientKeybinds.register();
    }
}
