package com.elfmcys.yesstevemodel.capability.neoforge;

import com.elfmcys.yesstevemodel.capability.ProjectileCapability;
import com.elfmcys.yesstevemodel.neoforge.YsmClientAttachments;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;

import java.util.Optional;

public final class ProjectileCapabilityImpl {

    private ProjectileCapabilityImpl() {
    }

    public static Optional<ProjectileCapability> get(Entity entity) {
        if (!(entity.level().isClientSide() && entity instanceof Projectile)) return Optional.empty();
        return Optional.of(entity.getData(YsmClientAttachments.PROJECTILE));
    }

    public static Optional<ProjectileCapability> get(Projectile projectile) {
        if (!projectile.level().isClientSide()) return Optional.empty();
        return Optional.of(projectile.getData(YsmClientAttachments.PROJECTILE));
    }
}
