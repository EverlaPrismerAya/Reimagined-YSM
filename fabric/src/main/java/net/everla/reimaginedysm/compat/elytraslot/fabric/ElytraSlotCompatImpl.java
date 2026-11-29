package net.everla.reimaginedysm.compat.elytraslot.fabric;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
public final class ElytraSlotCompatImpl {
    private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("elytraslot");
    public static boolean isLoaded() { return LOADED; }
    public static ItemStack getElytraItem(LivingEntity entity) { return LOADED ? Access.get(entity) : ItemStack.EMPTY; }
    private static final class Access { static ItemStack get(LivingEntity entity) { return com.illusivesoulworks.elytraslot.platform.Services.ELYTRA.getEquipped(entity); } }
}
