package com.seunome.infinitelibrary;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record OpenPayload() implements CustomPayload {
    public static final Id<OpenPayload> ID = new Id<>(Identifier.of(InfiniteLibrary.MOD_ID, "open"));
    public static final PacketCodec<RegistryByteBuf, OpenPayload> CODEC = PacketCodec.unit(new OpenPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
