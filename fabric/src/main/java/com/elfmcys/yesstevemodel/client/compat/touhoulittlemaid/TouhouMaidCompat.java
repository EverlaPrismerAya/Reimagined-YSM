package com.elfmcys.yesstevemodel.client.compat.touhoulittlemaid;

import com.elfmcys.yesstevemodel.client.compat.touhoulittlemaid.event.MaidInteractionEvent;
import com.elfmcys.yesstevemodel.network.message.FeedbackData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;






public class TouhouMaidCompat {

    private static final String MOD_ID = "touhou_little_maid";

    public static boolean isLoaded() {
        return net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded(MOD_ID);
    }

    public static void init() {
        if (isLoaded()) {
            MaidInteractionEvent.register();
        }
    }

    public static boolean isMaidEntity(Entity entity) {
        if (isLoaded()) {
            return TouhouMaidModelHandler.isMaidEntity(entity);
        }
        return false;
    }

    public static void handleProjectileOwner(Projectile projectile, Entity entity) {
        if (isLoaded()) {
            TouhouMaidModelHandler.applyProjectileModelFromMaid(projectile, entity);
        }
    }

    public static void registerAnimationRoulette(Entity entity, String str, int i) {
        if (isLoaded()) {
            TouhouMaidModelHandler.activateRouletteAnimation(entity, str, i);
        }
    }

    public static void applyFeedback(Entity entity, FeedbackData message) {
        if (isLoaded()) {
            TouhouMaidModelHandler.handleMaidFeedback(entity, message);
        }
    }

    
    public static void playMaidAnimation(Entity entity, String str) {
        if (isLoaded()) {
            TouhouMaidModelHandler.executeMaidMolang(entity, str);
        }
    }
}