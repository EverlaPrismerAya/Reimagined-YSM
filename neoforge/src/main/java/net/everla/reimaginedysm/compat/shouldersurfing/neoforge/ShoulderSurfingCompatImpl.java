package net.everla.reimaginedysm.compat.shouldersurfing.neoforge;

import com.github.exopandora.shouldersurfing.api.client.IShoulderSurfing;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.ModList;

public final class ShoulderSurfingCompatImpl {
    private ShoulderSurfingCompatImpl() {}

    public static boolean isCameraEntityRender() {
        return ModList.get().isLoaded("shouldersurfing") && Access.isCameraEntityRender();
    }

    public static float getCameraEntityAlpha(Entity entity) {
        return entity == Minecraft.getInstance().getCameraEntity() && isCameraEntityRender()
                ? Access.alpha() : 1.0f;
    }

    // Keep optional API linkage out of the mod-absent path.
    private static final class Access {
        static boolean isCameraEntityRender() {
            return IShoulderSurfing.getInstance().isShoulderSurfing()
                    && IShoulderSurfing.getInstance().getCameraEntityRenderer().isRenderingCameraEntity();
        }
        static float alpha() {
            return IShoulderSurfing.getInstance().getCameraEntityRenderer().getCameraEntityAlpha();
        }
    }
}
