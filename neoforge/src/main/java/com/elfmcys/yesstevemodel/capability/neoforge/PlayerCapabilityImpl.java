package com.elfmcys.yesstevemodel.capability.neoforge;

import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.neoforge.YsmClientAttachments;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

public final class PlayerCapabilityImpl {

    private PlayerCapabilityImpl() {
    }

    public static Optional<PlayerCapability> get(Player player) {
        if (!player.level().isClientSide()) return Optional.empty();
        return Optional.of(player.getData(YsmClientAttachments.PLAYER));
    }

    public static Optional<PlayerCapability> get(Entity entity) {
        if (!(entity.level().isClientSide() && entity instanceof Player)) return Optional.empty();
        return Optional.of(entity.getData(YsmClientAttachments.PLAYER));
    }
}
