package net.everla.reimaginedysm.compat.realcamera.fabric;
import net.fabricmc.loader.api.FabricLoader;
public final class RealCameraCompatImpl {
    private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("realcamera");
    public static boolean isLoaded() { return LOADED; }
    public static boolean isActive() { return LOADED && Access.active(); }
    private static final class Access { static boolean active() { return com.xtracr.realcamera.RealCameraCore.isActive(); } }
}
