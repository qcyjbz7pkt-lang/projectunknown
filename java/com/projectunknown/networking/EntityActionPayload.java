package com.projectunknown.networking;

import com.projectunknown.ProjectUnknown;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client to server: change or list entity designs. */
public record EntityActionPayload(String action, String id, String value) implements CustomPacketPayload {
    public static final Type<EntityActionPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(ProjectUnknown.MOD_ID, "entity_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EntityActionPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, EntityActionPayload::action,
            ByteBufCodecs.STRING_UTF8, EntityActionPayload::id,
            ByteBufCodecs.STRING_UTF8, EntityActionPayload::value,
            EntityActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
