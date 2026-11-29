package com.elfmcys.yesstevemodel.client.compat.gun.tacz.event;
import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.compat.touhoulittlemaid.TouhouLittleMaidCompat;
import com.tacz.guns.api.event.common.GunFireEvent;
import com.tacz.guns.api.event.common.GunMeleeEvent;
import com.tacz.guns.api.event.common.GunReloadEvent;
import net.everla.reimaginedysm.core.YesSteveModel;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
public final class GunFireReloadEvent {
    public static void register() {
        GunFireEvent.CALLBACK.register(event -> reset(event.getShooter()));
        GunMeleeEvent.CALLBACK.register(event -> reset(event.getShooter()));
        GunReloadEvent.CALLBACK.register(event -> reset(event.getEntity()));
    }
    private static void reset(LivingEntity shooter) {
        if (!shooter.level().isClientSide || !YesSteveModel.isAvailable()) return;
        Minecraft.getInstance().execute(() -> {
            PlayerCapability.get(shooter).ifPresent(cap -> cap.setExtraRenderFlag(true));
            TouhouLittleMaidCompat.syncMaidState(shooter);
        });
    }
}
