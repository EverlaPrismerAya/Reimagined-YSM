package com.elfmcys.yesstevemodel.client.gui.button;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;

public class ConfigCheckBoxForge extends ConfigCheckBox {
    public ConfigCheckBoxForge(int x, int y, String key, ModConfigSpec.BooleanValue value) {
        super(x, y, 400, Component.translatable("gui.yes_steve_model.config." + key), value::set);
        setStateTriggered(value.get());
    }
}
