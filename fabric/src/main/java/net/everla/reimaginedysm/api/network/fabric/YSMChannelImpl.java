package net.everla.reimaginedysm.api.network.fabric;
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
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.networking.v1.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.everla.reimaginedysm.mixin.ServerCommonPacketListenerImplAccessor;
import net.everla.reimaginedysm.api.network.fabric.client.YSMChannelClientImpl;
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
        for (YsmPayload part : parts) YSMChannelClientImpl.sendToServer(part);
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
    private static MinecraftServer server;
    public static void init(ResourceLocation id,String version) {
        ServerLifecycleEvents.SERVER_STARTED.register(s -> server=s);
        ServerLifecycleEvents.SERVER_STOPPING.register(s -> server=null);
        for (ResourceLocation channel : List.of(id,NetworkHandler.OFFICIAL_CHANNEL_ID)) {
            var type = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<YsmPayload>(channel);
            PayloadTypeRegistry.playS2C().register(type,YsmPayload.codec(channel));
            PayloadTypeRegistry.playC2S().register(type,YsmPayload.codec(channel));
            if (channel.equals(id)) ServerPlayNetworking.registerGlobalReceiver(type,(payload,ctx) ->
                YsmProtocol.dispatch(payload.id(),payload.data(),new ServerPacketContext(ctx.server(),ctx.player(),((ServerCommonPacketListenerImplAccessor)ctx.player().connection).ysm$getConnection())));
            if (FabricLoader.getInstance().getEnvironmentType()==EnvType.CLIENT) YSMChannelClientImpl.init(channel);
        }
    }
    public static void sendToAll(Object packet) { if(server!=null) for(ServerPlayer player:PlayerLookup.all(server)) sendToClientPlayer(packet,player); }
    public static void sendToTrackingEntity(Object packet,Entity entity) { for(ServerPlayer player:PlayerLookup.tracking(entity)) sendToClientPlayer(packet,player); }
    public static void sendToTrackingEntityAndSelf(Object packet,Player entity) {
        sendToTrackingEntity(packet,entity); if(entity instanceof ServerPlayer player) sendToClientPlayer(packet,player);
    }
}
