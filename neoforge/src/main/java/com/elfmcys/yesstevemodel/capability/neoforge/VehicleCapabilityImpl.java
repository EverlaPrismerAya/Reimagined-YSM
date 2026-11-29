package com.elfmcys.yesstevemodel.capability.neoforge;

import com.elfmcys.yesstevemodel.capability.VehicleCapability;
import com.elfmcys.yesstevemodel.neoforge.YsmClientAttachments;
import net.minecraft.world.entity.Entity;

import java.util.Optional;

public final class VehicleCapabilityImpl {

    private VehicleCapabilityImpl() {
    }

    public static Optional<VehicleCapability> get(Entity entity) {
        if (!(entity.level().isClientSide())) return Optional.empty();
        return Optional.of(entity.getData(YsmClientAttachments.VEHICLE));
    }
}
