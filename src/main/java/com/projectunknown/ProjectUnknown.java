package com.projectunknown;

import com.projectunknown.anomaly.AnomalyManager;
import com.projectunknown.entity.EntityManager;
import com.projectunknown.entity.ModEntities;
import com.projectunknown.networking.ModNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.api.ModInitializer;
import com.projectunknown.registry.ModContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Common entrypoint: runs on both the game client and dedicated servers. */
public class ProjectUnknown implements ModInitializer {
    public static final String MOD_ID = "projectunknown";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModContent.register();
        ModEntities.register();
        ModNetworking.register();
        ServerLifecycleEvents.SERVER_STARTED.register(EntityManager::load);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> EntityManager.clear());
        ServerLifecycleEvents.SERVER_STARTED.register(AnomalyManager::load);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> AnomalyManager.clear());
        ServerTickEvents.END_SERVER_TICK.register(AnomalyManager::tick);
        LOGGER.info("Project: UNKNOWN loaded");
    }
}
