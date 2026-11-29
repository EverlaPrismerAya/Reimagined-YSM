package net.everla.reimaginedysm.fabric.mixin;

import net.everla.reimaginedysm.mixin.plugin.MixinTweaker;
import net.fabricmc.loader.api.FabricLoader;

public final class FabricMixinTweaker extends MixinTweaker {
    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        if (mixin.endsWith(".EntityMaidCompatMixin") && !FabricLoader.getInstance().isModLoaded("touhou_little_maid")) {
            return false;
        }
        return super.shouldApplyMixin(target, mixin);
    }
}
