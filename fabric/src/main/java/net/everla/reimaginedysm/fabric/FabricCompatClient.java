package net.everla.reimaginedysm.fabric;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
@Environment(EnvType.CLIENT)
public final class FabricCompatClient {
    private static boolean initialized;
    public static void init() {
        if (initialized) return;
        initialized = true;
        com.elfmcys.yesstevemodel.client.compat.touhoulittlemaid.TouhouLittleMaidCompat.init();
        com.elfmcys.yesstevemodel.client.compat.gun.tacz.TacCompat.init();
        com.elfmcys.yesstevemodel.client.compat.slashblade.SlashBladeCompat.init();
        net.everla.reimaginedysm.compat.bettercombat.fabric.BetterCombatCompatImpl.init();
        net.everla.reimaginedysm.compat.firstperson.fabric.FirstPersonCompatImpl.init();
        net.everla.reimaginedysm.compat.oculus.fabric.OculusCompatImpl.init();
    }
}
