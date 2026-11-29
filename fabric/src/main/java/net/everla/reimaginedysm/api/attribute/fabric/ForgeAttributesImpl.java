package net.everla.reimaginedysm.api.attribute.fabric;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.Nullable;

public final class ForgeAttributesImpl {

    private ForgeAttributesImpl() {
    }

    @Nullable
    public static Holder<Attribute> blockReach() {
        return Attributes.BLOCK_INTERACTION_RANGE;
    }

    @Nullable
    public static Holder<Attribute> entityReach() {
        return Attributes.ENTITY_INTERACTION_RANGE;
    }

    @Nullable
    public static Holder<Attribute> swimSpeed() {
        return null;
    }

    @Nullable
    public static Holder<Attribute> entityGravity() {
        return Attributes.GRAVITY;
    }

    @Nullable
    public static Holder<Attribute> stepHeightAddition() {
        return Attributes.STEP_HEIGHT;
    }

    @Nullable
    public static Holder<Attribute> nametagDistance() {
        return null;
    }
}
