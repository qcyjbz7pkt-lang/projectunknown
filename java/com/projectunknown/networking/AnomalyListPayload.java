package com.projectunknown.networking;

import com.projectunknown.ProjectUnknown;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server to client: every anomaly as JSON, plus how many files failed to load. */
public record AnomalyListPayload(String json, int brokenFiles) implements CustomPacketPayload {
    public static final Type<AnomalyListPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(ProjectUnknown.MOD_ID, "anomaly_list"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AnomalyListPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, AnomalyListPayload::json,
            ByteBufCodecs.VAR_INT, AnomalyListPayload::brokenFiles,
            AnomalyListPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
