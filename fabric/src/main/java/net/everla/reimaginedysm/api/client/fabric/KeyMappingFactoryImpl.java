package net.everla.reimaginedysm.api.client.fabric;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
public final class KeyMappingFactoryImpl {
    private static final boolean AMECS = FabricLoader.getInstance().isModLoaded("amecsapi");
    public static KeyMapping createInGameAlt(String name, InputConstants.Type type, int keyCode, String category) {
        return AMECS ? AmecsAccess.create(name, type, keyCode, category, true) : new KeyMapping(name, type, keyCode, category);
    }
    public static KeyMapping createInGameNone(String name, InputConstants.Type type, int keyCode, String category) {
        return AMECS ? AmecsAccess.create(name, type, keyCode, category, false) : new KeyMapping(name, type, keyCode, category);
    }
    public static boolean isActiveAndMatches(KeyMapping keyMapping, int keyCode, int scanCode) {
        return keyMapping.matches(keyCode, scanCode) && modifiersMatch(keyMapping);
    }
    public static boolean modifiersMatch(KeyMapping keyMapping) { return !AMECS || AmecsAccess.matches(keyMapping); }
    private static final class AmecsAccess {
        static KeyMapping create(String name, InputConstants.Type type, int code, String category, boolean alt) {
            return new de.siphalor.amecs.api.AmecsKeyBinding(name, type, code, category, new de.siphalor.amecs.api.KeyModifiers(alt, false, false));
        }
        static boolean matches(KeyMapping mapping) { return de.siphalor.amecs.api.KeyBindingUtils.getBoundModifiers(mapping).isPressed(); }
    }
}
