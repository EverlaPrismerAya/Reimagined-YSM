package com.elfmcys.yesstevemodel.neoforge;

import net.everla.reimaginedysm.core.RuntimePolicy;

import net.everla.reimaginedysm.core.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.AuthModelsCapability;
import com.elfmcys.yesstevemodel.capability.ModelInfoCapability;
import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.capability.ProjectileCapability;
import com.elfmcys.yesstevemodel.capability.ProjectileModelCapability;
import com.elfmcys.yesstevemodel.capability.StarModelsCapability;
import com.elfmcys.yesstevemodel.capability.VehicleCapability;
import com.elfmcys.yesstevemodel.capability.VehicleModelCapability;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

import net.everla.reimaginedysm.api.PlatformAPI;

@Mod(YesSteveModel.MOD_ID)
public final class YesSteveModelForge {

    public YesSteveModelForge(IEventBus modBus) {
        net.everla.ysmCompactLayer.neoforge.ForgeOfficialDisabler.verifyDisabled();
        if (RuntimePolicy.isDisabled()) {
            return;
        }
        YsmAttachments.TYPES.register(modBus);
        if (net.neoforged.fml.loading.FMLLoader.getDist().isClient()) YsmClientAttachments.TYPES.register(modBus);
        if (net.neoforged.fml.loading.FMLLoader.getDist().isClient() && net.neoforged.fml.ModList.get().isLoaded("touhou_little_maid")) com.elfmcys.yesstevemodel.client.compat.touhoulittlemaid.capability.MaidCapabilityProvider.TYPES.register(modBus);
        modBus.addListener(net.everla.reimaginedysm.api.network.neoforge.YSMChannelImpl::registerPayloads);
        YesSteveModel.init();
    }
}
