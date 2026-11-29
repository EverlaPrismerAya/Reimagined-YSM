package net.everla.reimaginedysm.api.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record YsmPayload(ResourceLocation id, byte[] data) implements CustomPacketPayload {
    @Override public Type<YsmPayload> type() { return new Type<>(id); }
    public static StreamCodec<RegistryFriendlyByteBuf,YsmPayload> codec(ResourceLocation id) {
        return new StreamCodec<>() {
            @Override public YsmPayload decode(RegistryFriendlyByteBuf buf) {
                if (buf.readableBytes() > FragmentLimits.CLIENTBOUND_SIZE) throw new IllegalArgumentException("YSM payload exceeds limit");
                byte[] bytes = new byte[buf.readableBytes()]; buf.readBytes(bytes);
                return new YsmPayload(id,bytes);
            }
            @Override public void encode(RegistryFriendlyByteBuf buf,YsmPayload payload) { buf.writeBytes(payload.data()); }
        };
    }
}
