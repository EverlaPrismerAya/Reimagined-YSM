package com.elfmcys.yesstevemodel.neoforge;

import com.elfmcys.yesstevemodel.capability.*;
import net.everla.ysmCompactLayer.YsmIdentity;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.neoforge.attachment.*;
import net.neoforged.neoforge.registries.*;
import java.util.function.*;

/** Per-entity state; player cloning is handled by the shared CapabilityEvent. */
public final class YsmAttachments {
    public static final DeferredRegister<AttachmentType<?>> TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, YsmIdentity.MOD_ID);
    public static final Supplier<AttachmentType<ModelInfoCapability>> MODEL_INFO = TYPES.register("model_info", () -> persistent(ModelInfoCapability::new, ModelInfoCapability::serializeNBT, ModelInfoCapability::deserializeNBT));
    public static final Supplier<AttachmentType<AuthModelsCapability>> AUTH_MODELS = TYPES.register("auth_models", () -> persistent(AuthModelsCapability::new, AuthModelsCapability::serializeNBT, AuthModelsCapability::deserializeNBT));
    public static final Supplier<AttachmentType<StarModelsCapability>> STAR_MODELS = TYPES.register("star_models", () -> persistent(StarModelsCapability::new, StarModelsCapability::serializeNBT, StarModelsCapability::deserializeNBT));
    public static final Supplier<AttachmentType<ProjectileModelCapability>> PROJECTILE_MODEL = TYPES.register("projectile_model", () -> persistent(ProjectileModelCapability::new, ProjectileModelCapability::serializeNBT, ProjectileModelCapability::deserializeNBT));
    public static final Supplier<AttachmentType<VehicleModelCapability>> VEHICLE_MODEL = TYPES.register("vehicle_model", () -> persistent(VehicleModelCapability::new, VehicleModelCapability::serializeNBT, VehicleModelCapability::deserializeNBT));

    private static <T, S extends Tag> AttachmentType<T> persistent(Supplier<T> factory, Function<T, S> write, BiConsumer<T, S> read) {
        return AttachmentType.builder(factory).serialize(new IAttachmentSerializer<S, T>() {
            @Override public T read(IAttachmentHolder holder, S tag, HolderLookup.Provider registries) {
                T value = factory.get();
                read.accept(value, tag);
                return value;
            }
            @Override public S write(T value, HolderLookup.Provider registries) { return write.apply(value); }
        }).build();
    }

    private YsmAttachments() {}
}
