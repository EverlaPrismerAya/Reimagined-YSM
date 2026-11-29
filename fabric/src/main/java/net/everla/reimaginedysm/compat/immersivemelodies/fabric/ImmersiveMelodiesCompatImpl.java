package net.everla.reimaginedysm.compat.immersivemelodies.fabric;
import com.elfmcys.yesstevemodel.client.animation.molang.CtrlBinding;
import net.minecraft.world.entity.LivingEntity;
import net.fabricmc.loader.api.FabricLoader;
import net.everla.reimaginedysm.compat.immersivemelodies.ImmersiveMelodiesCompat.ImmersiveMelodiesData;
public final class ImmersiveMelodiesCompatImpl {
    private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("immersive_melodies");
    public static boolean isLoaded() { return LOADED; }
    public static void updateMelodyProgress(LivingEntity entity, ImmersiveMelodiesData data) { if (LOADED) ImmersiveMelodiesBinding.updateInstrumentData(entity, data); }
    public static void registerBindings(CtrlBinding binding) {
        if (LOADED) ImmersiveMelodiesBinding.registerControllerFunctions(binding);
        else {
            binding.livingEntityVar("im_pitch", ctx -> 0.0f);
            binding.livingEntityVar("im_volume", ctx -> 0.0f);
            binding.livingEntityVar("im_current", ctx -> 0.0f);
            binding.livingEntityVar("im_delta", ctx -> 0L);
            binding.livingEntityVar("im_time", ctx -> 0L);
        }
    }
}
