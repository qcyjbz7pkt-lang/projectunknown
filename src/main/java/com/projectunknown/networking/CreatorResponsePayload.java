package com.projectunknown.networking;

import com.projectunknown.ProjectUnknown;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server to client: the answer. */
public record CreatorResponsePayload(boolean allowed) implements CustomPacketPayload {
    public static final Type<CreatorResponsePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ProjectUnknown.MOD_ID, "creator_response"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CreatorResponsePayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, CreatorResponsePayload::allowed, CreatorResponsePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
