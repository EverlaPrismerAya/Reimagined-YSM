package com.elfmcys.yesstevemodel.neoforge;

import com.elfmcys.yesstevemodel.capability.*;
import net.everla.ysmCompactLayer.YsmIdentity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.*;
import java.util.function.Supplier;

/** Transient animation state, registered only on the client. */
public final class YsmClientAttachments {
    public static final DeferredRegister<AttachmentType<?>> TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, YsmIdentity.MOD_ID);
    public static final Supplier<AttachmentType<PlayerCapability>> PLAYER = TYPES.register("player", () -> AttachmentType.builder(holder -> new PlayerCapability((Player) holder)).build());
    public static final Supplier<AttachmentType<ProjectileCapability>> PROJECTILE = TYPES.register("projectile", () -> AttachmentType.builder(holder -> new ProjectileCapability((Projectile) holder)).build());
    public static final Supplier<AttachmentType<VehicleCapability>> VEHICLE = TYPES.register("vehicle", () -> AttachmentType.builder(holder -> new VehicleCapability((Entity) holder)).build());
    private YsmClientAttachments() {}
}
