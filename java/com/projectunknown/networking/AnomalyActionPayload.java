package com.projectunknown.networking;

import com.projectunknown.ProjectUnknown;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client to server: change or list anomalies. */
public record AnomalyActionPayload(String action, String id, String value) implements CustomPacketPayload {
    public static final Type<AnomalyActionPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(ProjectUnknown.MOD_ID, "anomaly_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AnomalyActionPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, AnomalyActionPayload::action,
            ByteBufCodecs.STRING_UTF8, AnomalyActionPayload::id,
            ByteBufCodecs.STRING_UTF8, AnomalyActionPayload::value,
            AnomalyActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
