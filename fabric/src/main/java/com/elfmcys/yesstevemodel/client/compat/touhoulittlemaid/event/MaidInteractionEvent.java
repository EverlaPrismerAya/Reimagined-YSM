package com.elfmcys.yesstevemodel.client.compat.touhoulittlemaid.event;

import net.everla.reimaginedysm.core.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.ModelInfoCapability;
import com.github.tartaricacid.touhoulittlemaid.init.InitEntities;
import com.github.tartaricacid.touhoulittlemaid.item.ItemHakureiGohei;
import com.github.tartaricacid.touhoulittlemaid.tileentity.TileEntityGarageKit;
import com.github.tartaricacid.touhoulittlemaid.tileentity.TileEntityStatue;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.world.InteractionResult;


public class MaidInteractionEvent {
    public static void register() {
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (level.isClientSide || !YesSteveModel.isAvailable() || !player.isCreative() || !(player.getMainHandItem().getItem() instanceof ItemHakureiGohei)) return InteractionResult.PASS;
            BlockEntity blockEntity = level.getBlockEntity(hit.getBlockPos());
            MaidInteractionEvent handler = new MaidInteractionEvent();
            if (blockEntity instanceof TileEntityGarageKit kit) handler.handleGarageKitInteraction(kit, player);
            else if (blockEntity instanceof TileEntityStatue statue) handler.handelStatueInteraction(statue, player);
            return InteractionResult.PASS;
        });
    }

    private void handelStatueInteraction(TileEntityStatue tileEntityStatue, Player player) {
        CompoundTag extraMaidData;
        if (!tileEntityStatue.isCoreBlock() || (extraMaidData = tileEntityStatue.getExtraMaidData()) == null) {
            return;
        }
        EntityType.byString(extraMaidData.getString("id")).ifPresent(entityType -> {
            if (entityType.equals(InitEntities.MAID)) {
                applyModelToMaid(player, extraMaidData);
                tileEntityStatue.refresh();
            }
        });
    }

    private void handleGarageKitInteraction(TileEntityGarageKit tileEntityGarageKit, Player player) {
        CompoundTag extraData = tileEntityGarageKit.getExtraData();
        EntityType.byString(extraData.getString("id")).ifPresent(entityType -> {
            if (entityType.equals(InitEntities.MAID)) {
                applyModelToMaid(player, extraData);
                tileEntityGarageKit.setData(tileEntityGarageKit.getFacing(), extraData);
            }
        });
    }

    private void applyModelToMaid(Player player, CompoundTag compoundTag) {
        ModelInfoCapability.get(player).ifPresent(cap -> {
            String str = cap.getModelId();
            String str2 = cap.getSelectTexture();
            compoundTag.putBoolean("IsYsmModel", true);
            compoundTag.putString("YsmModelId", str);
            compoundTag.putString("YsmModelTexture", str2);
            compoundTag.putInt("YsmRoamingUpdateFlag", compoundTag.getInt("YsmRoamingUpdateFlag") + 1);
            compoundTag.put("YsmRoamingVars", new CompoundTag());
        });
    }
}
