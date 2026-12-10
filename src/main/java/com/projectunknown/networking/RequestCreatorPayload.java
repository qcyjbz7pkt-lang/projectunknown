package com.projectunknown.networking;

import com.projectunknown.ProjectUnknown;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client to server: "may I open the creator terminal?" */
public record RequestCreatorPayload() implements CustomPacketPayload {
    public static final Type<RequestCreatorPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ProjectUnknown.MOD_ID, "request_creator"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestCreatorPayload> CODEC =
            StreamCodec.unit(new RequestCreatorPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
