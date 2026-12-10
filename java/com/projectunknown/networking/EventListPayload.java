package com.projectunknown.networking;

import com.projectunknown.ProjectUnknown;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server to client: every event as JSON, plus how many files failed to load. */
public record EventListPayload(String json, int brokenFiles) implements CustomPacketPayload {
    public static final Type<EventListPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(ProjectUnknown.MOD_ID, "event_list"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EventListPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(262144), EventListPayload::json,
            ByteBufCodecs.VAR_INT, EventListPayload::brokenFiles,
            EventListPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
