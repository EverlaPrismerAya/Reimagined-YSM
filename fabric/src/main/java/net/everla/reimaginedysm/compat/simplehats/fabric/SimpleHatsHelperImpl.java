package net.everla.reimaginedysm.compat.simplehats.fabric;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
public final class SimpleHatsHelperImpl {
    private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("simplehats");
    public static boolean isLoaded() { return LOADED; }
    public static ItemStack getHatItem(LivingEntity entity) {
        if (!LOADED) return ItemStack.EMPTY;
        if (FabricLoader.getInstance().isModLoaded("accessories")) {
            ItemStack hat = AccessoriesAccess.get(entity);
            if (!hat.isEmpty()) return hat;
        }
        if (net.everla.reimaginedysm.compat.curios.CuriosCompat.isLoaded()) return net.everla.reimaginedysm.compat.curios.fabric.TrinketsAccess.find(entity, "head/hat", SimpleHatsHelperImpl::isHat);
        return ItemStack.EMPTY;
    }
    private static boolean isHat(ItemStack stack) { return BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("simplehats"); }
    private static final class AccessoriesAccess {
        static ItemStack get(LivingEntity entity) {
            var cap = io.wispforest.accessories.api.AccessoriesCapability.get(entity);
            if (cap == null) return ItemStack.EMPTY;
            for (var container : cap.getContainers().values()) {
                for (int i = 0; i < container.getSize(); i++) {
                    if (!container.shouldRender(i)) continue;
                    ItemStack cosmetic = container.getCosmeticAccessories().getItem(i);
                    ItemStack stack = cosmetic.isEmpty() ? container.getAccessories().getItem(i) : cosmetic;
                    if (!stack.isEmpty() && isHat(stack)) return stack;
                }
            }
            return ItemStack.EMPTY;
        }
    }
}
