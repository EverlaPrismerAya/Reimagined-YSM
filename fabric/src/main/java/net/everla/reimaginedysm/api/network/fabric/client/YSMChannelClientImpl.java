package net.everla.reimaginedysm.api.network.fabric.client;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.everla.reimaginedysm.api.network.*;
public final class YSMChannelClientImpl {
    private YSMChannelClientImpl() {}
    public static void init(ResourceLocation id) {
        ClientPlayNetworking.registerGlobalReceiver(new CustomPacketPayload.Type<YsmPayload>(id),(payload,ctx) ->
            YsmProtocol.dispatch(payload.id(),payload.data(),new ClientPacketContext(ctx.client(),ctx.player().connection.getConnection())));
    }
    public static void sendToServer(YsmPayload payload) { ClientPlayNetworking.send(payload); }
}
