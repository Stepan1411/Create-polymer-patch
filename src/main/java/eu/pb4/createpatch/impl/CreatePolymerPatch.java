package eu.pb4.createpatch.impl;

import eu.pb4.createpatch.impl.poly.PolymerSetup;
import eu.pb4.polymer.core.api.utils.PolymerUtils;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CreatePolymerPatch implements ModInitializer {
    public static final String MOD_ID = "create-polymer-patch";
    public static final Logger LOGGER = LoggerFactory.getLogger("create-polymer-patch");
    public static MinecraftServer server;

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Polymer Patch for Create...");

        ServerLifecycleEvents.SERVER_STARTING.register(server1 -> {
            server = server1;
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server1 -> server = null);

        // Setup Polymer compatibility for Create
        PolymerSetup.setup();

        LOGGER.info("Polymer Patch for Create initialized!");
    }
}
