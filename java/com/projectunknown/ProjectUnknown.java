package com.projectunknown;

import com.projectunknown.anomaly.AnomalyManager;
import com.projectunknown.entity.EntityManager;
import com.projectunknown.entity.ModEntities;
import com.projectunknown.event.EventManager;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
        ServerLifecycleEvents.SERVER_STARTED.register(EventManager::load);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> EventManager.clear());
        ServerTickEvents.END_SERVER_TICK.register(EventManager::tick);
        // PASS lets the normal block or item behaviour carry on.
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (player instanceof ServerPlayer p && hand == InteractionHand.MAIN_HAND && !p.isSpectator()) {
                EventManager.onUseBlock(p, hit.getBlockPos());
            }
            return InteractionResult.PASS;
        });
        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (player instanceof ServerPlayer p && !p.isSpectator()) {
                EventManager.onUseItem(p, p.getItemInHand(hand));
            }
            return InteractionResult.PASS;
        });
        ServerLifecycleEvents.SERVER_STARTED.register(EntityManager::load);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> EntityManager.clear());
        ServerLifecycleEvents.SERVER_STARTED.register(AnomalyManager::load);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> AnomalyManager.clear());
        ServerTickEvents.END_SERVER_TICK.register(AnomalyManager::tick);
        LOGGER.info("Project: UNKNOWN loaded");
    }
}
