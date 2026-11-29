package com.elfmcys.yesstevemodel.neoforge.event;

import net.everla.reimaginedysm.core.RuntimePolicy;

import net.everla.reimaginedysm.core.YesSteveModel;
import com.elfmcys.yesstevemodel.client.event.MobEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Added;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Expired;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = YesSteveModel.MOD_ID)
public final class MobEffectForgeHook {

    private MobEffectForgeHook() {
    }

    @SubscribeEvent
    public static void onEffectAdded(Added event) {
        if (RuntimePolicy.isDisabled()) {
            return;
        }
        MobEffectInstance instance = event.getEffectInstance();
        if (instance != null) {
            MobEffectEvent.onEffectAdded(event.getEntity(), instance.getEffect().value(), instance.getAmplifier());
        }
    }

    @SubscribeEvent
    public static void onEffectRemoved(Remove event) {
        if (RuntimePolicy.isDisabled()) {
            return;
        }
        MobEffectEvent.onEffectRemoved(event.getEntity(), event.getEffect().value());
    }

    @SubscribeEvent
    public static void onEffectExpired(Expired event) {
        if (RuntimePolicy.isDisabled()) {
            return;
        }
        MobEffectInstance instance = event.getEffectInstance();
        if (instance != null) {
            MobEffectEvent.onEffectRemoved(event.getEntity(), instance.getEffect().value());
        }
    }
}
