package com.elfmcys.yesstevemodel.client.compat.touhoulittlemaid.capability;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.*;
import net.everla.reimaginedysm.core.YesSteveModel;
import java.util.Optional;
public final class MaidCapabilityProvider {
    public static final DeferredRegister<AttachmentType<?>> TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES,YesSteveModel.MOD_ID);
    private static final java.util.function.Supplier<AttachmentType<MaidCapability>> MAID = TYPES.register("maid_animation", () -> AttachmentType.builder(holder -> new MaidCapability((EntityMaid)holder,true)).build());
    public static Optional<MaidCapability> get(Entity entity) {
        return entity instanceof EntityMaid && entity.level().isClientSide() ? Optional.of(entity.getData(MAID)) : Optional.empty();
    }
}
