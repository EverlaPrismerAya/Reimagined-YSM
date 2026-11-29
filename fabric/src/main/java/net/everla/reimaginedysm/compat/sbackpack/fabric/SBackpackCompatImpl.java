package net.everla.reimaginedysm.compat.sbackpack.fabric;
import com.elfmcys.yesstevemodel.client.animation.molang.CtrlBinding;
import com.elfmcys.yesstevemodel.client.renderer.RendererManager;
import com.elfmcys.yesstevemodel.config.GeneralConfig;
import com.elfmcys.yesstevemodel.config.ClientConfigScope;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.tuple.Pair;
import java.util.Optional;
public final class SBackpackCompatImpl {
    private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("sophisticatedbackpacks");
    public static boolean isLoaded() { return LOADED && ClientConfigScope.effective(GeneralConfig.SOPHISTICATEDBACKPACK).get(); }
    public static void setupRenderLayers() { if (isLoaded()) Access.addLayer(); }
    public static Optional<Pair<String, String>> getInCompatibleInfo() { return Optional.empty(); }
    public static void registerControllerFunctions(CtrlBinding binding) {
        binding.livingEntityVar("has_sophisticated_backpack", ctx -> !getBackpackItem(ctx.entity()).isEmpty());
    }
    public static ItemStack getBackpackItem(LivingEntity entity) { return isLoaded() ? Access.get(entity) : ItemStack.EMPTY; }
    private static final class Access {
        static void addLayer() { RendererManager.getPlayerRenderer().addLayerRenderer(new SophisticatedBackpackLayer()); }
        static ItemStack get(LivingEntity entity) {
            if (net.everla.reimaginedysm.compat.curios.CuriosCompat.isLoaded()) {
                ItemStack back = net.everla.reimaginedysm.compat.curios.fabric.TrinketsAccess.find(entity, "chest/back", stack -> stack.getItem() instanceof net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem);
                if (!back.isEmpty()) return back;
            }
            if (entity instanceof Player player) return net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider.get().getBackpackFromRendered(player).map(info -> info.getBackpack()).orElse(ItemStack.EMPTY);
            return ItemStack.EMPTY;
        }
    }
}
