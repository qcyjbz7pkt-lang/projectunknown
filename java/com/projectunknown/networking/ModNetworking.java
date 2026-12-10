package com.projectunknown.networking;

import com.projectunknown.anomaly.AnomalyManager;
import com.projectunknown.entity.EntityManager;
import com.projectunknown.event.EventManager;
import com.projectunknown.util.CreatorPermissions;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/** Registers the messages sent between client and server. */
public final class ModNetworking {
    private ModNetworking() {}

    public static void register() {
        PayloadTypeRegistry.playC2S().register(RequestCreatorPayload.TYPE, RequestCreatorPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CreatorResponsePayload.TYPE, CreatorResponsePayload.CODEC);

        PayloadTypeRegistry.playC2S().register(AnomalyActionPayload.TYPE, AnomalyActionPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(AnomalyListPayload.TYPE, AnomalyListPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(AnomalyActionPayload.TYPE, (payload, context) -> {
            // Checked on every request: a modified client could send these at any time.
            if (!CreatorPermissions.isCreator(context.player())) return;
            AnomalyManager.apply(context.player(), payload.action(), payload.id(), payload.value());
            context.responseSender().sendPacket(
                    new AnomalyListPayload(AnomalyManager.toJson(), AnomalyManager.brokenFiles()));
        });

        PayloadTypeRegistry.playC2S().register(EntityActionPayload.TYPE, EntityActionPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(EntityListPayload.TYPE, EntityListPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(EntityActionPayload.TYPE, (payload, context) -> {
            if (!CreatorPermissions.isCreator(context.player())) return;
            EntityManager.apply(context.player(), payload.action(), payload.id(), payload.value());
            context.responseSender().sendPacket(new EntityListPayload(EntityManager.toJson(), 0));
        });

        PayloadTypeRegistry.playC2S().register(EventActionPayload.TYPE, EventActionPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(EventListPayload.TYPE, EventListPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(EventActionPayload.TYPE, (payload, context) -> {
            if (!CreatorPermissions.isCreator(context.player())) return;
            EventManager.apply(context.player(), payload.action(), payload.id(), payload.value());
            context.responseSender().sendPacket(new EventListPayload(EventManager.toJson(), 0));
        });

        ServerPlayNetworking.registerGlobalReceiver(RequestCreatorPayload.TYPE, (payload, context) ->
                context.responseSender().sendPacket(
                        new CreatorResponsePayload(CreatorPermissions.isCreator(context.player()))));
    }
}
