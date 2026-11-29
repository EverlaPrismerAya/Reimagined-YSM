package net.everla.reimaginedysm.fabric.mixin.client;
import com.elfmcys.yesstevemodel.client.compat.touhoulittlemaid.capability.MaidCapabilityHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
@Pseudo
@Mixin(targets = "com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid", remap = false)
public abstract class EntityMaidCompatMixin implements MaidCapabilityHolder {
    @Unique private Object rysm$maidCapability;
    public Object rysm$getMaidCapability() { return rysm$maidCapability; }
    public void rysm$setMaidCapability(Object capability) { rysm$maidCapability = capability; }
}
