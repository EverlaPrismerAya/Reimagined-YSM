package net.everla.reimaginedysm.api.client.fabric;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
public final class KeyMappingFactoryImpl {
    private static final boolean MKB = FabricLoader.getInstance().isModLoaded("mkb");
    private static final boolean AMECS = FabricLoader.getInstance().isModLoaded("amecsapi");
    public static KeyMapping createInGameAlt(String name, InputConstants.Type type, int keyCode, String category) {
        if (MKB) return MkbAccess.create(name, type, keyCode, category, true);
        return AMECS ? AmecsAccess.create(name, type, keyCode, category, true) : new KeyMapping(name, type, keyCode, category);
    }
    public static KeyMapping createInGameNone(String name, InputConstants.Type type, int keyCode, String category) {
        if (MKB) return MkbAccess.create(name, type, keyCode, category, false);
        return AMECS ? AmecsAccess.create(name, type, keyCode, category, false) : new KeyMapping(name, type, keyCode, category);
    }
    public static boolean isActiveAndMatches(KeyMapping keyMapping, int keyCode, int scanCode) {
        return keyMapping.matches(keyCode, scanCode) && modifiersMatch(keyMapping);
    }
    public static boolean modifiersMatch(KeyMapping keyMapping) { return MKB ? MkbAccess.matches(keyMapping) : !AMECS || AmecsAccess.matches(keyMapping); }
    private static final class MkbAccess {
        static KeyMapping create(String name, InputConstants.Type type, int code, String category, boolean alt) {
            KeyMapping mapping = new KeyMapping(name, type, code, category);
            var binding = (committee.nova.mkb.api.IKeyBinding) mapping;
            binding.setKeyConflictContext(committee.nova.mkb.keybinding.KeyConflictContext.IN_GAME);
            binding.setKeyModifierAndCode(alt ? committee.nova.mkb.keybinding.KeyModifier.ALT : committee.nova.mkb.keybinding.KeyModifier.NONE, type.getOrCreate(code));
            return mapping;
        }
        // Screens such as the animation roulette also match their closing key.
        // Check modifiers here; the registered binding owns its input context.
        static boolean matches(KeyMapping mapping) { return ((committee.nova.mkb.api.IKeyBinding) mapping).getKeyModifier() == committee.nova.mkb.keybinding.KeyModifier.getActiveModifier(); }
    }
    private static final class AmecsAccess {
        static KeyMapping create(String name, InputConstants.Type type, int code, String category, boolean alt) {
            return new de.siphalor.amecs.api.AmecsKeyBinding(name, type, code, category, new de.siphalor.amecs.api.KeyModifiers(alt, false, false));
        }
        static boolean matches(KeyMapping mapping) { return de.siphalor.amecs.api.KeyBindingUtils.getBoundModifiers(mapping).isPressed(); }
    }
}
