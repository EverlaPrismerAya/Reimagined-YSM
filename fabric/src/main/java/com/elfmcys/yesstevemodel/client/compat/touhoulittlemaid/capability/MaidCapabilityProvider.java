package com.elfmcys.yesstevemodel.client.compat.touhoulittlemaid.capability;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.world.entity.Entity;
import java.util.Optional;
public final class MaidCapabilityProvider {
    public static Optional<MaidCapability> get(Entity entity) {
        if (!(entity instanceof EntityMaid maid) || !maid.level().isClientSide) return Optional.empty();
        MaidCapabilityHolder holder = (MaidCapabilityHolder) maid;
        if (holder.rysm$getMaidCapability() == null) holder.rysm$setMaidCapability(new MaidCapability(maid, true));
        return Optional.of((MaidCapability) holder.rysm$getMaidCapability());
    }
}
