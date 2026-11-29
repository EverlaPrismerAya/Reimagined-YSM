package net.everla.reimaginedysm.compat.firstperson.fabric;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.phys.Vec3;
public final class FirstPersonCompatImpl {
    private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("firstperson") || FabricLoader.getInstance().isModLoaded("firstpersonmod");
    private static volatile float cameraDistance = 1.5f;
    public static boolean isLoaded() { return LOADED; }
    public static void init() { if (LOADED) Access.init(); }
    public static boolean isFirstPersonActive() { return LOADED && Access.active(); }
    public static boolean shouldHideHead() { return isFirstPersonActive(); }
    public static void setCameraDistance(float distance) { cameraDistance = distance / 16.0f; }
    private static final class Access {
        static void init() { dev.tr7zw.firstperson.api.FirstPersonAPI.registerPlayerHandler((dev.tr7zw.firstperson.api.PlayerOffsetHandler) (player, tick, pos, offset) -> new Vec3(offset.x(), 1.5f - cameraDistance, offset.z())); }
        static boolean active() { return dev.tr7zw.firstperson.api.FirstPersonAPI.isRenderingPlayer(); }
    }
}
