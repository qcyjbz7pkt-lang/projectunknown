package com.projectunknown.networking;

import com.projectunknown.ProjectUnknown;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client to server: change or list events. */
public record EventActionPayload(String action, String id, String value) implements CustomPacketPayload {
    public static final Type<EventActionPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(ProjectUnknown.MOD_ID, "event_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EventActionPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, EventActionPayload::action,
            ByteBufCodecs.STRING_UTF8, EventActionPayload::id,
            ByteBufCodecs.STRING_UTF8, EventActionPayload::value,
            EventActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
