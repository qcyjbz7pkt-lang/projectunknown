package com.projectunknown.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.projectunknown.client.gui.ActivityLog;
import com.projectunknown.client.gui.AnomalyCache;
import com.projectunknown.client.gui.CreatorScreen;
import com.projectunknown.client.gui.EntityCache;
import com.projectunknown.client.gui.EventCache;
import com.projectunknown.networking.EventActionPayload;
import com.projectunknown.networking.EventListPayload;
import com.projectunknown.client.render.WatcherRenderer;
import com.projectunknown.entity.ModEntities;
import com.projectunknown.networking.EntityActionPayload;
import com.projectunknown.networking.EntityListPayload;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import com.projectunknown.networking.AnomalyActionPayload;
import com.projectunknown.networking.AnomalyListPayload;
import com.projectunknown.networking.CreatorResponsePayload;
import com.projectunknown.networking.RequestCreatorPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/** Client entrypoint: keybind and screen opening. */
public class ProjectUnknownClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.WATCHER, WatcherRenderer::new);

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("projectunknown", "main"));

        // Default key is U. Players can change it in Options > Controls > Key Binds.
        KeyMapping openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.projectunknown.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_U, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                if (client.player == null) continue;
                if (ClientPlayNetworking.canSend(RequestCreatorPayload.TYPE)) {
                    ClientPlayNetworking.send(new RequestCreatorPayload());
                } else {
                    client.player.displayClientMessage(
                            Component.literal("This server does not have Project: UNKNOWN."), true);
                }
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(CreatorResponsePayload.TYPE, (payload, context) -> {
            if (!payload.allowed()) {
                context.player().displayClientMessage(Component.literal("Access denied."), true);
            } else if (context.client().screen == null) {
                ActivityLog.add("Creator terminal opened");
                context.client().setScreen(new CreatorScreen());
                ClientPlayNetworking.send(new AnomalyActionPayload("list", "", ""));
                ClientPlayNetworking.send(new EntityActionPayload("list", "", ""));
                ClientPlayNetworking.send(new EventActionPayload("list", "", ""));
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(AnomalyListPayload.TYPE, (payload, context) -> {
            AnomalyCache.update(payload.json(), payload.brokenFiles());
            if (context.client().screen instanceof CreatorScreen screen) screen.refresh();
        });

        ClientPlayNetworking.registerGlobalReceiver(EntityListPayload.TYPE, (payload, context) -> {
            EntityCache.update(payload.json());
            if (context.client().screen instanceof CreatorScreen screen) screen.refresh();
        });

        ClientPlayNetworking.registerGlobalReceiver(EventListPayload.TYPE, (payload, context) -> {
            EventCache.update(payload.json());
            if (context.client().screen instanceof CreatorScreen screen) screen.refresh();
        });

        // Don't carry one world's log into another.
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ActivityLog.clear();
            AnomalyCache.clear();
            EntityCache.clear();
            EventCache.clear();
        });
    }
}
