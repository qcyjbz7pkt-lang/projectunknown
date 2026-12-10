package com.projectunknown.networking;

import com.projectunknown.util.CreatorPermissions;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/** Registers the messages sent between client and server. */
public final class ModNetworking {
    private ModNetworking() {}

    public static void register() {
        PayloadTypeRegistry.playC2S().register(RequestCreatorPayload.TYPE, RequestCreatorPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CreatorResponsePayload.TYPE, CreatorResponsePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(RequestCreatorPayload.TYPE, (payload, context) ->
                context.responseSender().sendPacket(
                        new CreatorResponsePayload(CreatorPermissions.isCreator(context.player()))));
    }
}
