package com.elfmcys.yesstevemodel.client.compat.gun.tacz.event;

import net.everla.reimaginedysm.core.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.compat.touhoulittlemaid.TouhouLittleMaidCompat;
import com.tacz.guns.api.event.common.GunFireEvent;
import com.tacz.guns.api.event.common.GunMeleeEvent;
import com.tacz.guns.api.event.common.GunReloadEvent;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;

public class GunFireReloadEvent {
    @SubscribeEvent
    public void onGunFire(GunFireEvent event) {
        if (!YesSteveModel.isAvailable()) {
            return;
        }
        LivingEntity shooter = event.getShooter();
        PlayerCapability.get(shooter).ifPresent(cap -> {
            cap.setExtraRenderFlag(true);
        });
        TouhouLittleMaidCompat.syncMaidState(shooter);
    }

    @SubscribeEvent
    public void onGunMelee(GunMeleeEvent event) {
        if (!YesSteveModel.isAvailable()) {
            return;
        }
        LivingEntity shooter = event.getShooter();
        PlayerCapability.get(shooter).ifPresent(cap -> {
            cap.setExtraRenderFlag(true);
        });
        TouhouLittleMaidCompat.syncMaidState(shooter);
    }

    @SubscribeEvent
    public void onGunReload(GunReloadEvent event) {
        if (!YesSteveModel.isAvailable()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        PlayerCapability.get(entity).ifPresent(cap -> {
            cap.setExtraRenderFlag(true);
        });
        TouhouLittleMaidCompat.syncMaidState(entity);
    }
}