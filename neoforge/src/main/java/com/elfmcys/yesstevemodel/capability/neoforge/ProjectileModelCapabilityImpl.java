package com.elfmcys.yesstevemodel.capability.neoforge;

import com.elfmcys.yesstevemodel.capability.ProjectileModelCapability;
import com.elfmcys.yesstevemodel.neoforge.YsmAttachments;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;

import java.util.Optional;

public final class ProjectileModelCapabilityImpl {

    private ProjectileModelCapabilityImpl() {
    }

    public static Optional<ProjectileModelCapability> get(Entity entity) {
        return Optional.of(entity.getData(YsmAttachments.PROJECTILE_MODEL));
    }

    public static Optional<ProjectileModelCapability> get(Projectile projectile) {
        return Optional.of(projectile.getData(YsmAttachments.PROJECTILE_MODEL));
    }
}
