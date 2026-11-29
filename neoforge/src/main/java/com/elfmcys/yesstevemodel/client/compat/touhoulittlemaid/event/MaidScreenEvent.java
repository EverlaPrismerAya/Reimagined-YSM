package com.elfmcys.yesstevemodel.client.compat.touhoulittlemaid.event;

import com.elfmcys.yesstevemodel.client.compat.touhoulittlemaid.capability.MaidCapabilityProvider;
import com.elfmcys.yesstevemodel.neoforge.client.gui.TouhouMaidModelScreen;
import com.github.tartaricacid.touhoulittlemaid.compat.ysm.event.OpenYsmMaidScreenEvent;
import net.minecraft.client.Minecraft;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;

@OnlyIn(Dist.CLIENT)
public final class MaidScreenEvent {
    @SubscribeEvent
    public void onOpenMaidScreen(OpenYsmMaidScreenEvent event) {
        if (MaidCapabilityProvider.get(event.getMaid()).isPresent()) {
            Minecraft.getInstance().setScreen(new TouhouMaidModelScreen(event.getMaid()));
        }
    }
}