package net.everla.reimaginedysm.compat.cosmeticarmorreworked.fabric;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.everla.reimaginedysm.compat.elytraslot.ElytraSlotCompat;
public final class CosmeticArmorHelperImpl {
    // Cosmetic Armor: Revitalized for Fabric 1.21.1.
    private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("cosmetic-armor");
    public static ItemStack getArmorItem(LivingEntity entity, EquipmentSlot slot) {
        if (LOADED && slot.isArmor() && entity instanceof Player player) {
            ItemStack cosmetic = Access.get(player, slot);
            if (!cosmetic.isEmpty()) return cosmetic;
        }
        return entity.getItemBySlot(slot);
    }
    public static ItemStack getElytraItem(LivingEntity entity) {
        if (LOADED && entity instanceof Player player) {
            ItemStack cosmetic = Access.get(player, EquipmentSlot.CHEST);
            if (cosmetic.is(Items.ELYTRA)) return cosmetic;
        }
        ItemStack elytra = ElytraSlotCompat.getElytraItem(entity);
        if (elytra.is(Items.ELYTRA)) return elytra;
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        return chest.is(Items.ELYTRA) ? chest : ItemStack.EMPTY;
    }
    private static final class Access { static ItemStack get(Player player, EquipmentSlot slot) { return io.github.thatrobin3001.cosmetic_armor.CosmeticArmor.getCosmeticArmor(player, slot); } }
}
