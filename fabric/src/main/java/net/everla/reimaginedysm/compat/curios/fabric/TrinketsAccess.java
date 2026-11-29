package net.everla.reimaginedysm.compat.curios.fabric;
import dev.emi.trinkets.api.TrinketInventory;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
public final class TrinketsAccess {
    public static Optional<TrinketInventory> slot(LivingEntity entity, String name) {
        int slash = name.indexOf('/');
        if (slash <= 0 || slash == name.length() - 1) return Optional.empty();
        return TrinketsApi.getTrinketComponent(entity).map(component -> {
            Map<String, TrinketInventory> group = component.getInventory().get(name.substring(0, slash));
            return group == null ? null : group.get(name.substring(slash + 1));
        });
    }
    public static ItemStack find(LivingEntity entity, String slot, Predicate<ItemStack> predicate) {
        return slot(entity, slot).map(inventory -> {
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (!stack.isEmpty() && predicate.test(stack)) return stack;
            }
            return ItemStack.EMPTY;
        }).orElse(ItemStack.EMPTY);
    }
}
