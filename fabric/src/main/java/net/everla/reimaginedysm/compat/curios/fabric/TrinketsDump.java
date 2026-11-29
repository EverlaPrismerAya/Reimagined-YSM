package net.everla.reimaginedysm.compat.curios.fabric;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.context.IContext;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.entity.LivingEntity;
public final class TrinketsDump {
    public static Object dump(IContext<? extends LivingEntity> context) {
        if (!context.isDebugMode()) return null;
        TrinketsApi.getTrinketComponent(context.entity()).ifPresent(component -> component.getInventory().forEach((group, slots) -> slots.forEach((slot, inventory) -> {
            context.logWarningComponent(Component.literal("-------- Type ").append(ComponentUtils.copyOnClickText(group + "/" + slot)).append(" --------"));
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                var stack = inventory.getItem(i);
                if (stack.isEmpty()) continue;
                context.logWarningComponent(Component.literal("Display ").append(ComponentUtils.copyOnClickText(stack.getHoverName().getString(99))));
                stack.getItemHolder().unwrapKey().ifPresent(key -> context.logWarningComponent(Component.literal("Name ").append(ComponentUtils.copyOnClickText(key.location().toString()))));
                stack.getItemHolder().tags().forEach(tag -> context.logWarningComponent(Component.literal("Tag ").append(ComponentUtils.copyOnClickText(tag.location().toString()))));
            }
        })));
        return null;
    }
}
