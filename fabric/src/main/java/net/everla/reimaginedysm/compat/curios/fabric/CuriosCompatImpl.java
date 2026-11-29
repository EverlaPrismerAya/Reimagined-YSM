package net.everla.reimaginedysm.compat.curios.fabric;

import com.elfmcys.yesstevemodel.geckolib3.core.molang.binding.ContextBinding;
import com.elfmcys.yesstevemodel.molang.runtime.Function;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

import java.util.List;

public final class CuriosCompatImpl {

    private CuriosCompatImpl() {
    }

    public static boolean isLoaded() {
        return net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("trinkets");
    }

    public static boolean hasItemInSlot(LivingEntity livingEntity, String str, ReferenceOpenHashSet<Item> set) {
        return isLoaded() && !TrinketsAccess.find(livingEntity, str, stack -> set.isEmpty() || set.contains(stack.getItem())).isEmpty();
    }

    public static boolean hasTaggedItemInSlot(LivingEntity livingEntity, String str, List<TagKey<Item>> list) {
        return isLoaded() && !TrinketsAccess.find(livingEntity, str, stack -> list.stream().anyMatch(stack::is)).isEmpty();
    }

    public static boolean hasNoTaggedItemInSlot(LivingEntity entity, String str, List<TagKey<Item>> list) {
        return isLoaded() && !TrinketsAccess.find(entity, str, stack -> list.stream().allMatch(stack::is)).isEmpty();
    }

    public static void registerCuriosItems(ContextBinding binding) {
        if (isLoaded()) {
            binding.function("has_any_curios", new com.elfmcys.yesstevemodel.client.animation.molang.functions.ysm.curios.HasAnyCurios());
            binding.function("has_any_curios_with_all_tags", new com.elfmcys.yesstevemodel.client.animation.molang.functions.ysm.curios.HasAnyCuriosWithAllTags());
            binding.function("has_any_curios_with_any_tag", new com.elfmcys.yesstevemodel.client.animation.molang.functions.ysm.curios.HasAnyCuriosWithAnyTag());
            binding.livingEntityVar("dump_curios", TrinketsDump::dump);
            return;
        }
        binding.function("has_any_curios", Function.NOOP);
        binding.function("has_any_curios_with_all_tags", Function.NOOP);
        binding.function("has_any_curios_with_any_tag", Function.NOOP);
        binding.livingEntityVar("dump_curios", context -> {
            context.logWarning("Trinkets not installed.");
            return null;
        });
    }
}
