package net.everla.reimaginedysm.api.config.fabric;

import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.fml.config.ModConfig;

public final class ConfigRegistrationImpl {

    private ConfigRegistrationImpl() {
    }

    public static void registerNamed(String modId, ModConfig.Type type, ModConfigSpec spec, String filename) {
        NeoForgeConfigRegistry.INSTANCE.register(modId, type, spec, filename);
    }

    public static void register(String modId, ModConfig.Type type, ModConfigSpec spec) {
        NeoForgeConfigRegistry.INSTANCE.register(modId, type, spec);
    }
}
