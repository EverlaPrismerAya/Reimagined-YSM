package net.everla.reimaginedysm.compat.shouldersurfing.fabric;

import net.minecraft.world.entity.Entity;

/** NeoForge's integration must not introduce an optional Fabric dependency. */
public final class ShoulderSurfingCompatImpl {
    private ShoulderSurfingCompatImpl() {}
    public static boolean isCameraEntityRender() { return false; }
    public static float getCameraEntityAlpha(Entity entity) { return 1.0f; }
}
