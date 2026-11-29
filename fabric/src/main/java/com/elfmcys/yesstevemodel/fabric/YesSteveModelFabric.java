package com.elfmcys.yesstevemodel.fabric;

import net.everla.reimaginedysm.core.RuntimePolicy;

import net.everla.reimaginedysm.core.YesSteveModel;
import net.fabricmc.api.ModInitializer;

public final class YesSteveModelFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        if (RuntimePolicy.isDisabled()) {
            return;
        }
        if (net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType() == net.fabricmc.api.EnvType.CLIENT) {
            net.everla.reimaginedysm.fabric.FabricCompatClient.init();
        }
        YesSteveModel.init();
        FabricCapabilityHooks.register();
    }
}
