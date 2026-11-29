package com.elfmcys.yesstevemodel.config;

import com.elfmcys.yesstevemodel.client.ClientOnlyMode;
import net.neoforged.neoforge.common.ModConfigSpec;
import java.util.IdentityHashMap;
import java.util.Map;

/** Separate config objects, including GUI edits; FORCE_CLIENT_MODE is the shared mode selector. */
public final class ClientConfigScope {
    private static final Map<ModConfigSpec.ConfigValue<?>,ModConfigSpec.ConfigValue<?>> isolated=new IdentityHashMap<>();
    public static ModConfigSpec buildSpec() {
        ModConfigSpec spec=ClientOnlyGeneralConfig.buildSpec();
        bind(GeneralConfig.class,ClientOnlyGeneralConfig.class);
        bind(ExtraPlayerRenderConfig.class,ClientOnlyRenderConfig.class);
        bind(LoadingStateConfig.class,ClientOnlyLoadingConfig.class);
        bind(net.everla.ysmPhysLib.PhysConfig.class,net.everla.ysmPhysLib.PhysConfig.Local.class);
        return spec;
    }
    private static void bind(Class<?> normal,Class<?> local) {
        try {
            for(var field:normal.getFields()) if(ModConfigSpec.ConfigValue.class.isAssignableFrom(field.getType()) && !field.getName().equals("FORCE_CLIENT_MODE"))
                isolated.put((ModConfigSpec.ConfigValue<?>)field.get(null),(ModConfigSpec.ConfigValue<?>)local.getField(field.getName()).get(null));
        } catch(ReflectiveOperationException ex) { throw new IllegalStateException(ex); }
    }
    @SuppressWarnings("unchecked")
    public static <T extends ModConfigSpec.ConfigValue<?>> T effective(T normal) {
        return ClientOnlyMode.isActive() ? (T)isolated.getOrDefault(normal,normal) : normal;
    }
}
