package net.everla.ysmJsLib.fabric;
import net.minecraft.client.KeyMapping;
public final class ScriptKeysImpl {
    public static boolean matches(KeyMapping mapping,int key,int scan,int mouse){return net.everla.reimaginedysm.api.client.fabric.KeyMappingFactoryImpl.modifiersMatch(mapping) && (mouse>=0?mapping.matchesMouse(mouse):mapping.matches(key,scan));}
}
