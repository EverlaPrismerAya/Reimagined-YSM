package net.everla.reimaginedysm.compat.carryon.fabric;
import net.everla.reimaginedysm.compat.carryon.CarryOnDataHelper.CarryType;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.structure.structures.EndCityPieces;
import tschipp.carryon.common.carry.CarryOnData;
import tschipp.carryon.common.carry.CarryOnDataManager;

public class CarryOnDataHelperImpl {
    public static boolean isPlayerCarrying(LivingEntity livingEntity) {
        if (!CarryOnCompatImpl.isLoaded()) return false;
        Entity vehicle = livingEntity.getVehicle();
        return (vehicle instanceof Player player) && getCarryType(player) == CarryType.PLAYER;
    }

    public static CarryType getCarryType(Player player) {
        if (!CarryOnCompatImpl.isLoaded()) return CarryType.NONE;
        CarryOnData carryData = CarryOnDataManager.getCarryData(player);
        if (carryData.isCarrying(CarryOnData.CarryType.BLOCK)) {
            return CarryType.BLOCK;
        }
        if (carryData.isCarrying(CarryOnData.CarryType.ENTITY)) {
            return CarryType.ENTITY;
        }
        if (carryData.isCarrying(CarryOnData.CarryType.PLAYER)) {
            return CarryType.PLAYER;
        }
        return CarryType.NONE;
    }
}
