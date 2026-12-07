package net.everla.reimaginedysm.compat.shouldersurfing;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.world.entity.Entity;

public final class ShoulderSurfingCompat {
    private ShoulderSurfingCompat() {}

    @ExpectPlatform
    public static boolean isCameraEntityRender() { throw new AssertionError(); }

    @ExpectPlatform
    public static float getCameraEntityAlpha(Entity entity) { throw new AssertionError(); }
}
