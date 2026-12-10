package com.projectunknown;

import com.projectunknown.networking.ModNetworking;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Common entrypoint: runs on both the game client and dedicated servers. */
public class ProjectUnknown implements ModInitializer {
    public static final String MOD_ID = "projectunknown";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModNetworking.register();
        LOGGER.info("Project: UNKNOWN loaded");
    }
}
