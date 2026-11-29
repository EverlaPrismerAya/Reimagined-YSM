package net.everla.reimaginedysm.api.network;

import com.elfmcys.yesstevemodel.network.NetworkHandler;
import io.netty.buffer.Unpooled;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.everla.reimaginedysm.mixin.ConnectionAccessor;
import java.io.ByteArrayOutputStream;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;

/** Shared wire codec. Official payloads use the same byte discriminator without an envelope. */
public final class YsmProtocol {
    private static final int FRAGMENT_DISCRIMINATOR = 255;
    private static final int FRAGMENT_DATA_SIZE = FragmentLimits.DATA_SIZE;
    private static final int MAX_CLIENTBOUND_SIZE = FragmentLimits.CLIENTBOUND_SIZE;
    private static final int MAX_SERVERBOUND_SIZE = FragmentLimits.SERVERBOUND_SIZE;
    private static final long FRAGMENT_TIMEOUT_NANOS = 30_000_000_000L;
    private static final Map<Integer, Codec<?>> CODECS_BY_ID = new HashMap<>();
    private static final Map<Class<?>, Integer> ID_BY_CLASS = new HashMap<>();
    private static final Map<Connection, Map<Integer, FragmentAccumulator>> INCOMING_FRAGMENTS = new ConcurrentHashMap<>();
    private static final AtomicInteger NEXT_TRANSFER_ID = new AtomicInteger();
    private YsmProtocol() {}
    public static <T> void register(int id, Class<T> type, BiConsumer<T,FriendlyByteBuf> encoder,
            Function<FriendlyByteBuf,T> decoder, BiConsumer<T,PacketContext> handler, PacketDirection direction) {
        if (id < 0 || id >= 255 || CODECS_BY_ID.containsKey(id) || ID_BY_CLASS.containsKey(type))
            throw new IllegalArgumentException("Duplicate or invalid YSM packet: " + id);
        CODECS_BY_ID.put(id, new Codec<>(type,encoder,decoder,handler,direction));
        ID_BY_CLASS.put(type,id);
    }
    public static void dispatch(ResourceLocation channel, byte[] bytes, PacketContext context) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
        try { dispatch(channel,buf,context); } finally { buf.release(); }
    }
    private static void dispatch(ResourceLocation channel, FriendlyByteBuf buf, PacketContext context) {
        int id = buf.readUnsignedByte();
        boolean official = channel.equals(NetworkHandler.OFFICIAL_CHANNEL_ID);
        if (official && (context.isServerSide() || !NetworkHandler.isOfficialPacket(id)
                || (id != 51 && !NetworkHandler.isOfficialServer(context.getConnection())))) return;
        if (id == FRAGMENT_DISCRIMINATOR) {
            FragmentPacket fragment = FragmentPacket.decode(buf);
            if (buf.isReadable()) throw new IllegalArgumentException("Trailing fragment bytes");
            handleFragment(fragment,context); return;
        }
        Codec<?> codec = CODECS_BY_ID.get(id);
        if (codec == null) throw new IllegalArgumentException("Unknown YSM packet: " + id);
        PacketDirection expected = context.isServerSide() ? PacketDirection.PLAY_TO_SERVER : PacketDirection.PLAY_TO_CLIENT;
        if (codec.direction != expected) throw new IllegalArgumentException("Invalid YSM packet direction: " + id);
        codec.dispatch(buf,context);
        if (buf.isReadable()) throw new IllegalArgumentException("Trailing YSM packet bytes: " + id);
    }
    public static boolean isOfficial(Object packet) {
        Integer id = ID_BY_CLASS.get(packet.getClass());
        return id != null && NetworkHandler.isOfficialPacket(id);
    }
    public static YsmPayload encode(ResourceLocation channel, Object packet) {
        Integer id = ID_BY_CLASS.get(packet.getClass());
        if (id == null) throw new IllegalArgumentException("Unregistered YSM packet: " + packet.getClass());
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buf.writeByte(id); CODECS_BY_ID.get(id).encode(packet,buf);
            byte[] bytes = new byte[buf.readableBytes()]; buf.readBytes(bytes);
            return new YsmPayload(channel,bytes);
        } finally { buf.release(); }
    }
    public static List<YsmPayload> split(YsmPayload payload, boolean serverbound) {
        byte[] bytes = payload.data();
        int max = serverbound ? MAX_SERVERBOUND_SIZE : MAX_CLIENTBOUND_SIZE;
        if (bytes.length > max) throw new IllegalArgumentException("YSM transfer exceeds limit");
        if (bytes.length <= FRAGMENT_DATA_SIZE) return List.of(payload);
        if (payload.id().equals(NetworkHandler.OFFICIAL_CHANNEL_ID)) throw new IllegalArgumentException("Official channel cannot carry RYSM fragments");
        List<YsmPayload> result = new ArrayList<>();
        int transfer = NEXT_TRANSFER_ID.incrementAndGet();
        int count = (bytes.length + FRAGMENT_DATA_SIZE - 1) / FRAGMENT_DATA_SIZE;
        for (int i = 0; i < count; i++) {
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            try {
                buf.writeByte(FRAGMENT_DISCRIMINATOR);
                FragmentPacket.encode(new FragmentPacket(transfer,i,count,Arrays.copyOfRange(bytes,i*FRAGMENT_DATA_SIZE,Math.min(bytes.length,(i+1)*FRAGMENT_DATA_SIZE))),buf);
                byte[] data = new byte[buf.readableBytes()]; buf.readBytes(data);
                result.add(new YsmPayload(payload.id(),data));
            } finally { buf.release(); }
        }
        return result;
    }
    private record Codec<T>(Class<T> type, BiConsumer<T,FriendlyByteBuf> encoder, Function<FriendlyByteBuf,T> decoder,
                            BiConsumer<T,PacketContext> handler, PacketDirection direction) {
        void encode(Object packet,FriendlyByteBuf buf) { encoder.accept(type.cast(packet),buf); }
        void dispatch(FriendlyByteBuf buf,PacketContext context) { handler.accept(decoder.apply(buf),context); }
    }
    private static void handleFragment(FragmentPacket packet, PacketContext context) {
        long now = System.nanoTime();
        Connection connection = context.getConnection();
        Map<Integer, FragmentAccumulator> newTransfers = new ConcurrentHashMap<>();
        Map<Integer, FragmentAccumulator> transfers = INCOMING_FRAGMENTS.putIfAbsent(connection, newTransfers);
        if (transfers == null) {
            transfers = newTransfers;
            Map<Integer, FragmentAccumulator> registeredTransfers = transfers;
            ((ConnectionAccessor) connection).ysm$getChannel().closeFuture()
                    .addListener(ignored -> INCOMING_FRAGMENTS.remove(connection, registeredTransfers));
        }
        transfers.entrySet().removeIf(entry -> now - entry.getValue().lastUpdateNanos > FRAGMENT_TIMEOUT_NANOS);

        FragmentAccumulator accumulator = transfers.computeIfAbsent(
                packet.transferId(), ignored -> new FragmentAccumulator(packet.fragmentCount(), context.isServerSide() ? MAX_SERVERBOUND_SIZE : MAX_CLIENTBOUND_SIZE)
        );
        byte[] complete = accumulator.add(packet, now);
        if (complete == null) {
            return;
        }
        transfers.remove(packet.transferId(), accumulator);
        if (transfers.isEmpty()) {
            INCOMING_FRAGMENTS.remove(connection, transfers);
        }

        FriendlyByteBuf original = new FriendlyByteBuf(Unpooled.wrappedBuffer(complete));
        try {
            dispatch(NetworkHandler.CHANNEL_ID, original, context);
            if (original.isReadable()) {
                throw new IllegalArgumentException("Fragmented YSM packet left " + original.readableBytes() + " unread bytes");
            }
        } finally {
            original.release();
        }
    }

    private record FragmentPacket(int transferId, int fragmentIndex, int fragmentCount, byte[] data) {
        private static void encode(FragmentPacket packet, FriendlyByteBuf buf) {
            buf.writeVarInt(packet.transferId);
            buf.writeVarInt(packet.fragmentIndex);
            buf.writeVarInt(packet.fragmentCount);
            buf.writeByteArray(packet.data);
        }

        private static FragmentPacket decode(FriendlyByteBuf buf) {
            return new FragmentPacket(
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readByteArray(FRAGMENT_DATA_SIZE)
            );
        }
    }

    private static final class FragmentAccumulator {
        private final byte[][] fragments;
        private final int maxSize;
        private int received;
        private int totalSize;
        private volatile long lastUpdateNanos = System.nanoTime();

        private FragmentAccumulator(int fragmentCount, int maxSize) {
            FragmentLimits.validateCount(fragmentCount, maxSize);
            this.maxSize = maxSize;
            this.fragments = new byte[fragmentCount][];
        }

        private synchronized byte[] add(FragmentPacket packet, long now) {
            if (packet.fragmentCount() != fragments.length
                    || packet.fragmentIndex() < 0
                    || packet.fragmentIndex() >= fragments.length) {
                throw new IllegalArgumentException("Inconsistent YSM fragment metadata");
            }
            lastUpdateNanos = now;
            if (fragments[packet.fragmentIndex()] == null) {
                fragments[packet.fragmentIndex()] = packet.data();
                received++;
                totalSize += packet.data().length;
                if (totalSize > maxSize) {
                    throw new IllegalArgumentException("Fragmented YSM packet exceeds maximum size");
                }
            }
            if (received != fragments.length) {
                return null;
            }

            ByteArrayOutputStream output = new ByteArrayOutputStream(totalSize);
            for (byte[] fragment : fragments) {
                output.write(fragment, 0, fragment.length);
            }
            return output.toByteArray();
        }
    }
}
