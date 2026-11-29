package net.everla.reimaginedysm.compat.playeranimator.fabric;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.player.AbstractClientPlayer;
public final class PlayerAnimatorCompatImpl {
    private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("playeranimator") || FabricLoader.getInstance().isModLoaded("player-animator");
    public static boolean isLoaded() { return LOADED; }
    public static boolean isPlayerAnimated(AbstractClientPlayer player) { return LOADED && Access.animated(player); }
    private static final class Access {
        static boolean animated(AbstractClientPlayer player) { return dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess.getPlayerAnimLayer(player).getFirstPersonMode(0.0f) == dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode.THIRD_PERSON_MODEL; }
    }
}
