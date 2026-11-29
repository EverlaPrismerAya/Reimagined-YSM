package net.everla.reimaginedysm.api.attribute.neoforge;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.core.Holder;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class ForgeAttributesImpl {

    private ForgeAttributesImpl() {
    }

    public static Holder<Attribute> blockReach() {
        return Attributes.BLOCK_INTERACTION_RANGE;
    }

    public static Holder<Attribute> entityReach() {
        return Attributes.ENTITY_INTERACTION_RANGE;
    }

    public static Holder<Attribute> swimSpeed() {
        return NeoForgeMod.SWIM_SPEED;
    }

    public static Holder<Attribute> entityGravity() {
        return Attributes.GRAVITY;
    }

    public static Holder<Attribute> stepHeightAddition() {
        return Attributes.STEP_HEIGHT;
    }

    public static Holder<Attribute> nametagDistance() {
        return NeoForgeMod.NAMETAG_DISTANCE;
    }
}
