package net.everla.reimaginedysm.compat.touhoulittlemaid.neoforge;

import com.elfmcys.yesstevemodel.client.compat.touhoulittlemaid.capability.MaidCapabilityProvider;
import net.minecraft.world.entity.Entity;

import java.util.Optional;

public final class MaidCapabilityBridgeImpl {

    private MaidCapabilityBridgeImpl() {
    }

    public static Optional<Object> get(Entity entity) {
        return MaidCapabilityProvider.get(entity).map(c -> (Object) c);
    }
}
