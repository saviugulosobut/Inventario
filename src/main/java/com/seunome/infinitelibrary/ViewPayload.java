package com.seunome.infinitelibrary;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ViewPayload(int scroll, String query) implements CustomPayload {
    public static final Id<ViewPayload> ID = new Id<>(Identifier.of(InfiniteLibrary.MOD_ID, "view"));
    public static final PacketCodec<RegistryByteBuf, ViewPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, ViewPayload::scroll,
            PacketCodecs.STRING, ViewPayload::query,
            ViewPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
