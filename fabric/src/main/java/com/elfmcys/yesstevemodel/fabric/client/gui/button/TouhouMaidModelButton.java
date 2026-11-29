package com.elfmcys.yesstevemodel.fabric.client.gui.button;

import com.elfmcys.yesstevemodel.client.compat.touhoulittlemaid.capability.MaidCapabilityProvider;
import com.elfmcys.yesstevemodel.client.entity.PlayerPreviewEntity;
import com.elfmcys.yesstevemodel.client.ClientModelManager;
import com.elfmcys.yesstevemodel.client.gui.button.ModelButton;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.util.ComponentUtil;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import com.github.tartaricacid.touhoulittlemaid.network.message.YsmMaidModelMessage;
import net.minecraft.network.chat.Component;

public class TouhouMaidModelButton extends ModelButton {

    private final EntityMaid maid;

    public TouhouMaidModelButton(int x, int y, boolean isAuthLocked, PlayerPreviewEntity previewEntity, ModelAssembly modelAssembly, EntityMaid entityMaid) {
        this(x, y, isAuthLocked, previewEntity, modelAssembly, entityMaid, previewEntity.getModelId());
    }

    public TouhouMaidModelButton(int x, int y, boolean isAuthLocked, PlayerPreviewEntity previewEntity, ModelAssembly modelAssembly, EntityMaid entityMaid, String targetModelId) {
        super(x, y, isAuthLocked, previewEntity, modelAssembly, targetModelId);
        this.maid = entityMaid;
    }

    @Override
    public void onPress() {
        if (this.isStarred || ClientModelManager.isPrivateModel(this.targetModelId)) {
            return;
        }
        if (ClientModelManager.isModelPending(this.targetModelId)) {
            ClientModelManager.requestLazyModel(this.targetModelId);
            return;
        }
        Component component = ComponentUtil.getDisplayName(this.renderContext, this.modelIdHolder.getModelId());
        MaidCapabilityProvider.get(this.maid).ifPresent(cap -> {
            cap.setYsmModel(this.modelIdHolder.getModelId(), this.modelIdHolder.getCurrentTextureName());
            ClientPlayNetworking.send(YsmMaidModelMessage.ID, YsmMaidModelMessage.encode(this.maid.getId(), this.modelIdHolder.getModelId(), this.modelIdHolder.getCurrentTextureName(), component));
        });
    }
}