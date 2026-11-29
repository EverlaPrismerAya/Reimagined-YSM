package com.elfmcys.yesstevemodel.neoforge.event;

import net.everla.reimaginedysm.core.RuntimePolicy;

import net.everla.reimaginedysm.core.YesSteveModel;
import com.elfmcys.yesstevemodel.client.event.ModScreenEvent;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.InterModProcessEvent;

@EventBusSubscriber(modid = YesSteveModel.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class ModScreenForgeHook {

    private ModScreenForgeHook() {
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onProcessIMC(InterModProcessEvent event) {
        if (RuntimePolicy.isDisabled()) {
            return;
        }
        if (!YesSteveModel.isAvailable()) {
            return;
        }
        InterModComms.getMessages(YesSteveModel.MOD_ID).findFirst().ifPresent(message -> {
            if (ModScreenEvent.IMC_METHOD.equals(message.method())) {
                Object screenObj = message.messageSupplier().get();
                if (screenObj instanceof Screen screen) {
                    ModScreenEvent.setReceivedScreen(screen);
                }
            }
        });
    }
}
