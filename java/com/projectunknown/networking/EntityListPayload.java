package com.projectunknown.networking;

import com.projectunknown.ProjectUnknown;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server to client: every entity design as JSON, plus how many files failed to load. */
public record EntityListPayload(String json, int brokenFiles) implements CustomPacketPayload {
    public static final Type<EntityListPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(ProjectUnknown.MOD_ID, "entity_list"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EntityListPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, EntityListPayload::json,
            ByteBufCodecs.VAR_INT, EntityListPayload::brokenFiles,
            EntityListPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
