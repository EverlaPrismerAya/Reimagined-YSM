package net.everla.reimaginedysm.api.network.neoforge;
import net.everla.reimaginedysm.api.network.*;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.network.message.C2SModelSyncPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import java.util.*;
import java.util.function.*;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
public final class YSMChannelImpl {
    private YSMChannelImpl() {}
    public static <T> void register(int id,Class<T> type,BiConsumer<T,FriendlyByteBuf> encoder,Function<FriendlyByteBuf,T> decoder,BiConsumer<T,PacketContext> handler,PacketDirection direction) {
        YsmProtocol.register(id,type,encoder,decoder,handler,direction);
    }
    public static void sendToServer(Object packet) {
        if (NetworkHandler.isOfficialServer() && !YsmProtocol.isOfficial(packet)) return;
        YsmPayload payload = outbound(packet);
        List<YsmPayload> parts = packet instanceof C2SModelSyncPayload && NetworkHandler.serverSupportsModelSyncFragments()
                ? YsmProtocol.split(payload,true) : List.of(payload);
        for (YsmPayload part : parts) PacketDistributor.sendToServer(part);
    }
    private static YsmPayload outbound(Object packet) {
        return YsmProtocol.encode(NetworkHandler.isOfficialServer() ? NetworkHandler.OFFICIAL_CHANNEL_ID : NetworkHandler.CHANNEL_ID,packet);
    }
    public static Packet<?> toServerboundPacket(Object packet) {
        if (NetworkHandler.isOfficialServer() && !YsmProtocol.isOfficial(packet)) throw new IllegalArgumentException("Unsupported official packet");
        return new ServerboundCustomPayloadPacket(outbound(packet));
    }
    public static Packet<?> toClientboundPacket(Object packet) { return new ClientboundCustomPayloadPacket(YsmProtocol.encode(NetworkHandler.CHANNEL_ID,packet)); }
    public static List<Packet<?>> toClientboundPackets(Object packet) {
        List<Packet<?>> result = new ArrayList<>();
        for (YsmPayload part : YsmProtocol.split(YsmProtocol.encode(NetworkHandler.CHANNEL_ID,packet),false)) result.add(new ClientboundCustomPayloadPacket(part));
        return result;
    }
    public static void sendToClientPlayer(Object packet,ServerPlayer player) {
        for (Packet<?> part : toClientboundPackets(packet)) player.connection.send(part);
    }
    public static void init(ResourceLocation id,String version) {}
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        for (ResourceLocation id : List.of(NetworkHandler.CHANNEL_ID,NetworkHandler.OFFICIAL_CHANNEL_ID))
            event.registrar(id.equals(NetworkHandler.CHANNEL_ID)?NetworkHandler.VERSION:NetworkHandler.OFFICIAL_VERSION).optional()
                .playBidirectional(new CustomPacketPayload.Type<YsmPayload>(id),YsmPayload.codec(id),
                    (payload,ctx) -> YsmProtocol.dispatch(payload.id(),payload.data(),new PacketContextImpl(ctx)));
    }
    public static void sendToAll(Object packet) { for(Packet<?> part:toClientboundPackets(packet)) net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer().getPlayerList().broadcastAll(part); }
    public static void sendToTrackingEntity(Object packet,Entity entity) { for(YsmPayload part:YsmProtocol.split(YsmProtocol.encode(NetworkHandler.CHANNEL_ID,packet),false)) PacketDistributor.sendToPlayersTrackingEntity(entity,part); }
    public static void sendToTrackingEntityAndSelf(Object packet,Player entity) { for(YsmPayload part:YsmProtocol.split(YsmProtocol.encode(NetworkHandler.CHANNEL_ID,packet),false)) PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity,part); }
}
