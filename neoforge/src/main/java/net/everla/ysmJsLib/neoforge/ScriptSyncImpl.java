package net.everla.ysmJsLib.neoforge;

import net.everla.ysmJsLib.ScriptSync;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public final class ScriptSyncImpl {
    public static void register() {
        NeoForge.EVENT_BUS.addListener((PlayerEvent.StartTracking event)->{
            if(event.getEntity() instanceof ServerPlayer player)ScriptSync.track(player,event.getTarget(),true);
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.StopTracking event)->{
            if(event.getEntity() instanceof ServerPlayer player)ScriptSync.track(player,event.getTarget(),false);
        });
    }
}
