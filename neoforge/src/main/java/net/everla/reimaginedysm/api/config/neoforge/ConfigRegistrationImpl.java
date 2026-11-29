package net.everla.reimaginedysm.api.config.neoforge;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.config.ModConfig;

public final class ConfigRegistrationImpl {

    private ConfigRegistrationImpl() {
    }

    @SuppressWarnings({"deprecated","removal"})
    public static void registerNamed(String modId, ModConfig.Type type, ModConfigSpec spec, String filename) {
        ModLoadingContext.get().getActiveContainer().registerConfig(type, spec, filename);
    }

    public static void register(String modId, ModConfig.Type type, ModConfigSpec spec) {
        ModLoadingContext.get().getActiveContainer().registerConfig(type, spec);
    }
}
