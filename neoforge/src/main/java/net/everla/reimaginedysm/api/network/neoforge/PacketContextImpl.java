package net.everla.reimaginedysm.api.network.neoforge;
import net.everla.reimaginedysm.api.network.PacketContext;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.PacketFlow;
import net.neoforged.neoforge.network.handling.IPayloadContext;
record PacketContextImpl(IPayloadContext context) implements PacketContext {
    public boolean isClientSide() { return context.flow()==PacketFlow.CLIENTBOUND; }
    public ServerPlayer getSender() { return context.player() instanceof ServerPlayer player ? player : null; }
    public Connection getConnection() { return context.connection(); }
    public void enqueueWork(Runnable work) { context.enqueueWork(work); }
}
