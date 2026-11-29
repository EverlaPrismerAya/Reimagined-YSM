package com.elfmcys.yesstevemodel.client.compat.touhoulittlemaid.event;

import com.elfmcys.yesstevemodel.client.compat.touhoulittlemaid.capability.MaidCapabilityProvider;
import com.elfmcys.yesstevemodel.fabric.client.gui.TouhouMaidModelScreen;
import com.github.tartaricacid.touhoulittlemaid.compat.ysm.event.OpenYsmMaidScreenEvent;
import net.minecraft.client.Minecraft;






public final class MaidScreenEvent {
    
    public void onOpenMaidScreen(OpenYsmMaidScreenEvent event) {
        if (MaidCapabilityProvider.get(event.getMaid()).isPresent()) {
            Minecraft.getInstance().setScreen(new TouhouMaidModelScreen(event.getMaid()));
        }
    }
}