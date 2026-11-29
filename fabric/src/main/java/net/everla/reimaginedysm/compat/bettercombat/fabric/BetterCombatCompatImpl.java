package net.everla.reimaginedysm.compat.bettercombat.fabric;
import com.elfmcys.yesstevemodel.client.animation.molang.CtrlBinding;
import net.fabricmc.loader.api.FabricLoader;
public final class BetterCombatCompatImpl {
    private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("bettercombat");
    public static boolean isLoaded() { return LOADED; }
    public static void init() { if (LOADED) BetterCombatBinding.initialize(); }
    public static void registerBindings(CtrlBinding binding) {
        if (LOADED) BetterCombatBinding.registerBindings(binding);
        else binding.clientPlayerEntityVar("bcombat_attack_animation", ctx -> "");
    }
}
