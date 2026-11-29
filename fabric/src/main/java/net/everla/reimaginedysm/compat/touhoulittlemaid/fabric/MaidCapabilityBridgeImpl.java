package net.everla.reimaginedysm.compat.touhoulittlemaid.fabric;

import com.elfmcys.yesstevemodel.client.compat.touhoulittlemaid.capability.MaidCapabilityProvider;
import net.minecraft.world.entity.Entity;

import java.util.Optional;

public final class MaidCapabilityBridgeImpl {

    private MaidCapabilityBridgeImpl() {
    }

    public static Optional<Object> get(Entity entity) {
        if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("touhou_little_maid") || !entity.level().isClientSide) return Optional.empty();
        return MaidCapabilityProvider.get(entity).map(c -> (Object) c);
    }
}
